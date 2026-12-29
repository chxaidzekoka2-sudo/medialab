import { sectionMetadata } from "@/components/section/sectionMetadata";
import { SectionPage } from "@/components/section/SectionPage";

export const generateMetadata = () => sectionMetadata("FRAME");

export default function FramePage({ searchParams }: PageProps<"/[locale]/frame">) {
  return <SectionPage code="FRAME" searchParams={searchParams} />;
}
