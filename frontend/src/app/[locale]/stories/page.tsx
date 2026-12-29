import type { Metadata } from "next";
import { SectionPage } from "@/components/section/SectionPage";

export const metadata: Metadata = { title: "SEU Stories" };

export default function StoriesPage({ searchParams }: PageProps<"/[locale]/stories">) {
  return <SectionPage code="STORIES" brand="SEU Stories" searchParams={searchParams} />;
}
