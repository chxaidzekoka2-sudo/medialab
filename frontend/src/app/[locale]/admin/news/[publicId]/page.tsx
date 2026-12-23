import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getAdminNewsItem } from "@/api/news/admin-detail";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/news/AdminHeading";
import { NewsForm } from "@/components/admin/news/NewsForm";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/admin/news/[publicId]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations();
  const item = await getAdminNewsItem(publicId).catch(() => "error" as const);

  if (item === "error") return <StateMessage state="error" text={t("news.error")} />;
  if (!item) notFound();

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.news.edit")} backHref="/admin/news" backLabel={t("admin.news.title")} />
      <NewsForm key={item.publicId} item={item} defaultYear={item.academicYear} />
    </div>
  );
}

export default function EditNewsPage({ params }: Props) {
  return (
    <AdminGuard>
      <Content params={params} />
    </AdminGuard>
  );
}
