import { NextRequest, NextResponse } from "next/server";
import { appendMessage, checkRateLimit, getMessages, sanitizeText } from "@/lib/serverStore";

export async function GET(req: NextRequest) {
  const { searchParams } = new URL(req.url);
  const circleId = searchParams.get("circleId") ?? "";
  return NextResponse.json({ messages: getMessages(circleId) });
}

export async function POST(req: NextRequest) {
  const body = await req.json();
  const userId = sanitizeText(String(body.senderId ?? "anon"), 64);

  if (!checkRateLimit(`msg:${userId}`, 6, 10_000)) {
    return NextResponse.json({ error: "Slow down — anti-spam protection active." }, { status: 429 });
  }

  const content = sanitizeText(String(body.content ?? ""), 500);
  const circleId = sanitizeText(String(body.circleId ?? ""), 64);
  if (!circleId || !content) {
    return NextResponse.json({ error: "circleId and content are required" }, { status: 400 });
  }

  const saved = appendMessage({
    id: `msg_${crypto.randomUUID().slice(0, 8)}`,
    circleId,
    senderId: userId,
    senderName: sanitizeText(String(body.senderName ?? "Fellow"), 40),
    senderEmoji: sanitizeText(String(body.senderEmoji ?? "🦦"), 4) || "🦦",
    senderVerified: Boolean(body.senderVerified),
    content,
    type: body.type ?? "TEXT",
    reactions: {},
    createdAt: Date.now()
  });

  return NextResponse.json({ message: saved }, { status: 201 });
}
