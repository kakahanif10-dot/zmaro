"use client";

import { useState } from "react";
import { ArrowLeft, BadgeCheck, Flag, MapPin, Send } from "lucide-react";
import { CircleItem, CircleMessage, GuestUser, formatIdr } from "@/lib/types";
import { PatunganModal } from "./PatunganModal";

interface ChatRoomProps {
  circle: CircleItem;
  currentUser: GuestUser;
  messages: CircleMessage[];
  onBack: () => void;
  onSendMessage: (content: string, type?: "TEXT" | "ICEBREAKER") => Promise<void>;
  onReact: (messageId: string, emoji: string) => void;
  onCheckIn: (note: string) => void;
  onPayPatungan: (method: "QRIS" | "GoPay" | "Stripe") => Promise<void>;
  onReportMessage: (messageId: string) => Promise<void>;
}

const ICEBREAKERS = [
  "👋 Halo semuanya! Baru pertama kali ikut nih",
  "📍 Titik kumpul persisnya di sebelah mana?",
  "⏰ OTW lokasi!"
];

export function ChatRoom({
  circle,
  currentUser,
  messages,
  onBack,
  onSendMessage,
  onReact,
  onCheckIn,
  onPayPatungan,
  onReportMessage
}: ChatRoomProps) {
  const [text, setText] = useState("");
  const [showPatungan, setShowPatungan] = useState(false);

  const myMember = circle.members.find((m) => m.userId === currentUser.id);
  const isCheckedIn = Boolean(myMember?.isCheckedIn);
  const isPaid = myMember?.patunganStatus === "PAID";
  const paidCount = circle.members.filter((m) => m.patunganStatus === "PAID").length;

  const handleCheckIn = () => {
    if (!navigator.geolocation) {
      onCheckIn(circle.microLocation);
      return;
    }
    navigator.geolocation.getCurrentPosition(
      () => onCheckIn(`${circle.microLocation} (GPS verified)`),
      () => onCheckIn(`${circle.microLocation} (Manual confirm)`),
      { timeout: 4000 }
    );
  };

  const handleSend = async () => {
    if (!text.trim()) return;
    const msg = text;
    setText("");
    await onSendMessage(msg, "TEXT");
  };

  return (
    <div className="flex h-[100dvh] flex-col bg-offwhite">
      <header className="flex items-center gap-2.5 border-b border-[#E9E9F2] bg-white px-3 py-2.5">
        <button type="button" onClick={onBack} className="rounded-full p-2 hover:bg-[#F3F3F8]">
          <ArrowLeft className="h-5 w-5 text-charcoal" />
        </button>
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl bg-[#FFE8E9] text-xl">
          {circle.emoji}
        </div>
        <div className="min-w-0 flex-1">
          <h2 className="truncate font-[family-name:var(--font-outfit)] text-base font-bold text-charcoal">
            {circle.title}
          </h2>
          <p className="truncate text-[11px] text-[#7B7B94]">
            ⏳ Archives {circle.archiveAfterHours}h after meetup • {circle.members.length}/{circle.maxSpots} fellows
          </p>
        </div>
      </header>

      <div className="mx-3 mt-2.5 rounded-[22px] border border-[#E9E9F2] bg-white p-3.5 shadow-soft">
        <div className="flex items-center justify-between gap-2">
          <div className="min-w-0">
            <div className="truncate text-xs font-bold text-charcoal">📍 {circle.microLocation}</div>
            <div className="text-[11px] text-[#7B7B94]">🕒 {circle.timeLabel}</div>
          </div>
          <a
            href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(
              `${circle.microLocation} ${circle.cityName}`
            )}`}
            target="_blank"
            rel="noreferrer"
            className="shrink-0 rounded-full border border-[#E9E9F2] px-3 py-1.5 text-xs font-bold text-charcoal"
          >
            Maps 🗺️
          </a>
        </div>

        <div className="mt-2.5 flex gap-2">
          <button
            type="button"
            disabled={isCheckedIn}
            onClick={handleCheckIn}
            className={`spring-tap flex flex-1 items-center justify-center gap-1.5 rounded-full py-2 text-xs font-bold ${
              isCheckedIn ? "bg-[#DDF9F0] text-[#006B4C]" : "bg-mint text-white"
            }`}
          >
            <MapPin className="h-3.5 w-3.5" />
            {isCheckedIn ? "Checked In ✅" : "📍 I'm Here!"}
          </button>

          {circle.patunganPerPersonIdr > 0 && (
            <button
              type="button"
              onClick={() => setShowPatungan(true)}
              className={`spring-tap flex-1 rounded-full py-2 text-xs font-bold ${
                isPaid ? "bg-[#DDF9F0] text-[#006B4C]" : "bg-[#FFF4D6] text-[#8C5A00]"
              }`}
            >
              {isPaid
                ? `💸 Paid (${paidCount}/${circle.members.length})`
                : `💸 Pay Rp ${formatIdr(circle.patunganPerPersonIdr)}`}
            </button>
          )}
        </div>
      </div>

      <div className="flex-1 space-y-2.5 overflow-y-auto px-3 py-3">
        {messages.map((msg) => {
          const isSystem = msg.senderId === "system" || msg.type === "CHECKIN" || msg.type === "PATUNGAN";
          if (isSystem) {
            return (
              <div
                key={msg.id}
                className={`rounded-2xl px-3.5 py-2 text-xs font-medium ${
                  msg.type === "CHECKIN" || msg.type === "PATUNGAN"
                    ? "bg-[#DDF9F0] text-[#006B4C]"
                    : "bg-[#F3F3F8] text-[#4B4B66]"
                }`}
              >
                {msg.content}
              </div>
            );
          }

          const mine = msg.senderId === currentUser.id;
          return (
            <div key={msg.id} className={`flex flex-col ${mine ? "items-end" : "items-start"}`}>
              <div
                className={`max-w-[82%] rounded-2xl px-3.5 py-2.5 text-sm ${
                  mine
                    ? "rounded-br-sm bg-coral text-white"
                    : "rounded-bl-sm border border-[#E9E9F2] bg-white text-charcoal"
                }`}
              >
                {!mine && (
                  <div className="mb-1 flex items-center gap-1 text-[11px] font-bold text-coral">
                    <span>{msg.senderEmoji}</span>
                    <span>{msg.senderName}</span>
                    {msg.senderVerified && <BadgeCheck className="h-3 w-3 text-[#1E88E5]" />}
                  </div>
                )}
                <p>{msg.content}</p>
                {!mine && (
                  <div className="mt-1 flex justify-end">
                    <button
                      type="button"
                      onClick={() => onReportMessage(msg.id)}
                      title="Report & Hide"
                      className="text-[#7B7B94] hover:text-coral"
                    >
                      <Flag className="h-3 w-3" />
                    </button>
                  </div>
                )}
              </div>

              <div className="mt-1 flex gap-1">
                {Object.entries(msg.reactions ?? {}).map(([emoji, count]) => (
                  <button
                    key={emoji}
                    type="button"
                    onClick={() => onReact(msg.id, emoji)}
                    className="rounded-full border border-[#E9E9F2] bg-white px-2 py-0.5 text-[11px]"
                  >
                    {emoji} {count}
                  </button>
                ))}
                {Object.keys(msg.reactions ?? {}).length === 0 && (
                  <button
                    type="button"
                    onClick={() => onReact(msg.id, "❤️")}
                    className="rounded-full bg-[#F3F3F8] px-2 py-0.5 text-[11px]"
                  >
                    ❤️
                  </button>
                )}
              </div>
            </div>
          );
        })}
      </div>

      <div className="flex gap-2 overflow-x-auto px-3 pb-2 no-scrollbar">
        {ICEBREAKERS.map((prompt) => (
          <button
            key={prompt}
            type="button"
            onClick={() => onSendMessage(prompt, "ICEBREAKER")}
            className="shrink-0 rounded-full border border-amberWarm/40 bg-[#FFF4D6] px-3 py-1.5 text-[11px] font-semibold text-[#8C5A00]"
          >
            {prompt}
          </button>
        ))}
      </div>

      <div className="flex items-center gap-2 border-t border-[#E9E9F2] bg-white px-3 py-2.5">
        <input
          value={text}
          onChange={(e) => setText(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === "Enter") handleSend();
          }}
          placeholder={`Message fellows in ${circle.cityName}...`}
          className="flex-1 rounded-full border border-[#E9E9F2] bg-offwhite px-4 py-2.5 text-sm outline-none focus:border-coral"
        />
        <button
          type="button"
          onClick={handleSend}
          aria-label="Send message"
          className="spring-tap flex h-11 w-11 items-center justify-center rounded-full bg-coral text-white"
        >
          <Send className="h-4 w-4" />
        </button>
      </div>

      {showPatungan && (
        <PatunganModal
          circle={circle}
          currentUserId={currentUser.id}
          onPay={onPayPatungan}
          onClose={() => setShowPatungan(false)}
        />
      )}
    </div>
  );
}
