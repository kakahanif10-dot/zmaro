import { NextRequest, NextResponse } from "next/server";
import { joinCircleAtomic, sanitizeText } from "@/lib/serverStore";

export async function POST(req: NextRequest) {
  const body = await req.json();
  const circleId = sanitizeText(String(body.circleId ?? ""), 64);
  const userId = sanitizeText(String(body.userId ?? ""), 64);

  if (!circleId || !userId) {
    return NextResponse.json({ error: "circleId and userId required" }, { status: 400 });
  }

  const result = joinCircleAtomic(circleId, {
    userId,
    displayName: sanitizeText(String(body.displayName ?? "Guest Fellow"), 40),
    avatarEmoji: sanitizeText(String(body.avatarEmoji ?? "🦦"), 4) || "🦦",
    isVerified: Boolean(body.isVerified),
    trustScore: Number(body.trustScore ?? 94)
  });

  if (result.status === "CIRCLE_FULL") {
    return NextResponse.json(result, { status: 409 });
  }
  if (result.status === "NOT_FOUND") {
    return NextResponse.json(result, { status: 404 });
  }
  return NextResponse.json(result);
}
