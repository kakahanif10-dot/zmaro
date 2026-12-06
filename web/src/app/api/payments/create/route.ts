import { NextRequest, NextResponse } from "next/server";
import { appendMessage, createReceipt, sanitizeText } from "@/lib/serverStore";

export async function POST(req: NextRequest) {
  const body = await req.json();
  const circleId = sanitizeText(String(body.circleId ?? ""), 64);
  const userId = sanitizeText(String(body.userId ?? ""), 64);
  const amountIdr = Math.max(Number(body.amountIdr ?? 0), 0);

  if (!circleId || !userId || amountIdr <= 0) {
    return NextResponse.json({ error: "Invalid payment payload" }, { status: 400 });
  }

  const ref = `ZMR-${Math.floor(100000 + Math.random() * 900000)}`;
  const method = body.method === "GoPay" || body.method === "Stripe" ? body.method : "QRIS";

  const receipt = createReceipt({
    id: `tx_${crypto.randomUUID().slice(0, 8)}`,
    circleId,
    circleTitle: sanitizeText(String(body.circleTitle ?? "Circle Patungan"), 80),
    userId,
    amountIdr,
    method,
    status: "PAID",
    referenceCode: ref,
    createdAt: Date.now()
  });

  appendMessage({
    id: `pay_${Date.now()}`,
    circleId,
    senderId: userId,
    senderName: sanitizeText(String(body.userName ?? "Fellow"), 40),
    senderEmoji: sanitizeText(String(body.userEmoji ?? "🦦"), 4) || "🦦",
    senderVerified: Boolean(body.isVerified),
    content: `💸 Paid Rp ${amountIdr.toLocaleString("id-ID")} patungan via ${method} (${ref}) ✅`,
    type: "PATUNGAN",
    reactions: {},
    createdAt: Date.now()
  });

  return NextResponse.json({ receipt, checkoutUrl: null });
}
