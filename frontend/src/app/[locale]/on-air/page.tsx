import { sectionMetadata } from "@/components/section/sectionMetadata";
import { SectionPage } from "@/components/section/SectionPage";

export const generateMetadata = () => sectionMetadata("ON_AIR");

export default function OnAirPage({ searchParams }: PageProps<"/[locale]/on-air">) {
  return <SectionPage code="ON_AIR" searchParams={searchParams} />;
}
