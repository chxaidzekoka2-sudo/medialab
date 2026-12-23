import type { Metadata } from "next";
import { SectionPage } from "@/components/section/SectionPage";

export const metadata: Metadata = { title: "SEU Print Media" };

export default function PrintMediaPage({ searchParams }: PageProps<"/[locale]/print-media">) {
  return <SectionPage code="PRINT_MEDIA" brand="SEU Print Media" searchParams={searchParams} />;
}
