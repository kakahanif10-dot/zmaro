import { ZmaroApp } from "@/components/ZmaroApp";
import { listCircles } from "@/lib/serverStore";

export const dynamic = "force-dynamic";

export default function HomePage() {
  const initialCircles = listCircles();
  return <ZmaroApp initialCircles={initialCircles} initialCity="Batu" initialVibe="ALL" />;
}
