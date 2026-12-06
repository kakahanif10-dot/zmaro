"use client";

import { useState } from "react";
import { Search, MapPin, X, CheckCircle2 } from "lucide-react";
import { GLOBAL_CITIES_195, findNearestCity } from "@/lib/directory195";

interface CityModalProps {
  selectedCity: string;
  onSelect: (city: string) => void;
  onClose: () => void;
  onNotify: (msg: string) => void;
}

export function CityModal({ selectedCity, onSelect, onClose, onNotify }: CityModalProps) {
  const [query, setQuery] = useState("");
  const filtered = GLOBAL_CITIES_195.filter(
    (c) =>
      c.city.toLowerCase().includes(query.toLowerCase()) ||
      c.country.toLowerCase().includes(query.toLowerCase())
  );

  const handleAutoDetect = () => {
    if (!navigator.geolocation) {
      onSelect("Batu");
      onNotify("📍 Defaulted to 🇮🇩 Batu");
      onClose();
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const nearest = findNearestCity(pos.coords.latitude, pos.coords.longitude);
        onSelect(nearest.city);
        onNotify(`📍 Switched to ${nearest.flag} ${nearest.city}`);
        onClose();
      },
      () => {
        onSelect("Batu");
        onNotify("📍 Location off — switched to 🇮🇩 Batu");
        onClose();
      },
      { timeout: 5000 }
    );
  };

  return (
    <div className="fixed inset-0 z-50 flex items-end justify-center bg-charcoal/40 backdrop-blur-sm">
      <div className="w-full max-w-[480px] rounded-t-[28px] bg-white p-5 shadow-2xl">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="font-[family-name:var(--font-outfit)] text-xl font-bold text-charcoal">
              Pick Your City 🌍
            </h2>
            <p className="text-xs text-[#7B7B94]">{GLOBAL_CITIES_195.length} cities across 195 countries</p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="rounded-full p-2 text-[#4B4B66] hover:bg-[#F3F3F8]"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <button
          type="button"
          onClick={handleAutoDetect}
          className="spring-tap mt-3 flex w-full items-center justify-center gap-2 rounded-full border border-mint py-2.5 text-sm font-bold text-[#006B4C]"
        >
          <MapPin className="h-4 w-4" />
          Auto-Detect Nearest City
        </button>

        <div className="relative mt-3">
          <Search className="absolute left-3.5 top-3 h-4 w-4 text-[#7B7B94]" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search city or country (e.g. Batu, Japan)..."
            className="w-full rounded-full border border-[#E9E9F2] bg-offwhite py-2.5 pl-10 pr-4 text-sm outline-none focus:border-coral"
          />
        </div>

        <div className="mt-3 max-h-[50dvh] space-y-2 overflow-y-auto pr-1">
          <button
            type="button"
            onClick={() => {
              onSelect("All Cities");
              onClose();
            }}
            className={`flex w-full items-center justify-between rounded-2xl border p-3 text-left ${
              selectedCity === "All Cities" ? "border-coral bg-[#FFE8E9]" : "border-[#E9E9F2] bg-offwhite"
            }`}
          >
            <div className="flex items-center gap-3">
              <span className="text-xl">🌏</span>
              <div>
                <div className="text-sm font-bold text-charcoal">All Cities</div>
                <div className="text-xs text-[#7B7B94]">Browse every live circle worldwide</div>
              </div>
            </div>
            {selectedCity === "All Cities" && <CheckCircle2 className="h-5 w-5 text-coral" />}
          </button>

          {filtered.map((entry) => {
            const active = selectedCity.toLowerCase() === entry.city.toLowerCase();
            return (
              <button
                key={`${entry.city}_${entry.country}`}
                type="button"
                onClick={() => {
                  onSelect(entry.city);
                  onClose();
                }}
                className={`flex w-full items-center justify-between rounded-2xl border p-3 text-left ${
                  active ? "border-coral bg-[#FFE8E9]" : "border-[#E9E9F2] bg-offwhite"
                }`}
              >
                <div className="flex items-center gap-3">
                  <span className="text-xl">{entry.flag}</span>
                  <div>
                    <div className="text-sm font-bold text-charcoal">{entry.city}</div>
                    <div className="text-xs text-[#7B7B94]">{entry.country}</div>
                  </div>
                </div>
                {active && <CheckCircle2 className="h-5 w-5 text-coral" />}
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
}
