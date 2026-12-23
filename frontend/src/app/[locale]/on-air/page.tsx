import type { Metadata } from "next";
import { SectionPage } from "@/components/section/SectionPage";

export const metadata: Metadata = { title: "SEU On Air" };

export default function OnAirPage({ searchParams }: PageProps<"/[locale]/on-air">) {
  return <SectionPage code="ON_AIR" brand="SEU On Air" searchParams={searchParams} />;
}
