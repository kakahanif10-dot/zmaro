import { NextResponse } from "next/server";

const AVATARS = [
  ["Happy Otter", "🦦"],
  ["Sunny Fox", "🦊"],
  ["Curious Panda", "🐼"],
  ["Breezy Koala", "🐨"],
  ["Chill Capybara", "🦫"],
  ["Bright Owl", "🦉"]
] as const;

export async function POST() {
  const [name, emoji] = AVATARS[Math.floor(Math.random() * AVATARS.length)];
  const tag = Math.floor(100 + Math.random() * 900);
  const user = {
    id: `guest_${crypto.randomUUID().slice(0, 8)}`,
    nickname: `${name} #${tag}`,
    avatarEmoji: emoji,
    isGuest: true,
    verificationTier: "GUEST",
    trustScore: 94,
    attendedCount: 1,
    hostedCount: 0,
    homeCity: "Batu",
    bio: "Exploring real places with real people."
  };

  return NextResponse.json({ user, sessionToken: crypto.randomUUID() });
}
