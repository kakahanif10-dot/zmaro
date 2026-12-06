-- zmaro.com (Verified Fellows) PostgreSQL / Supabase Production Schema
-- Supports instant guest sessions -> verified upgrades, atomic seat locking,
-- ephemeral micro-groups, patungan split-bills, and community moderation.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  nickname TEXT NOT NULL,
  avatar_emoji TEXT NOT NULL DEFAULT '🦦',
  is_guest BOOLEAN NOT NULL DEFAULT TRUE,
  verification_tier TEXT NOT NULL DEFAULT 'GUEST' CHECK (verification_tier IN ('GUEST', 'PHONE_VERIFIED', 'FELLOW_GOLD')),
  trust_score INTEGER NOT NULL DEFAULT 94 CHECK (trust_score BETWEEN 0 AND 100),
  attended_count INTEGER NOT NULL DEFAULT 0,
  hosted_count INTEGER NOT NULL DEFAULT 0,
  home_city TEXT NOT NULL DEFAULT 'Batu',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS cities (
  id TEXT PRIMARY KEY,
  city_name TEXT NOT NULL,
  country_name TEXT NOT NULL,
  country_flag TEXT NOT NULL,
  latitude DOUBLE PRECISION NOT NULL,
  longitude DOUBLE PRECISION NOT NULL,
  is_featured BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS categories (
  id TEXT PRIMARY KEY,
  emoji TEXT NOT NULL,
  label TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS circles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  emoji TEXT NOT NULL,
  title TEXT NOT NULL,
  description TEXT NOT NULL DEFAULT '',
  city_name TEXT NOT NULL,
  country_name TEXT NOT NULL DEFAULT 'Indonesia',
  country_flag TEXT NOT NULL DEFAULT '🇮🇩',
  micro_location TEXT NOT NULL,
  latitude DOUBLE PRECISION NOT NULL,
  longitude DOUBLE PRECISION NOT NULL,
  start_time TIMESTAMPTZ NOT NULL,
  time_label TEXT NOT NULL,
  category_id TEXT NOT NULL REFERENCES categories(id),
  host_id UUID NOT NULL REFERENCES users(id),
  max_spots INTEGER NOT NULL DEFAULT 6 CHECK (max_spots BETWEEN 4 AND 12),
  patungan_per_person_idr INTEGER NOT NULL DEFAULT 0,
  patungan_label TEXT NOT NULL DEFAULT '',
  archive_at TIMESTAMPTZ GENERATED ALWAYS AS (start_time + INTERVAL '24 hours') STORED,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_events_city_category ON circles (city_name, category_id, start_time);

CREATE TABLE IF NOT EXISTS circle_members (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  circle_id UUID NOT NULL REFERENCES circles(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  is_checked_in BOOLEAN NOT NULL DEFAULT FALSE,
  checked_in_at TIMESTAMPTZ,
  patungan_status TEXT NOT NULL DEFAULT 'NONE' CHECK (patungan_status IN ('NONE', 'PENDING', 'PAID')),
  joined_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (circle_id, user_id)
);

CREATE TABLE IF NOT EXISTS messages (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  circle_id UUID NOT NULL REFERENCES circles(id) ON DELETE CASCADE,
  sender_id UUID REFERENCES users(id) ON DELETE SET NULL,
  sender_name TEXT NOT NULL,
  sender_emoji TEXT NOT NULL DEFAULT '✨',
  sender_verified BOOLEAN NOT NULL DEFAULT FALSE,
  content TEXT NOT NULL,
  message_type TEXT NOT NULL DEFAULT 'TEXT' CHECK (message_type IN ('TEXT', 'SYSTEM', 'ICEBREAKER', 'CHECKIN', 'PATUNGAN')),
  reactions JSONB NOT NULL DEFAULT '{}'::jsonb,
  is_hidden BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_messages_group_created ON messages (circle_id, created_at ASC);

CREATE TABLE IF NOT EXISTS patungan_transactions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  circle_id UUID NOT NULL REFERENCES circles(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  amount_idr INTEGER NOT NULL CHECK (amount_idr > 0),
  gateway TEXT NOT NULL DEFAULT 'QRIS',
  status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PAID', 'FAILED')),
  reference_code TEXT NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS reports (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  circle_id UUID NOT NULL REFERENCES circles(id) ON DELETE CASCADE,
  target_message_id UUID REFERENCES messages(id) ON DELETE SET NULL,
  reporter_id UUID NOT NULL REFERENCES users(id),
  reason TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Atomic Join RPC: guarantees a capped circle NEVER overbooks even under concurrent taps
CREATE OR REPLACE FUNCTION join_circle_atomic(p_circle_id UUID, p_user_id UUID)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
DECLARE
  v_max_spots INTEGER;
  v_patungan INTEGER;
  v_current_count INTEGER;
  v_existing UUID;
BEGIN
  SELECT max_spots, patungan_per_person_idr
    INTO v_max_spots, v_patungan
    FROM circles
    WHERE id = p_circle_id
    FOR UPDATE;

  IF v_max_spots IS NULL THEN
    RETURN jsonb_build_object('status', 'NOT_FOUND');
  END IF;

  SELECT id INTO v_existing
    FROM circle_members
    WHERE circle_id = p_circle_id AND user_id = p_user_id;

  IF v_existing IS NOT NULL THEN
    RETURN jsonb_build_object('status', 'ALREADY_MEMBER');
  END IF;

  SELECT COUNT(*) INTO v_current_count
    FROM circle_members
    WHERE circle_id = p_circle_id;

  IF v_current_count >= v_max_spots THEN
    RETURN jsonb_build_object('status', 'CIRCLE_FULL');
  END IF;

  INSERT INTO circle_members (circle_id, user_id, patungan_status)
  VALUES (
    p_circle_id,
    p_user_id,
    CASE WHEN v_patungan > 0 THEN 'PENDING' ELSE 'NONE' END
  );

  RETURN jsonb_build_object('status', 'JOINED', 'filled_spots', v_current_count + 1);
END;
$$;

-- Row-Level Security (RLS)
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE circles ENABLE ROW LEVEL SECURITY;
ALTER TABLE circle_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE patungan_transactions ENABLE ROW LEVEL SECURITY;
ALTER TABLE reports ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Public read circles" ON circles FOR SELECT USING (TRUE);
CREATE POLICY "Public read members" ON circle_members FOR SELECT USING (TRUE);
CREATE POLICY "Public read visible messages" ON messages FOR SELECT USING (is_hidden = FALSE);
CREATE POLICY "Users manage own profile" ON users FOR ALL USING (auth.uid() = id);
CREATE POLICY "Members post messages" ON messages FOR INSERT WITH CHECK (
  EXISTS (SELECT 1 FROM circle_members m WHERE m.circle_id = messages.circle_id AND m.user_id = auth.uid())
);
CREATE POLICY "Users submit reports" ON reports FOR INSERT WITH CHECK (auth.uid() = reporter_id);

-- Seed Categories
INSERT INTO categories (id, emoji, label) VALUES
  ('RUN', '🏃', 'Morning Run'),
  ('COFFEE', '☕', 'Coffee & Talk'),
  ('BADMINTON', '🏸', 'Badminton'),
  ('TECH', '💻', 'Tech & AI'),
  ('BOOKS', '📚', 'Book Swap'),
  ('PLANTS', '🪴', 'Plant Lovers'),
  ('GAMES', '🎲', 'Board Games')
ON CONFLICT (id) DO NOTHING;
