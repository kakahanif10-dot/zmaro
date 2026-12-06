"use client";

import { useState } from "react";
import { X } from "lucide-react";
import { GuestUser, VIBE_CATEGORIES } from "@/lib/types";

interface AddEventModalProps {
  currentUser: GuestUser;
  initialCity: string;
  onClose: () => void;
  onPublish: (payload: {
    emoji: string;
    title: string;
    description: string;
    cityName: string;
    microLocation: string;
    timeLabel: string;
    startsInMinutes: number;
    categoryId: string;
    maxSpots: number;
    patunganPerPersonIdr: number;
    patunganLabel: string;
  }) => Promise<void>;
}

const EMOJIS = ["🏸", "☕", "🏃", "💻", "📚", "🪴", "🎲", "🍜", "📸"];
const CITIES = ["Batu", "Malang", "Jakarta", "Bandung", "Bali", "Singapore", "Tokyo", "London"];
const TIMES = [
  { chip: "In 20 mins", label: "In 20 mins (Live)", mins: 20 },
  { chip: "Today, 18:30", label: "Today, 18:30 WIB", mins: 120 },
  { chip: "Tomorrow, 07:00", label: "Tomorrow, 07:00 WIB", mins: 840 }
];

export function AddEventModal({ currentUser, initialCity, onClose, onPublish }: AddEventModalProps) {
  const [emoji, setEmoji] = useState("☕");
  const [title, setTitle] = useState("");
  const [microLocation, setMicroLocation] = useState("");
  const [cityName, setCityName] = useState(initialCity === "All Cities" ? "Batu" : initialCity);
  const [categoryId, setCategoryId] = useState("COFFEE");
  const [timeIdx, setTimeIdx] = useState(0);
  const [maxSpots, setMaxSpots] = useState(6);
  const [enablePatungan, setEnablePatungan] = useState(false);
  const [patunganAmount, setPatunganAmount] = useState("25000");
  const [patunganLabel, setPatunganLabel] = useState("Shared table / court split");
  const [description, setDescription] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const spotOptions =
    currentUser.verificationTier === "FELLOW_GOLD"
      ? [4, 6, 8, 10, 12]
      : currentUser.verificationTier === "PHONE_VERIFIED"
      ? [4, 5, 6, 7, 8]
      : [4, 5, 6];

  const submit = async () => {
    if (!title.trim() || !microLocation.trim()) return;
    setSubmitting(true);
    await onPublish({
      emoji,
      title: title.trim(),
      description: description.trim(),
      cityName,
      microLocation: microLocation.trim(),
      timeLabel: TIMES[timeIdx].label,
      startsInMinutes: TIMES[timeIdx].mins,
      categoryId,
      maxSpots,
      patunganPerPersonIdr: enablePatungan ? Number(patunganAmount) || 0 : 0,
      patunganLabel: enablePatungan ? patunganLabel.trim() : ""
    });
    setSubmitting(false);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-end justify-center bg-charcoal/40 backdrop-blur-sm">
      <div className="max-h-[92dvh] w-full max-w-[480px] overflow-y-auto rounded-t-[28px] bg-white p-5 shadow-2xl">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="font-[family-name:var(--font-outfit)] text-xl font-bold text-charcoal">
              Add Event ✨
            </h2>
            <p className="text-xs text-[#7B7B94]">Instant publish • Capped for real friendship</p>
          </div>
          <button type="button" onClick={onClose} className="rounded-full p-2 hover:bg-[#F3F3F8]">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="mt-4 flex gap-2 overflow-x-auto no-scrollbar">
          {EMOJIS.map((em) => (
            <button
              key={em}
              type="button"
              onClick={() => setEmoji(em)}
              className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-full text-xl ${
                emoji === em ? "bg-[#FFE8E9] ring-2 ring-coral" : "bg-offwhite"
              }`}
            >
              {em}
            </button>
          ))}
        </div>

        <input
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="Event Title (e.g. Sunset Kopi & Sketch)"
          className="mt-3 w-full rounded-2xl border border-[#E9E9F2] px-3.5 py-2.5 text-sm outline-none focus:border-coral"
        />

        <input
          value={microLocation}
          onChange={(e) => setMicroLocation(e.target.value)}
          placeholder="Exact Spot (e.g. GOR Ganesha, Batu)"
          className="mt-2.5 w-full rounded-2xl border border-[#E9E9F2] px-3.5 py-2.5 text-sm outline-none focus:border-coral"
        />

        <div className="mt-3 flex gap-2 overflow-x-auto no-scrollbar">
          {CITIES.map((c) => (
            <button
              key={c}
              type="button"
              onClick={() => setCityName(c)}
              className={`shrink-0 rounded-full border px-3 py-1.5 text-xs font-semibold ${
                cityName === c ? "border-coral bg-coral text-white" : "border-[#E9E9F2] bg-offwhite text-charcoal"
              }`}
            >
              📍 {c}
            </button>
          ))}
        </div>

        <div className="mt-2 flex gap-2 overflow-x-auto no-scrollbar">
          {VIBE_CATEGORIES.filter((v) => v.id !== "ALL").map((v) => (
            <button
              key={v.id}
              type="button"
              onClick={() => setCategoryId(v.id)}
              className={`shrink-0 rounded-full border px-3 py-1.5 text-xs font-semibold ${
                categoryId === v.id
                  ? "border-amberWarm bg-amberWarm text-charcoal"
                  : "border-[#E9E9F2] bg-offwhite text-charcoal"
              }`}
            >
              {v.emoji} {v.label}
            </button>
          ))}
        </div>

        <div className="mt-3 flex gap-2">
          {TIMES.map((t, idx) => (
            <button
              key={t.chip}
              type="button"
              onClick={() => setTimeIdx(idx)}
              className={`flex-1 rounded-full border py-1.5 text-xs font-semibold ${
                timeIdx === idx ? "border-coral bg-[#FFE8E9] text-coral" : "border-[#E9E9F2] bg-offwhite"
              }`}
            >
              {t.chip}
            </button>
          ))}
        </div>

        <div className="mt-3">
          <div className="mb-1.5 flex items-center justify-between text-xs font-bold text-charcoal">
            <span>Micro-Group Size</span>
            <span className="text-[#7B7B94]">Max {spotOptions[spotOptions.length - 1]}</span>
          </div>
          <div className="flex gap-2">
            {spotOptions.map((n) => (
              <button
                key={n}
                type="button"
                onClick={() => setMaxSpots(n)}
                className={`flex-1 rounded-full border py-2 text-xs font-bold ${
                  maxSpots === n ? "border-mint bg-[#DDF9F0] text-[#006B4C]" : "border-[#E9E9F2] bg-offwhite"
                }`}
              >
                {n}
              </button>
            ))}
          </div>
        </div>

        <div className="mt-3 rounded-2xl border border-[#E9E9F2] bg-offwhite p-3">
          <div className="flex items-center justify-between">
            <div>
              <div className="text-xs font-bold text-charcoal">💸 Add Split-Bill / Patungan</div>
              <div className="text-[11px] text-[#7B7B94]">Transparent court/table share</div>
            </div>
            <input
              type="checkbox"
              checked={enablePatungan}
              onChange={(e) => setEnablePatungan(e.target.checked)}
              className="h-5 w-5 accent-mint"
            />
          </div>
          {enablePatungan && (
            <div className="mt-2.5 space-y-2">
              <input
                type="number"
                value={patunganAmount}
                onChange={(e) => setPatunganAmount(e.target.value)}
                placeholder="Amount per person (Rp)"
                className="w-full rounded-xl border border-[#E9E9F2] bg-white px-3 py-2 text-xs"
              />
              <input
                value={patunganLabel}
                onChange={(e) => setPatunganLabel(e.target.value)}
                placeholder="What is it for?"
                className="w-full rounded-xl border border-[#E9E9F2] bg-white px-3 py-2 text-xs"
              />
            </div>
          )}
        </div>

        <textarea
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Quick vibe note (optional)"
          rows={2}
          className="mt-3 w-full rounded-2xl border border-[#E9E9F2] px-3.5 py-2 text-sm outline-none focus:border-coral"
        />

        <button
          type="button"
          disabled={!title.trim() || !microLocation.trim() || submitting}
          onClick={submit}
          className="spring-tap mt-4 w-full rounded-full bg-coral py-3.5 text-sm font-bold text-white disabled:opacity-45"
        >
          {submitting ? "Publishing..." : "Publish Live & Open Chat 🚀"}
        </button>
      </div>
    </div>
  );
}
