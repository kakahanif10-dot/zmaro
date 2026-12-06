import type { Metadata } from "next";
import { ZmaroApp } from "@/components/ZmaroApp";
import { listCircles } from "@/lib/serverStore";

type Params = Promise<{ city: string; vibe: string }>;

function capitalize(str: string): string {
  return str.charAt(0).toUpperCase() + str.slice(1).toLowerCase();
}

export async function generateMetadata({ params }: { params: Params }): Promise<Metadata> {
  const { city, vibe } = await params;
  const cityTitle = capitalize(decodeURIComponent(city));
  const vibeTitle = capitalize(decodeURIComponent(vibe));

  return {
    title: `${vibeTitle} Meetups in ${cityTitle} | zmaro Verified Fellows`,
    description: `Join small 4–8 person ${vibeTitle} micro-circles in ${cityTitle}. Real People. Real Places.`,
    openGraph: {
      title: `${vibeTitle} in ${cityTitle} — zmaro`,
      description: `Instant join hyper-local ${vibeTitle} meetups in ${cityTitle}.`
    }
  };
}

export default async function CityVibeSeoPage({ params }: { params: Params }) {
  const { city, vibe } = await params;
  const cityName = capitalize(decodeURIComponent(city));
  const vibeId = decodeURIComponent(vibe).toUpperCase();
  const initialCircles = listCircles();

  const matching = initialCircles.filter(
    (c) => c.cityName.toLowerCase() === cityName.toLowerCase()
  );

  const jsonLd = {
    "@context": "https://schema.org",
    "@type": "ItemList",
    itemListElement: matching.map((c, idx) => ({
      "@type": "Event",
      position: idx + 1,
      name: c.title,
      startDate: new Date(c.startTimeMs).toISOString(),
      location: {
        "@type": "Place",
        name: c.microLocation,
        address: {
          "@type": "PostalAddress",
          addressLocality: c.cityName,
          addressCountry: c.countryName
        }
      }
    }))
  };

  return (
    <>
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{ __html: JSON.stringify(jsonLd) }}
      />
      <ZmaroApp initialCircles={initialCircles} initialCity={cityName} initialVibe={vibeId} />
    </>
  );
}
