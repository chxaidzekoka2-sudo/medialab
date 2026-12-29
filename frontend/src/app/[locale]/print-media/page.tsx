import { sectionMetadata } from "@/components/section/sectionMetadata";
import { SectionPage } from "@/components/section/SectionPage";

export const generateMetadata = () => sectionMetadata("PRINT_MEDIA");

export default function PrintMediaPage({ searchParams }: PageProps<"/[locale]/print-media">) {
  return <SectionPage code="PRINT_MEDIA" searchParams={searchParams} />;
}
