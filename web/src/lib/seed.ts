import { CircleItem, CircleMessage } from "./types";

const now = Date.now();
const min = 60_000;
const hr = 60 * min;

export const SEED_CIRCLES: CircleItem[] = [
  {
    id: "circle_batu_badminton",
    emoji: "🏸",
    title: "Main Badminton Santai Sore Ini",
    description:
      "Friendly doubles rotation for all levels! Shuttlecocks & court 2 already booked, just bring your racket.",
    cityName: "Batu",
    countryName: "Indonesia",
    countryFlag: "🇮🇩",
    microLocation: "GOR Ganesha, Batu",
    latitude: -7.8712,
    longitude: 112.5267,
    startTimeMs: now + 22 * min,
    timeLabel: "Today, 16:30 WIB",
    categoryId: "BADMINTON",
    hostId: "host_raka",
    hostName: "Raka Pratama",
    hostEmoji: "🦊",
    hostVerified: true,
    hostTrustScore: 98,
    maxSpots: 6,
    patunganPerPersonIdr: 25000,
    patunganLabel: "Court 2 rental + Yonex shuttles",
    archiveAfterHours: 24,
    members: [
      { userId: "host_raka", displayName: "Raka Pratama", avatarEmoji: "🦊", isVerified: true, trustScore: 98, isCheckedIn: true, patunganStatus: "PAID", joinedAt: now - 4 * hr },
      { userId: "guest_dina", displayName: "Dina A.", avatarEmoji: "🐨", isVerified: true, trustScore: 95, isCheckedIn: false, patunganStatus: "PAID", joinedAt: now - 3 * hr },
      { userId: "guest_bima", displayName: "Bima S.", avatarEmoji: "🐸", isVerified: false, trustScore: 89, isCheckedIn: false, patunganStatus: "PENDING", joinedAt: now - 2 * hr },
      { userId: "guest_tara", displayName: "Tara W.", avatarEmoji: "🐣", isVerified: true, trustScore: 97, isCheckedIn: false, patunganStatus: "PAID", joinedAt: now - 1 * hr }
    ]
  },
  {
    id: "circle_batu_coffee",
    emoji: "☕",
    title: "Sunset Kopi & Real Stories",
    description:
      "No laptops, no small talk—just 5 curious locals sharing creative projects and life stories over manual brew.",
    cityName: "Batu",
    countryName: "Indonesia",
    countryFlag: "🇮🇩",
    microLocation: "De Klein Coffee, Batu",
    latitude: -7.8645,
    longitude: 112.5191,
    startTimeMs: now + 2 * hr,
    timeLabel: "Today, 18:15 WIB",
    categoryId: "COFFEE",
    hostId: "host_nadia",
    hostName: "Nadia Kusuma",
    hostEmoji: "🐼",
    hostVerified: true,
    hostTrustScore: 96,
    maxSpots: 5,
    patunganPerPersonIdr: 0,
    patunganLabel: "",
    archiveAfterHours: 24,
    members: [
      { userId: "host_nadia", displayName: "Nadia Kusuma", avatarEmoji: "🐼", isVerified: true, trustScore: 96, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 3 * hr },
      { userId: "guest_eko", displayName: "Eko R.", avatarEmoji: "🐢", isVerified: false, trustScore: 91, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 2 * hr },
      { userId: "guest_lia", displayName: "Lia M.", avatarEmoji: "🐰", isVerified: true, trustScore: 98, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 1 * hr }
    ]
  },
  {
    id: "circle_malang_tech",
    emoji: "☕",
    title: "Indie Makers & Espresso Jam",
    description: "Show what you are building or sketching this month. Friendly critique, zero ego.",
    cityName: "Malang",
    countryName: "Indonesia",
    countryFlag: "🇮🇩",
    microLocation: "Nakoa Cafe Dinoyo, Malang",
    latitude: -7.9432,
    longitude: 112.6152,
    startTimeMs: now + 90 * min,
    timeLabel: "Today, 17:30 WIB",
    categoryId: "TECH",
    hostId: "host_nadia",
    hostName: "Nadia Kusuma",
    hostEmoji: "🐼",
    hostVerified: true,
    hostTrustScore: 96,
    maxSpots: 6,
    patunganPerPersonIdr: 0,
    patunganLabel: "",
    archiveAfterHours: 24,
    members: [
      { userId: "host_nadia", displayName: "Nadia Kusuma", avatarEmoji: "🐼", isVerified: true, trustScore: 96, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 3 * hr },
      { userId: "guest_adi", displayName: "Adi Tech", avatarEmoji: "🐙", isVerified: true, trustScore: 94, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 2 * hr }
    ]
  },
  {
    id: "circle_jakarta_tech",
    emoji: "💻",
    title: "AI Builders & Product Demo Table",
    description: "Small table of 6 founders, engineers, and designers demoing real prototypes—no pitch decks allowed.",
    cityName: "Jakarta",
    countryName: "Indonesia",
    countryFlag: "🇮🇩",
    microLocation: "Kopi Kalyan Senopati, Jakarta",
    latitude: -6.2356,
    longitude: 106.8095,
    startTimeMs: now + 25 * min,
    timeLabel: "Today, 16:45 WIB",
    categoryId: "TECH",
    hostId: "host_kenji",
    hostName: "Kenji Tanaka",
    hostEmoji: "🦉",
    hostVerified: true,
    hostTrustScore: 99,
    maxSpots: 6,
    patunganPerPersonIdr: 35000,
    patunganLabel: "Reserved long table + fries",
    archiveAfterHours: 24,
    members: [
      { userId: "host_kenji", displayName: "Kenji Tanaka", avatarEmoji: "🦉", isVerified: true, trustScore: 99, isCheckedIn: true, patunganStatus: "PAID", joinedAt: now - 4 * hr },
      { userId: "guest_rei", displayName: "Rei K.", avatarEmoji: "🦁", isVerified: true, trustScore: 97, isCheckedIn: false, patunganStatus: "PAID", joinedAt: now - 3 * hr },
      { userId: "guest_budi", displayName: "Budi Dev", avatarEmoji: "🐸", isVerified: false, trustScore: 92, isCheckedIn: false, patunganStatus: "PENDING", joinedAt: now - 2 * hr },
      { userId: "guest_clara", displayName: "Clara PM", avatarEmoji: "🐝", isVerified: true, trustScore: 96, isCheckedIn: false, patunganStatus: "PAID", joinedAt: now - 1 * hr }
    ]
  },
  {
    id: "circle_bandung_games",
    emoji: "🎲",
    title: "Catan, Splendor & Cold Brew",
    description: "Beginners welcome—we teach rules in 5 minutes! Table reserved at the garden patio.",
    cityName: "Bandung",
    countryName: "Indonesia",
    countryFlag: "🇮🇩",
    microLocation: "Two Hands Full Dago, Bandung",
    latitude: -6.8851,
    longitude: 107.6134,
    startTimeMs: now + 2 * hr,
    timeLabel: "Today, 18:30 WIB",
    categoryId: "GAMES",
    hostId: "host_sara",
    hostName: "Sara Putri",
    hostEmoji: "🦋",
    hostVerified: true,
    hostTrustScore: 95,
    maxSpots: 5,
    patunganPerPersonIdr: 30000,
    patunganLabel: "Board game table deposit",
    archiveAfterHours: 24,
    members: [
      { userId: "host_sara", displayName: "Sara Putri", avatarEmoji: "🦋", isVerified: true, trustScore: 95, isCheckedIn: false, patunganStatus: "PAID", joinedAt: now - 3 * hr },
      { userId: "guest_rezky", displayName: "Rezky", avatarEmoji: "🐼", isVerified: true, trustScore: 94, isCheckedIn: false, patunganStatus: "PAID", joinedAt: now - 2 * hr }
    ]
  },
  {
    id: "circle_bali_plants",
    emoji: "🪴",
    title: "Monstera Cuttings & Morning Brew",
    description: "Bring a healthy plant cutting or spare terracotta pot to swap with fellow Canggu plant nerds.",
    cityName: "Bali",
    countryName: "Indonesia",
    countryFlag: "🇮🇩",
    microLocation: "Crate Cafe Canggu, Bali",
    latitude: -8.6478,
    longitude: 115.1385,
    startTimeMs: now + 15 * hr,
    timeLabel: "Tomorrow, 08:30 WITA",
    categoryId: "PLANTS",
    hostId: "host_arief",
    hostName: "Arief Wijaya",
    hostEmoji: "🦁",
    hostVerified: true,
    hostTrustScore: 94,
    maxSpots: 6,
    patunganPerPersonIdr: 0,
    patunganLabel: "",
    archiveAfterHours: 24,
    members: [
      { userId: "host_arief", displayName: "Arief Wijaya", avatarEmoji: "🦁", isVerified: true, trustScore: 94, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 3 * hr },
      { userId: "guest_mila", displayName: "Mila", avatarEmoji: "🌿", isVerified: true, trustScore: 97, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 1 * hr }
    ]
  },
  {
    id: "circle_singapore_run",
    emoji: "🏃",
    title: "Marina Bay Sunset 6K Crew",
    description: "Scenic waterfront pace 6:00/km starting outside ArtScience Museum.",
    cityName: "Singapore",
    countryName: "Singapore",
    countryFlag: "🇸🇬",
    microLocation: "ArtScience Museum Plaza",
    latitude: 1.2863,
    longitude: 103.8593,
    startTimeMs: now + hr,
    timeLabel: "Today, 18:00 SGT",
    categoryId: "RUN",
    hostId: "host_maya",
    hostName: "Maya Lin",
    hostEmoji: "🐝",
    hostVerified: true,
    hostTrustScore: 99,
    maxSpots: 8,
    patunganPerPersonIdr: 0,
    patunganLabel: "",
    archiveAfterHours: 24,
    members: [
      { userId: "host_maya", displayName: "Maya Lin", avatarEmoji: "🐝", isVerified: true, trustScore: 99, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - 2 * hr },
      { userId: "guest_wei", displayName: "Wei Jie", avatarEmoji: "🦊", isVerified: true, trustScore: 96, isCheckedIn: false, patunganStatus: "NONE", joinedAt: now - hr }
    ]
  }
];

