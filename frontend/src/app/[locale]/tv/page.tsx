import type { Metadata } from "next";
import { SectionPage } from "@/components/section/SectionPage";

export const metadata: Metadata = { title: "SEU TV" };

export default function TvPage({ searchParams }: PageProps<"/[locale]/tv">) {
  return <SectionPage code="TV" brand="SEU TV" searchParams={searchParams} />;
}
