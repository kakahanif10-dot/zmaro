import { NextRequest, NextResponse } from "next/server";
import { hideMessage, sanitizeText } from "@/lib/serverStore";

export async function POST(req: NextRequest) {
  const body = await req.json();
  const circleId = sanitizeText(String(body.circleId ?? ""), 64);
  const messageId = sanitizeText(String(body.messageId ?? ""), 64);
  if (!circleId || !messageId) {
    return NextResponse.json({ error: "circleId and messageId required" }, { status: 400 });
  }
  hideMessage(circleId, messageId);
  return NextResponse.json({ reported: true, hidden: true });
}
