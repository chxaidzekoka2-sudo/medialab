import type { Metadata } from "next";
import { SectionPage } from "@/components/section/SectionPage";

export const metadata: Metadata = { title: "SEU Frame" };

export default function FramePage({ searchParams }: PageProps<"/[locale]/frame">) {
  return <SectionPage code="FRAME" brand="SEU Frame" searchParams={searchParams} />;
}
