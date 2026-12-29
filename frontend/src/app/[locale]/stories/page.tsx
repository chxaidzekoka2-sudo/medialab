import { sectionMetadata } from "@/components/section/sectionMetadata";
import { SectionPage } from "@/components/section/SectionPage";

export const generateMetadata = () => sectionMetadata("STORIES");

export default function StoriesPage({ searchParams }: PageProps<"/[locale]/stories">) {
  return <SectionPage code="STORIES" searchParams={searchParams} />;
}
