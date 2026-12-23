import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMaterial } from "@/api/materials/detail";
import { AudioDetail } from "@/components/detail/AudioDetail";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/m/[publicId]">;

// გაზიარებულ ბმულზე მასალის სათაური, აღწერა და ყდა ჩანს.
export async function generateMetadata({ params }: Props): Promise<Metadata> {
  await connection();
  const { publicId } = await params;
  const detail = await getMaterial(publicId).catch(() => null);
  if (!detail) return {};

  const { title, description, coverUrl } = detail.material;
  return {
    metadataBase: new URL(process.env.SITE_URL ?? "http://localhost:3000"),
    title,
    description,
    openGraph: { title, description, type: "article", images: coverUrl ? [coverUrl] : undefined },
  };
}

async function Content({ params }: { params: Props["params"] }) {
  await connection();
  const { publicId } = await params;
  const detail = await getMaterial(publicId).catch(() => "error" as const);

  if (detail === "error") {
    const t = await getTranslations("states");
    return <StateMessage state="error" text={t("error")} />;
  }
  // ჯერ მხოლოდ აუდიოს გვერდია აწყობილი.
  if (!detail || detail.material.section.code !== "ON_AIR") notFound();
  return <AudioDetail detail={detail} />;
}

export default function MaterialPage({ params }: Props) {
  const t = useTranslations("states");

  return (
    <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">
      <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
        <Content params={params} />
      </Suspense>
    </main>
  );
}
