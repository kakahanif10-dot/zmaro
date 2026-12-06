"use client";

import { BadgeCheck } from "lucide-react";
import { CircleItem, formatIdr } from "@/lib/types";

interface ActionCardProps {
  circle: CircleItem;
  currentUserId: string;
  onJoinOrOpen: (circleId: string) => void;
}

export function ActionCard({ circle, currentUserId, onJoinOrOpen }: ActionCardProps) {
  const isJoined = circle.members.some((m) => m.userId === currentUserId);
  const isFull = circle.members.length >= circle.maxSpots && !isJoined;
  const spotsLeft = Math.max(circle.maxSpots - circle.members.length, 0);

  return (
    <article
      className={`rounded-[24px] bg-white p-4 shadow-soft border transition-all ${
        isJoined ? "border-mint/60" : "border-[#E9E9F2]"
      }`}
    >
      <div className="flex items-start gap-3">
        <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-[#FFE8E9] text-2xl">
          {circle.emoji}
        </div>
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center gap-1.5 mb-1">
            <span className="rounded-full bg-[#F3F3F8] px-2.5 py-0.5 text-[11px] font-semibold text-[#4B4B66]">
              {circle.countryFlag} {circle.cityName}
            </span>
            {isJoined && (
              <span className="rounded-full bg-[#DDF9F0] px-2.5 py-0.5 text-[11px] font-semibold text-[#006B4C]">
                Joined ✅
              </span>
            )}
          </div>
          <h3 className="font-[family-name:var(--font-outfit)] text-lg font-bold leading-snug text-charcoal">
            {circle.title}
          </h3>
        </div>
      </div>

      <div className="mt-3 rounded-2xl bg-offwhite px-3 py-2.5 text-sm font-semibold text-charcoal">
        📍 {circle.microLocation} • {circle.timeLabel}
      </div>

      <p className="mt-2.5 line-clamp-2 text-sm text-[#4B4B66]">{circle.description}</p>

      <div className="mt-3 flex items-center justify-between gap-2">
        <div className="flex items-center gap-2 min-w-0">
          <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#FFF4D6] text-sm">
            {circle.hostEmoji}
          </span>
          <span className="truncate text-sm font-semibold text-charcoal">{circle.hostName}</span>
          {circle.hostVerified && <BadgeCheck className="h-4 w-4 shrink-0 text-[#1E88E5]" />}
        </div>
        <span className="shrink-0 rounded-full bg-[#DDF9F0] px-2.5 py-1 text-[11px] font-bold text-[#006B4C]">
          {circle.hostTrustScore}% Show-up Rate
        </span>
      </div>

      <div className="mt-3 flex items-center justify-between gap-2">
        <div className="flex items-center gap-2.5">
          <div className="flex -space-x-2">
            {circle.members.slice(0, 4).map((m) => (
              <span
                key={m.userId}
                className="flex h-7 w-7 items-center justify-center rounded-full border-2 border-white bg-[#FFE8E9] text-xs"
                title={m.displayName}
              >
                {m.avatarEmoji}
              </span>
            ))}
          </div>
          <div className="leading-tight">
            <div className="text-xs font-bold text-charcoal">
              {circle.members.length}/{circle.maxSpots} Spots Filled
            </div>
            <div className={`text-[11px] font-medium ${spotsLeft <= 2 ? "text-coral" : "text-[#7B7B94]"}`}>
              {spotsLeft === 0 ? "Circle full" : `${spotsLeft} spot${spotsLeft === 1 ? "" : "s"} left`}
            </div>
          </div>
        </div>

        {circle.patunganPerPersonIdr > 0 ? (
          <span className="rounded-full border border-amberWarm/40 bg-[#FFF4D6] px-2.5 py-1 text-[11px] font-bold text-[#8C5A00]">
            💸 Rp {formatIdr(circle.patunganPerPersonIdr)}/org
          </span>
        ) : (
          <span className="rounded-full bg-[#F3F3F8] px-2.5 py-1 text-[11px] font-semibold text-[#4B4B66]">
            ✨ Free Meetup
          </span>
        )}
      </div>

      <button
        type="button"
        disabled={isFull}
        onClick={() => onJoinOrOpen(circle.id)}
        className={`spring-tap mt-3.5 w-full rounded-full py-3 text-sm font-bold transition-colors ${
          isJoined
            ? "bg-mint text-white"
            : isFull
            ? "bg-[#F3F3F8] text-[#7B7B94] cursor-not-allowed"
            : "bg-coral text-white shadow-sm hover:bg-[#eb4c51]"
        }`}
      >
        {isJoined
          ? "Open Circle Chat 💬"
          : isFull
          ? `Circle Full (${circle.maxSpots}/${circle.maxSpots})`
          : "Join Circle & Chat 🚀"}
      </button>
    </article>
  );
}
