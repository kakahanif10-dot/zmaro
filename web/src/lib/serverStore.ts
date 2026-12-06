import { SEED_CIRCLES, SEED_MESSAGES } from "./seed";
import { CircleItem, CircleMessage, PatunganReceipt } from "./types";

// Server-side in-memory store + rate limiter (plugs into Supabase/Redis via env vars)
const globalForStore = globalThis as unknown as {
  __zmaroCircles?: CircleItem[];
  __zmaroMessages?: Record<string, CircleMessage[]>;
  __zmaroReceipts?: PatunganReceipt[];
  __zmaroRateLimit?: Map<string, number[]>;
};

const circlesStore: CircleItem[] =
  globalForStore.__zmaroCircles ??
  structuredClone(SEED_CIRCLES);
globalForStore.__zmaroCircles = circlesStore;

const messagesStore: Record<string, CircleMessage[]> =
  globalForStore.__zmaroMessages ??
  structuredClone(SEED_MESSAGES);
globalForStore.__zmaroMessages = messagesStore;

const receiptsStore: PatunganReceipt[] =
  globalForStore.__zmaroReceipts ?? [];
globalForStore.__zmaroReceipts = receiptsStore;

const rateLimitMap: Map<string, number[]> =
  globalForStore.__zmaroRateLimit ?? new Map();
globalForStore.__zmaroRateLimit = rateLimitMap;

export function sanitizeText(input: string, maxLen = 400): string {
  return input
    .replace(/<[^>]*>/g, "")
    .replace(/[\u0000-\u001F]/g, " ")
    .trim()
    .slice(0, maxLen);
}

export function checkRateLimit(key: string, maxRequests = 8, windowMs = 10_000): boolean {
  const now = Date.now();
  const timestamps = (rateLimitMap.get(key) ?? []).filter((t) => now - t < windowMs);
  if (timestamps.length >= maxRequests) {
    rateLimitMap.set(key, timestamps);
    return false;
  }
  timestamps.push(now);
  rateLimitMap.set(key, timestamps);
  return true;
}

export function listCircles(city?: string, category?: string): CircleItem[] {
  return circlesStore.filter((c) => {
    const cityMatch = !city || city === "All Cities" || c.cityName.toLowerCase() === city.toLowerCase();
    const catMatch = !category || category === "ALL" || c.categoryId.toUpperCase() === category.toUpperCase();
    return cityMatch && catMatch;
  });
}

export function addCircle(circle: CircleItem): CircleItem {
  circlesStore.unshift(circle);
  messagesStore[circle.id] = [
    {
      id: `sys_${Date.now()}`,
      circleId: circle.id,
      senderId: "system",
      senderName: "zmaro",
      senderEmoji: "🎉",
      senderVerified: true,
      content: `Welcome to ${circle.emoji} ${circle.title}! Capped at ${circle.maxSpots} fellows and archives 24h after meetup.`,
      type: "ICEBREAKER",
      reactions: {},
      createdAt: Date.now()
    }
  ];
  return circle;
}

export function joinCircleAtomic(
  circleId: string,
  user: { userId: string; displayName: string; avatarEmoji: string; isVerified: boolean; trustScore: number }
): { status: "JOINED" | "ALREADY_MEMBER" | "CIRCLE_FULL" | "NOT_FOUND"; circle?: CircleItem } {
  const circle = circlesStore.find((c) => c.id === circleId);
  if (!circle) return { status: "NOT_FOUND" };

  if (circle.members.some((m) => m.userId === user.userId)) {
    return { status: "ALREADY_MEMBER", circle };
  }
  if (circle.members.length >= circle.maxSpots) {
    return { status: "CIRCLE_FULL", circle };
  }

  circle.members.push({
    userId: user.userId,
    displayName: user.displayName,
    avatarEmoji: user.avatarEmoji,
    isVerified: user.isVerified,
    trustScore: user.trustScore,
    isCheckedIn: false,
    patunganStatus: circle.patunganPerPersonIdr > 0 ? "PENDING" : "NONE",
    joinedAt: Date.now()
  });

  const list = messagesStore[circleId] ?? [];
  list.push({
    id: `join_${Date.now()}`,
    circleId,
    senderId: "system",
    senderName: "zmaro",
    senderEmoji: "✨",
    senderVerified: true,
    content: `${user.avatarEmoji} ${user.displayName} just grabbed a spot! Say hi with an icebreaker below.`,
    type: "SYSTEM",
    reactions: {},
    createdAt: Date.now()
  });
  messagesStore[circleId] = list;

  return { status: "JOINED", circle };
}

export function getMessages(circleId: string): CircleMessage[] {
  return (messagesStore[circleId] ?? []).filter((m) => !m.isHidden);
}

export function appendMessage(msg: CircleMessage): CircleMessage {
  const list = messagesStore[msg.circleId] ?? [];
  list.push(msg);
  messagesStore[msg.circleId] = list;
  return msg;
}

export function hideMessage(circleId: string, messageId: string): void {
  const list = messagesStore[circleId];
  if (!list) return;
  const target = list.find((m) => m.id === messageId);
  if (target) target.isHidden = true;
}

export function createReceipt(receipt: PatunganReceipt): PatunganReceipt {
  receiptsStore.unshift(receipt);
  const circle = circlesStore.find((c) => c.id === receipt.circleId);
  if (circle && receipt.status === "PAID") {
    const m = circle.members.find((x) => x.userId === receipt.userId);
    if (m) m.patunganStatus = "PAID";
  }
  return receipt;
}
