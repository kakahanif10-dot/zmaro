export type VerificationTier = "GUEST" | "PHONE_VERIFIED" | "FELLOW_GOLD";
export type PatunganStatus = "NONE" | "PENDING" | "PAID";
export type MessageType = "TEXT" | "SYSTEM" | "ICEBREAKER" | "CHECKIN" | "PATUNGAN";

export interface GuestUser {
  id: string;
  nickname: string;
  avatarEmoji: string;
  isGuest: boolean;
  verificationTier: VerificationTier;
  trustScore: number;
  attendedCount: number;
  hostedCount: number;
  homeCity: string;
  bio: string;
}

export interface CircleMember {
  userId: string;
  displayName: string;
  avatarEmoji: string;
  isVerified: boolean;
  trustScore: number;
  isCheckedIn: boolean;
  patunganStatus: PatunganStatus;
  joinedAt: number;
}

export interface CircleMessage {
  id: string;
  circleId: string;
  senderId: string;
  senderName: string;
  senderEmoji: string;
  senderVerified: boolean;
  content: string;
  type: MessageType;
  reactions: Record<string, number>;
  isHidden?: boolean;
  createdAt: number;
}

export interface CircleItem {
  id: string;
  emoji: string;
  title: string;
  description: string;
  cityName: string;
  countryName: string;
  countryFlag: string;
  microLocation: string;
  latitude: number;
  longitude: number;
  startTimeMs: number;
  timeLabel: string;
  categoryId: string;
  hostId: string;
  hostName: string;
  hostEmoji: string;
  hostVerified: boolean;
  hostTrustScore: number;
  maxSpots: number;
  patunganPerPersonIdr: number;
  patunganLabel: string;
  archiveAfterHours: number;
  members: CircleMember[];
}

export interface PatunganReceipt {
  id: string;
  circleId: string;
  circleTitle: string;
  userId: string;
  amountIdr: number;
  method: "QRIS" | "GoPay" | "Stripe";
  status: "PAID" | "PENDING";
  referenceCode: string;
  createdAt: number;
}

export const VIBE_CATEGORIES = [
  { id: "ALL", emoji: "🔥", label: "All Vibes" },
  { id: "RUN", emoji: "🏃", label: "Morning Run" },
  { id: "COFFEE", emoji: "☕", label: "Coffee & Talk" },
  { id: "BADMINTON", emoji: "🏸", label: "Badminton" },
  { id: "TECH", emoji: "💻", label: "Tech & AI" },
  { id: "BOOKS", emoji: "📚", label: "Book Swap" },
  { id: "PLANTS", emoji: "🪴", label: "Plant Lovers" },
  { id: "GAMES", emoji: "🎲", label: "Board Games" }
] as const;

export function formatIdr(amount: number): string {
  return amount.toLocaleString("id-ID");
}
