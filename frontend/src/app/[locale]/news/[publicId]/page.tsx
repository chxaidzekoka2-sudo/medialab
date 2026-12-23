import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { connection } from "next/server";
import { Suspense } from "react";
import { getNewsItem } from "@/api/news/detail";
import { NewsDetailView } from "@/components/news/NewsDetailView";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/news/[publicId]">;

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  await connection();
  const { publicId } = await params;
  const detail = await getNewsItem(publicId).catch(() => null);
  if (!detail) return {};

  const { title, imageUrl } = detail.news;
  return {
    metadataBase: new URL(process.env.SITE_URL ?? "http://localhost:3000"),
    title,
    openGraph: { title, type: "article", images: imageUrl ? [imageUrl] : undefined },
  };
}

async function Content({ params }: { params: Props["params"] }) {
  await connection();
  const { publicId } = await params;
  const detail = await getNewsItem(publicId).catch(() => "error" as const);

  if (detail === "error") {
    const t = await getTranslations("news");
    return <StateMessage state="error" text={t("error")} />;
  }
  if (!detail) notFound();
  return <NewsDetailView detail={detail} />;
}

export default function NewsItemPage({ params }: Props) {
  const t = useTranslations("states");

  return (
    <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">
      <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
        <Content params={params} />
      </Suspense>
    </main>
  );
}
