import { sectionMetadata } from "@/components/section/sectionMetadata";
import { SectionPage } from "@/components/section/SectionPage";

export const generateMetadata = () => sectionMetadata("TV");

export default function TvPage({ searchParams }: PageProps<"/[locale]/tv">) {
  return <SectionPage code="TV" searchParams={searchParams} />;
}