export const SEED_MESSAGES: Record<string, CircleMessage[]> = {
  circle_batu_badminton: [
    {
      id: "msg_bb_1",
      circleId: "circle_batu_badminton",
      senderId: "system",
      senderName: "zmaro",
      senderEmoji: "✨",
      senderVerified: true,
      content: "Welcome to 🏸 Main Badminton Santai Sore Ini! Capped at 6 fellows. Circle auto-archives 24h after meetup.",
      type: "ICEBREAKER",
      reactions: { "🔥": 3, "🙌": 2 },
      createdAt: now - 90 * min
    },
    {
      id: "msg_bb_2",
      circleId: "circle_batu_badminton",
      senderId: "host_raka",
      senderName: "Raka Pratama",
      senderEmoji: "🦊",
      senderVerified: true,
      content: "Halo semuanya! Court 2 udah di-book ya, yang belum punya raket bilang aja aku bawa cadangan 2 kok 🙌",
      type: "TEXT",
      reactions: { "❤️": 4, "🏸": 2 },
      createdAt: now - 35 * min
    },
    {
      id: "msg_bb_3",
      circleId: "circle_batu_badminton",
      senderId: "guest_dina",
      senderName: "Dina A.",
      senderEmoji: "🐨",
      senderVerified: true,
      content: "Aku udah patungan QRIS barusan ya! Sampai ketemu di GOR Ganesha 15 menit lagi.",
      type: "TEXT",
      reactions: { "✅": 3 },
      createdAt: now - 18 * min
    }
  ]
};
