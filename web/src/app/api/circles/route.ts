import { NextRequest, NextResponse } from "next/server";
import { addCircle, checkRateLimit, listCircles, sanitizeText } from "@/lib/serverStore";
import { FEATURED_CITIES, GLOBAL_CITIES_195 } from "@/lib/directory195";

export async function GET(req: NextRequest) {
  const { searchParams } = new URL(req.url);
  const city = searchParams.get("city") ?? undefined;
  const category = searchParams.get("category") ?? undefined;
  return NextResponse.json({ circles: listCircles(city, category) });
}

export async function POST(req: NextRequest) {
  const ip = req.headers.get("x-forwarded-for") ?? "anon";
  if (!checkRateLimit(`create:${ip}`, 5, 30_000)) {
    return NextResponse.json({ error: "Rate limit exceeded" }, { status: 429 });
  }

  const body = await req.json();
  const title = sanitizeText(String(body.title ?? ""), 80);
  const microLocation = sanitizeText(String(body.microLocation ?? ""), 80);
  if (!title || !microLocation) {
    return NextResponse.json({ error: "Title and location are required" }, { status: 400 });
  }

  const cityEntry =
    GLOBAL_CITIES_195.find((c) => c.city.toLowerCase() === String(body.cityName ?? "").toLowerCase()) ??
    FEATURED_CITIES[0];

  const maxSpots = Math.min(Math.max(Number(body.maxSpots ?? 6), 4), 12);
  const patungan = Math.max(Number(body.patunganPerPersonIdr ?? 0), 0);

  const created = addCircle({
    id: `circle_${crypto.randomUUID().slice(0, 8)}`,
    emoji: sanitizeText(String(body.emoji ?? "☕"), 4) || "☕",
    title,
    description: sanitizeText(String(body.description ?? ""), 200) || `Friendly meetup in ${cityEntry.city}.`,
    cityName: cityEntry.city,
    countryName: cityEntry.country,
    countryFlag: cityEntry.flag,
    microLocation,
    latitude: cityEntry.lat,
    longitude: cityEntry.lon,
    startTimeMs: Date.now() + Number(body.startsInMinutes ?? 60) * 60_000,
    timeLabel: sanitizeText(String(body.timeLabel ?? "Today"), 40),
    categoryId: sanitizeText(String(body.categoryId ?? "COFFEE"), 20),
    hostId: sanitizeText(String(body.hostId ?? "guest"), 40),
    hostName: sanitizeText(String(body.hostName ?? "Guest Fellow"), 40),
    hostEmoji: sanitizeText(String(body.hostEmoji ?? "🦦"), 4) || "🦦",
    hostVerified: Boolean(body.hostVerified),
    hostTrustScore: Number(body.hostTrustScore ?? 94),
    maxSpots,
    patunganPerPersonIdr: patungan,
    patunganLabel: sanitizeText(String(body.patunganLabel ?? ""), 60),
    archiveAfterHours: 24,
    members: [
      {
        userId: sanitizeText(String(body.hostId ?? "guest"), 40),
        displayName: sanitizeText(String(body.hostName ?? "Guest Fellow"), 40),
        avatarEmoji: sanitizeText(String(body.hostEmoji ?? "🦦"), 4) || "🦦",
        isVerified: Boolean(body.hostVerified),
        trustScore: Number(body.hostTrustScore ?? 94),
        isCheckedIn: false,
        patunganStatus: patungan > 0 ? "PAID" : "NONE",
        joinedAt: Date.now()
      }
    ]
  });

  return NextResponse.json({ circle: created }, { status: 201 });
}
