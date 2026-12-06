import type { Metadata, Viewport } from "next";
import { Outfit, Plus_Jakarta_Sans } from "next/font/google";
import "./globals.css";
import { SwRegister } from "@/components/SwRegister";

const outfit = Outfit({
  subsets: ["latin"],
  variable: "--font-outfit",
  weight: ["600", "700", "800"]
});

const jakarta = Plus_Jakarta_Sans({
  subsets: ["latin"],
  variable: "--font-jakarta",
  weight: ["400", "500", "600", "700"]
});

export const metadata: Metadata = {
  title: "zmaro — Verified Fellows | Real People. Real Places.",
  description:
    "Hyper-local 4–8 person micro-groups and real-world meetups across 195 countries. Instant join, zero login wall, transparent split-bills.",
  manifest: "/manifest.json",
  openGraph: {
    title: "zmaro — Verified Fellows",
    description: "Real People. Real Places. Join local micro-circles instantly.",
    type: "website"
  }
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  maximumScale: 1,
  userScalable: false,
  viewportFit: "cover",
  themeColor: "#FF5A5F"
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en" className={`${outfit.variable} ${jakarta.variable}`}>
      <body className="font-[family-name:var(--font-jakarta)] antialiased">
        <SwRegister />
        {children}
      </body>
    </html>
  );
}
