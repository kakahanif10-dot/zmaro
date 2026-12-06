"use client";

import { useState } from "react";
import { X } from "lucide-react";
import { CircleItem, formatIdr } from "@/lib/types";

interface PatunganModalProps {
  circle: CircleItem;
  currentUserId: string;
  onPay: (method: "QRIS" | "GoPay" | "Stripe") => Promise<void>;
  onClose: () => void;
}

export function PatunganModal({ circle, currentUserId, onPay, onClose }: PatunganModalProps) {
  const [method, setMethod] = useState<"QRIS" | "GoPay" | "Stripe">("QRIS");
  const [busy, setBusy] = useState(false);

  const myMember = circle.members.find((m) => m.userId === currentUserId);
  const alreadyPaid = myMember?.patunganStatus === "PAID";
  const paidCount = circle.members.filter((m) => m.patunganStatus === "PAID").length;

  const handlePay = async () => {
    setBusy(true);
    await onPay(method);
    setBusy(false);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-end justify-center bg-charcoal/40 backdrop-blur-sm">
      <div className="w-full max-w-[480px] rounded-t-[28px] bg-white p-5 shadow-2xl">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="font-[family-name:var(--font-outfit)] text-xl font-bold text-charcoal">
              💸 Transparent Split-Bill
            </h2>
            <p className="text-xs text-[#7B7B94]">{circle.patunganLabel || "Shared activity cost"}</p>
          </div>
          <button type="button" onClick={onClose} className="rounded-full p-2 hover:bg-[#F3F3F8]">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="mt-3 inline-block rounded-full bg-[#FFF4D6] px-3 py-1 text-xs font-bold text-[#8C5A00]">
          Rp {formatIdr(circle.patunganPerPersonIdr)} / person
        </div>

        <div className="mt-4 text-xs font-bold text-charcoal">
          Fellows Split Status ({paidCount}/{circle.members.length} Paid)
        </div>
        <div className="mt-2 max-h-48 space-y-2 overflow-y-auto">
          {circle.members.map((m) => {
            const paid = m.patunganStatus === "PAID";
            return (
              <div
                key={m.userId}
                className="flex items-center justify-between rounded-2xl bg-offwhite px-3 py-2"
              >
                <div className="flex items-center gap-2 text-sm">
                  <span>{m.avatarEmoji}</span>
                  <span className="font-medium text-charcoal">{m.displayName}</span>
                </div>
                <span
                  className={`rounded-full px-2.5 py-0.5 text-[11px] font-bold ${
                    paid ? "bg-[#DDF9F0] text-[#006B4C]" : "bg-[#FFF4D6] text-[#8C5A00]"
                  }`}
                >
                  {paid ? "Paid ✅" : "Pending ⏳"}
                </span>
              </div>
            );
          })}
        </div>

        {!alreadyPaid ? (
          <>
            <div className="mt-4 grid grid-cols-3 gap-2">
              {(["QRIS", "GoPay", "Stripe"] as const).map((m) => (
                <button
                  key={m}
                  type="button"
                  onClick={() => setMethod(m)}
                  className={`rounded-full border py-2 text-xs font-bold ${
                    method === m
                      ? "border-coral bg-[#FFE8E9] text-coral"
                      : "border-[#E9E9F2] bg-offwhite text-charcoal"
                  }`}
                >
                  {m === "QRIS" ? "⚡ QRIS" : m === "GoPay" ? "💚 GoPay" : "💳 Stripe"}
                </button>
              ))}
            </div>
            <button
              type="button"
              disabled={busy}
              onClick={handlePay}
              className="spring-tap mt-4 w-full rounded-full bg-mint py-3.5 text-sm font-bold text-white"
            >
              {busy ? "Processing..." : `Pay Rp ${formatIdr(circle.patunganPerPersonIdr)} via ${method} ✅`}
            </button>
          </>
        ) : (
          <div className="mt-4 rounded-2xl bg-[#DDF9F0] p-3 text-xs font-semibold text-[#006B4C]">
            ✅ Your patungan is settled! Thank you for keeping meetups fair & transparent.
          </div>
        )}
      </div>
    </div>
  );
}
