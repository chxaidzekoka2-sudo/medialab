import type { Metadata } from "next";
import { getTranslations } from "next-intl/server";
import { InfoPageView } from "@/components/info/InfoPageView";

export async function generateMetadata(): Promise<Metadata> {
  const t = await getTranslations("nav");
  return { title: t("contact") };
}

export default function ContactPage() {
  return <InfoPageView code="contact" />;
}
