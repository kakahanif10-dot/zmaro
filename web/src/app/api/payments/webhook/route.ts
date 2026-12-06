import crypto from "node:crypto";
import { NextRequest, NextResponse } from "next/server";
import { createReceipt, sanitizeText } from "@/lib/serverStore";

export async function POST(req: NextRequest) {
  const rawBody = await req.text();
  const secret = process.env.PAYMENT_WEBHOOK_SECRET;

  if (secret) {
    const signature = req.headers.get("x-zmaro-signature") ?? "";
    const expected = crypto.createHmac("sha256", secret).update(rawBody).digest("hex");
    if (!signature || !crypto.timingSafeEqual(Buffer.from(signature), Buffer.from(expected))) {
      return NextResponse.json({ error: "Invalid webhook signature" }, { status: 401 });
    }
  }

  const payload = JSON.parse(rawBody || "{}");
  if (payload.status === "PAID" && payload.circleId && payload.userId) {
    createReceipt({
      id: `wh_${Date.now()}`,
      circleId: sanitizeText(String(payload.circleId), 64),
      circleTitle: sanitizeText(String(payload.circleTitle ?? "Circle"), 80),
      userId: sanitizeText(String(payload.userId), 64),
      amountIdr: Number(payload.amountIdr ?? 25000),
      method: "QRIS",
      status: "PAID",
      referenceCode: sanitizeText(String(payload.referenceCode ?? `WH-${Date.now()}`), 32),
      createdAt: Date.now()
    });
  }

  return NextResponse.json({ received: true });
}
