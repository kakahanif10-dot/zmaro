"use client";

import { useEffect, useState } from "react";
import { BadgeCheck, ChevronDown, Compass, MessageCircle, Plus, User } from "lucide-react";
import { GLOBAL_CITIES_195 } from "@/lib/directory195";
import {
  CircleItem,
  CircleMessage,
  GuestUser,
  PatunganReceipt,
  VIBE_CATEGORIES,
  formatIdr
} from "@/lib/types";
import { ActionCard } from "./ActionCard";
import { AddEventModal } from "./AddEventModal";
import { ChatRoom } from "./ChatRoom";
import { CityModal } from "./CityModal";

interface ZmaroAppProps {
  initialCircles: CircleItem[];
  initialCity?: string;
  initialVibe?: string;
}

const STORAGE_USER_KEY = "zmaro_guest_user_v1";
const STORAGE_CIRCLES_KEY = "zmaro_circles_v1";
const STORAGE_RECEIPTS_KEY = "zmaro_receipts_v1";

export function ZmaroApp({
  initialCircles,
  initialCity = "Batu",
  initialVibe = "ALL"
}: ZmaroAppProps) {
  const [user, setUser] = useState<GuestUser | null>(null);
  const [circles, setCircles] = useState<CircleItem[]>(initialCircles);
  const [messagesByCircle, setMessagesByCircle] = useState<Record<string, CircleMessage[]>>({});
  const [receipts, setReceipts] = useState<PatunganReceipt[]>([]);

  const [selectedCity, setSelectedCity] = useState(initialCity);
  const [selectedVibe, setSelectedVibe] = useState(initialVibe);
  const [tab, setTab] = useState<"discover" | "my_circles" | "profile">("discover");
  const [activeCircleId, setActiveCircleId] = useState<string | null>(null);
  const [showCityModal, setShowCityModal] = useState(false);
  const [showAddEventModal, setShowAddEventModal] = useState(false);
  const [toast, setToast] = useState<string | null>(null);

  const notify = (msg: string) => {
    setToast(msg);
    setTimeout(() => setToast((curr) => (curr === msg ? null : curr)), 3000);
  };

  useEffect(() => {
    const boot = async () => {
      const savedUser = localStorage.getItem(STORAGE_USER_KEY);
      if (savedUser) {
        setUser(JSON.parse(savedUser));
      } else {
        const res = await fetch("/api/auth/guest", { method: "POST" });
        const data = await res.json();
        localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(data.user));
        setUser(data.user);
      }

      const savedCircles = localStorage.getItem(STORAGE_CIRCLES_KEY);
      if (savedCircles) {
        const parsed: CircleItem[] = JSON.parse(savedCircles);
        if (parsed.length > 0) setCircles(parsed);
      }

      const savedReceipts = localStorage.getItem(STORAGE_RECEIPTS_KEY);
      if (savedReceipts) setReceipts(JSON.parse(savedReceipts));
    };
    boot();
  }, []);

  useEffect(() => {
    if (circles.length > 0) {
      localStorage.setItem(STORAGE_CIRCLES_KEY, JSON.stringify(circles));
    }
  }, [circles]);

  useEffect(() => {
    if (user) {
      localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(user));
    }
  }, [user]);

  useEffect(() => {
    localStorage.setItem(STORAGE_RECEIPTS_KEY, JSON.stringify(receipts));
  }, [receipts]);

  useEffect(() => {
    if (!activeCircleId) return;
    fetch(`/api/messages?circleId=${encodeURIComponent(activeCircleId)}`)
      .then((r) => r.json())
      .then((data) => {
        if (Array.isArray(data.messages) && data.messages.length > 0) {
          setMessagesByCircle((prev) => ({
            ...prev,
            [activeCircleId]: prev[activeCircleId]?.length ? prev[activeCircleId] : data.messages
          }));
        }
      })
      .catch(() => undefined);
  }, [activeCircleId]);

  if (!user) {
    return (
      <div className="mx-auto flex h-[100dvh] max-w-[480px] items-center justify-center bg-offwhite">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-coral border-t-transparent" />
      </div>
    );
  }

  const filteredDiscover = circles.filter((c) => {
    const cityMatch =
      selectedCity === "All Cities" || c.cityName.toLowerCase() === selectedCity.toLowerCase();
    const vibeMatch = selectedVibe === "ALL" || c.categoryId.toUpperCase() === selectedVibe.toUpperCase();
    return cityMatch && vibeMatch;
  });

  const myCircles = circles.filter((c) => c.members.some((m) => m.userId === user.id));
  const activeCircle = circles.find((c) => c.id === activeCircleId) ?? null;

  const handleJoinOrOpen = async (circleId: string) => {
    const target = circles.find((c) => c.id === circleId);
    if (!target) return;
    if (target.members.some((m) => m.userId === user.id)) {
      setActiveCircleId(circleId);
      return;
    }
    if (target.members.length >= target.maxSpots) {
      notify("😬 Circle is full!");
      return;
    }

    // Optimistic atomic seat claim + API sync
    const res = await fetch("/api/circles/join", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        circleId,
        userId: user.id,
        displayName: user.nickname,
        avatarEmoji: user.avatarEmoji,
        isVerified: user.verificationTier !== "GUEST",
        trustScore: user.trustScore
      })
    }).catch(() => null);

    if (res && res.status === 409) {
      notify("😬 Circle just filled up!");
      return;
    }

    setCircles((prev) =>
      prev.map((c) =>
        c.id !== circleId
          ? c
          : {
              ...c,
              members: [
                ...c.members,
                {
                  userId: user.id,
                  displayName: user.nickname,
                  avatarEmoji: user.avatarEmoji,
                  isVerified: user.verificationTier !== "GUEST",
                  trustScore: user.trustScore,
                  isCheckedIn: false,
                  patunganStatus: c.patunganPerPersonIdr > 0 ? "PENDING" : "NONE",
                  joinedAt: Date.now()
                }
              ]
            }
      )
    );
    setMessagesByCircle((prev) => ({
      ...prev,
      [circleId]: [
        ...(prev[circleId] ?? []),
        {
          id: `join_${Date.now()}`,
          circleId,
          senderId: "system",
          senderName: "zmaro",
          senderEmoji: "✨",
          senderVerified: true,
          content: `${user.avatarEmoji} ${user.nickname} just grabbed a spot! Say hi with an icebreaker below.`,
          type: "SYSTEM",
          reactions: {},
          createdAt: Date.now()
        }
      ]
    }));
    setActiveCircleId(circleId);
  };

  if (activeCircle) {
    return (
      <div className="mx-auto h-[100dvh] max-w-[480px] overflow-hidden bg-offwhite shadow-2xl">
        <ChatRoom
          circle={activeCircle}
          currentUser={user}
          messages={messagesByCircle[activeCircle.id] ?? []}
          onBack={() => setActiveCircleId(null)}
          onSendMessage={async (content, type = "TEXT") => {
            const optimistic: CircleMessage = {
              id: `m_${Date.now()}`,
              circleId: activeCircle.id,
              senderId: user.id,
              senderName: user.nickname,
              senderEmoji: user.avatarEmoji,
              senderVerified: user.verificationTier !== "GUEST",
              content,
              type,
              reactions: {},
              createdAt: Date.now()
            };
            setMessagesByCircle((prev) => ({
              ...prev,
              [activeCircle.id]: [...(prev[activeCircle.id] ?? []), optimistic]
            }));
            const res = await fetch("/api/messages", {
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: JSON.stringify(optimistic)
            }).catch(() => null);
            if (res && res.status === 429) {
              notify("⏳ Slow down — anti-spam protection active.");
            }
          }}
          onReact={(msgId, emoji) => {
            setMessagesByCircle((prev) => ({
              ...prev,
              [activeCircle.id]: (prev[activeCircle.id] ?? []).map((m) =>
                m.id === msgId
                  ? { ...m, reactions: { ...m.reactions, [emoji]: (m.reactions[emoji] ?? 0) + 1 } }
                  : m
              )
            }));
          }}
          onCheckIn={(note) => {
            setCircles((prev) =>
              prev.map((c) =>
                c.id !== activeCircle.id
                  ? c
                  : {
                      ...c,
                      members: c.members.map((m) =>
                        m.userId === user.id ? { ...m, isCheckedIn: true } : m
                      )
                    }
              )
            );
            setUser((u) =>
              u ? { ...u, trustScore: Math.min(u.trustScore + 2, 100), attendedCount: u.attendedCount + 1 } : u
            );
            setMessagesByCircle((prev) => ({
              ...prev,
              [activeCircle.id]: [
                ...(prev[activeCircle.id] ?? []),
                {
                  id: `ci_${Date.now()}`,
                  circleId: activeCircle.id,
                  senderId: user.id,
                  senderName: user.nickname,
                  senderEmoji: user.avatarEmoji,
                  senderVerified: user.verificationTier !== "GUEST",
                  content: `📍 I'm Here! Checked in at ${note} (+2% Trust Score)`,
                  type: "CHECKIN",
                  reactions: {},
                  createdAt: Date.now()
                }
              ]
            }));
            notify("📍 Checked in! Trust Score boosted.");
          }}
          onPayPatungan={async (method) => {
            const res = await fetch("/api/payments/create", {
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: JSON.stringify({
                circleId: activeCircle.id,
                circleTitle: `${activeCircle.emoji} ${activeCircle.title}`,
                userId: user.id,
                userName: user.nickname,
                userEmoji: user.avatarEmoji,
                isVerified: user.verificationTier !== "GUEST",
                amountIdr: activeCircle.patunganPerPersonIdr,
                method
              })
            });
            const data = await res.json();
            if (data.receipt) {
              setReceipts((prev) => [data.receipt, ...prev]);
              setCircles((prev) =>
                prev.map((c) =>
                  c.id !== activeCircle.id
                    ? c
                    : {
                        ...c,
                        members: c.members.map((m) =>
                          m.userId === user.id ? { ...m, patunganStatus: "PAID" } : m
                        )
                      }
                )
              );
              setMessagesByCircle((prev) => ({
                ...prev,
                [activeCircle.id]: [
                  ...(prev[activeCircle.id] ?? []),
                  {
                    id: `pay_${Date.now()}`,
                    circleId: activeCircle.id,
                    senderId: user.id,
                    senderName: user.nickname,
                    senderEmoji: user.avatarEmoji,
                    senderVerified: user.verificationTier !== "GUEST",
                    content: `💸 Paid Rp ${formatIdr(activeCircle.patunganPerPersonIdr)} via ${method} (${data.receipt.referenceCode}) ✅`,
                    type: "PATUNGAN",
                    reactions: {},
                    createdAt: Date.now()
                  }
                ]
              }));
              notify(`✅ Patungan paid via ${method}`);
            }
          }}
          onReportMessage={async (messageId) => {
            await fetch("/api/reports", {
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: JSON.stringify({ circleId: activeCircle.id, messageId })
            }).catch(() => undefined);
            setMessagesByCircle((prev) => ({
              ...prev,
              [activeCircle.id]: (prev[activeCircle.id] ?? []).filter((m) => m.id !== messageId)
            }));
            notify("🛡️ Reported & hidden.");
          }}
        />
      </div>
    );
  }

  const cityMeta = GLOBAL_CITIES_195.find((c) => c.city.toLowerCase() === selectedCity.toLowerCase());
  const quickCities = ["Batu", "Malang", "Jakarta", "Bandung", "Bali", "Singapore", "Tokyo"];

  return (
    <div className="mx-auto flex h-[100dvh] max-w-[480px] flex-col overflow-hidden bg-offwhite shadow-2xl">
      {/* Sticky Top Header */}
      <header className="flex shrink-0 items-center justify-between bg-offwhite/95 px-4 py-3 backdrop-blur-sm">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-full bg-gradient-to-br from-coral to-amberWarm text-lg font-extrabold text-white">
            z
          </div>
          <button
            type="button"
            onClick={() => setShowCityModal(true)}
            className="spring-tap flex items-center gap-1.5 rounded-full border border-[#E9E9F2] bg-white px-3 py-1.5 text-sm font-bold text-charcoal shadow-sm"
          >
            <span>📍 {cityMeta?.flag ?? "🌍"} {selectedCity}</span>
            <ChevronDown className="h-4 w-4 text-[#7B7B94]" />
          </button>
        </div>

        <button
          type="button"
          onClick={() => setTab("profile")}
          className={`spring-tap flex items-center gap-1.5 rounded-full border px-3 py-1.5 text-xs font-bold ${
            user.verificationTier === "FELLOW_GOLD"
              ? "border-amberWarm bg-[#FFF4D6] text-[#8C5A00]"
              : user.verificationTier === "PHONE_VERIFIED"
              ? "border-mint bg-[#DDF9F0] text-[#006B4C]"
              : "border-[#E9E9F2] bg-white text-charcoal"
          }`}
        >
          <span>{user.avatarEmoji}</span>
          <span>{user.trustScore}%</span>
          {user.verificationTier !== "GUEST" && <BadgeCheck className="h-3.5 w-3.5 text-[#1E88E5]" />}
        </button>
      </header>

      {/* Main Scrollable Content */}
      <main className="flex-1 overflow-y-auto px-4 pb-28">
        {tab === "discover" && (
          <div className="space-y-3.5">
            <div className="rounded-[24px] bg-gradient-to-br from-coral via-[#ff7355] to-amberWarm p-4 text-white shadow-soft">
              <span className="inline-block rounded-full bg-white/95 px-2.5 py-0.5 text-[11px] font-bold text-[#006B4C]">
                ✅ Verified Fellows • {filteredDiscover.length} Live
              </span>
              <h1 className="mt-3 font-[family-name:var(--font-outfit)] text-2xl font-extrabold">
                Real People. Real Places.
              </h1>
              <p className="mt-0.5 text-xs text-white/90">
                Small 4–8 person micro-circles in {selectedCity} • Zero awkward crowds
              </p>
            </div>

            {/* 2-Tap Filter Bar */}
            <div className="space-y-2">
              <div className="flex gap-2 overflow-x-auto no-scrollbar">
                {quickCities.map((c) => {
                  const flag = GLOBAL_CITIES_195.find((x) => x.city === c)?.flag ?? "📍";
                  const active = selectedCity.toLowerCase() === c.toLowerCase();
                  return (
                    <button
                      key={c}
                      type="button"
                      onClick={() => setSelectedCity(c)}
                      className={`shrink-0 rounded-full border px-3 py-1.5 text-xs font-semibold ${
                        active ? "border-coral bg-coral text-white" : "border-[#E9E9F2] bg-white text-charcoal"
                      }`}
                    >
                      {flag} {c}
                    </button>
                  );
                })}
                <button
                  type="button"
                  onClick={() => setShowCityModal(true)}
                  className="shrink-0 rounded-full border border-[#E9E9F2] bg-white px-3 py-1.5 text-xs font-semibold text-charcoal"
                >
                  🌍 195 Countries
                </button>
              </div>

              <div className="flex gap-2 overflow-x-auto no-scrollbar">
                {VIBE_CATEGORIES.map((v) => {
                  const active = selectedVibe === v.id;
                  return (
                    <button
                      key={v.id}
                      type="button"
                      onClick={() => setSelectedVibe(v.id)}
                      className={`shrink-0 rounded-full border px-3 py-1.5 text-xs font-semibold ${
                        active
                          ? "border-amberWarm bg-amberWarm text-charcoal"
                          : "border-[#E9E9F2] bg-white text-charcoal"
                      }`}
                    >
                      {v.emoji} {v.label}
                    </button>
                  );
                })}
              </div>
            </div>

            {filteredDiscover.length === 0 ? (
              <div className="rounded-[24px] border border-[#E9E9F2] bg-white p-6 text-center">
                <div className="text-3xl">✨</div>
                <h3 className="mt-2 font-[family-name:var(--font-outfit)] text-lg font-bold text-charcoal">
                  Be the Spark in {selectedCity}!
                </h3>
                <p className="mt-1 text-xs text-[#4B4B66]">
                  No matching events right now. Tap Add Event to start one in 30 seconds.
                </p>
                <div className="mt-4 flex gap-2">
                  <button
                    type="button"
                    onClick={() => setSelectedCity("All Cities")}
                    className="flex-1 rounded-full bg-[#FFE8E9] py-2.5 text-xs font-bold text-coral"
                  >
                    All Cities 🌍
                  </button>
                  <button
                    type="button"
                    onClick={() => setShowAddEventModal(true)}
                    className="flex-1 rounded-full bg-coral py-2.5 text-xs font-bold text-white"
                  >
                    Add Event +
                  </button>
                </div>
              </div>
            ) : (
              filteredDiscover.map((c) => (
                <ActionCard
                  key={c.id}
                  circle={c}
                  currentUserId={user.id}
                  onJoinOrOpen={handleJoinOrOpen}
                />
              ))
            )}
          </div>
        )}

        {tab === "my_circles" && (
          <div className="space-y-3.5">
            <div>
              <h2 className="font-[family-name:var(--font-outfit)] text-xl font-bold text-charcoal">
                My Active Circles 💬
              </h2>
              <p className="text-xs text-[#7B7B94]">
                Rooms auto-archive 24h after meetup so chats turn into real memories.
              </p>
            </div>
            {myCircles.length === 0 ? (
              <div className="rounded-[24px] border border-[#E9E9F2] bg-white p-6 text-center">
                <div className="text-3xl">🌱</div>
                <p className="mt-2 text-sm font-bold text-charcoal">No Circles Joined Yet</p>
                <button
                  type="button"
                  onClick={() => setTab("discover")}
                  className="mt-3 rounded-full bg-coral px-5 py-2.5 text-xs font-bold text-white"
                >
                  Browse Local Circles 🔥
                </button>
              </div>
            ) : (
              myCircles.map((c) => (
                <ActionCard
                  key={c.id}
                  circle={c}
                  currentUserId={user.id}
                  onJoinOrOpen={handleJoinOrOpen}
                />
              ))
            )}
          </div>
        )}

        {tab === "profile" && (
          <div className="space-y-3.5">
            <div className="rounded-[24px] border border-[#E9E9F2] bg-white p-5 shadow-soft">
              <div className="flex items-center gap-3.5">
                <div className="flex h-16 w-16 items-center justify-center rounded-full bg-[#FFE8E9] text-3xl">
                  {user.avatarEmoji}
                </div>
                <div>
                  <div className="flex items-center gap-1.5">
                    <h2 className="font-[family-name:var(--font-outfit)] text-lg font-bold text-charcoal">
                      {user.nickname}
                    </h2>
                    {user.verificationTier !== "GUEST" && (
                      <BadgeCheck className="h-5 w-5 text-[#1E88E5]" />
                    )}
                  </div>
                  <p className="text-xs font-semibold text-[#7B7B94]">
                    {user.verificationTier === "FELLOW_GOLD"
                      ? "🏅 Gold Fellow • Up to 12 spots"
                      : user.verificationTier === "PHONE_VERIFIED"
                      ? "✅ Verified Fellow • Up to 8 spots"
                      : "🌱 Guest Fellow • Up to 6 spots"}
                  </p>
                </div>
              </div>

              <div className="mt-4 rounded-2xl bg-[#DDF9F0] p-3.5">
                <div className="flex justify-between text-xs font-bold text-[#006B4C]">
                  <span>Attendance Trust Score</span>
                  <span>{user.trustScore}% Show-up</span>
                </div>
                <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-white">
                  <div className="h-full bg-mint" style={{ width: `${user.trustScore}%` }} />
                </div>
              </div>

              {user.verificationTier !== "FELLOW_GOLD" && (
                <div className="mt-4 space-y-2">
                  {user.verificationTier === "GUEST" && (
                    <button
                      type="button"
                      onClick={() => {
                        setUser({ ...user, isGuest: false, verificationTier: "PHONE_VERIFIED", trustScore: Math.max(user.trustScore, 96) });
                        notify("✅ Verified Fellow badge unlocked!");
                      }}
                      className="w-full rounded-full bg-[#1E88E5] py-2.5 text-xs font-bold text-white"
                    >
                      1-Click Verify Fellow Badge ✅
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={() => {
                      setUser({ ...user, isGuest: false, verificationTier: "FELLOW_GOLD", trustScore: 99 });
                      notify("🏅 Gold Fellow unlocked!");
                    }}
                    className="w-full rounded-full border border-amberWarm py-2.5 text-xs font-bold text-[#8C5A00]"
                  >
                    Unlock Gold Fellow 🏅 (Host up to 12)
                  </button>
                </div>
              )}
            </div>

            <div className="rounded-[24px] border border-[#E9E9F2] bg-white p-4">
              <h3 className="font-[family-name:var(--font-outfit)] text-base font-bold text-charcoal">
                Patungan & Receipts Wallet 💸
              </h3>
              {receipts.length === 0 ? (
                <p className="mt-2 text-xs text-[#7B7B94]">
                  No split-bill transactions yet. Paid receipts appear here immediately.
                </p>
              ) : (
                <div className="mt-2.5 space-y-2">
                  {receipts.map((tx) => (
                    <div
                      key={tx.id}
                      className="flex items-center justify-between rounded-2xl bg-offwhite px-3 py-2.5"
                    >
                      <div>
                        <div className="text-xs font-bold text-charcoal">{tx.circleTitle}</div>
                        <div className="text-[11px] text-[#7B7B94]">
                          {tx.method} • {tx.referenceCode}
                        </div>
                      </div>
                      <span className="rounded-full bg-[#DDF9F0] px-2.5 py-1 text-[11px] font-bold text-[#006B4C]">
                        Rp {formatIdr(tx.amountIdr)} ✅
                      </span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}
      </main>

      {/* Floating Bottom Navigation Bar */}
      <nav className="fixed bottom-3 left-1/2 z-40 w-[calc(100%-24px)] max-w-[456px] -translate-x-1/2 rounded-full border border-[#E9E9F2] bg-white px-2 py-1.5 shadow-xl">
        <div className="flex items-center justify-between gap-1">
          <button
            type="button"
            onClick={() => setTab("discover")}
            className={`flex flex-1 flex-col items-center rounded-full py-1.5 text-[11px] font-semibold ${
              tab === "discover" ? "bg-[#FFE8E9] text-coral" : "text-[#4B4B66]"
            }`}
          >
            <Compass className="h-5 w-5" />
            <span>Discover</span>
          </button>

          <button
            type="button"
            onClick={() => setTab("my_circles")}
            className={`relative flex flex-1 flex-col items-center rounded-full py-1.5 text-[11px] font-semibold ${
              tab === "my_circles" ? "bg-[#FFE8E9] text-coral" : "text-[#4B4B66]"
            }`}
          >
            <MessageCircle className="h-5 w-5" />
            <span>My Circles</span>
            {myCircles.length > 0 && (
              <span className="absolute right-4 top-1 flex h-4 w-4 items-center justify-center rounded-full bg-mint text-[9px] font-bold text-white">
                {myCircles.length}
              </span>
            )}
          </button>

          <button
            type="button"
            onClick={() => setShowAddEventModal(true)}
            className="spring-tap flex items-center gap-1 rounded-full bg-coral px-3.5 py-2.5 text-xs font-bold text-white shadow-sm"
          >
            <Plus className="h-4 w-4" />
            <span>Add Event</span>
          </button>

          <button
            type="button"
            onClick={() => setTab("profile")}
            className={`flex flex-1 flex-col items-center rounded-full py-1.5 text-[11px] font-semibold ${
              tab === "profile" ? "bg-[#FFE8E9] text-coral" : "text-[#4B4B66]"
            }`}
          >
            <User className="h-5 w-5" />
            <span>Profile</span>
          </button>
        </div>
      </nav>

      {toast && (
        <div className="fixed top-16 left-1/2 z-50 -translate-x-1/2 rounded-full bg-charcoal px-4 py-2 text-xs font-semibold text-white shadow-lg">
          {toast}
        </div>
      )}

      {showCityModal && (
        <CityModal
          selectedCity={selectedCity}
          onSelect={setSelectedCity}
          onClose={() => setShowCityModal(false)}
          onNotify={notify}
        />
      )}

      {showAddEventModal && (
        <AddEventModal
          currentUser={user}
          initialCity={selectedCity}
          onClose={() => setShowAddEventModal(false)}
          onPublish={async (payload) => {
            const res = await fetch("/api/circles", {
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: JSON.stringify({
                ...payload,
                hostId: user.id,
                hostName: user.nickname,
                hostEmoji: user.avatarEmoji,
                hostVerified: user.verificationTier !== "GUEST",
                hostTrustScore: user.trustScore
              })
            });
            const data = await res.json();
            if (data.circle) {
              setCircles((prev) => [data.circle, ...prev]);
              setSelectedCity(data.circle.cityName);
              setSelectedVibe("ALL");
              setShowAddEventModal(false);
              setActiveCircleId(data.circle.id);
              notify(`🚀 Event live in ${data.circle.cityName}!`);
            }
          }}
        />
      )}
    </div>
  );
}
