import { getTranslations } from "next-intl/server";
import { getAdminNews } from "@/api/news/admin-list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/news/AdminHeading";
import { NewsTable } from "@/components/admin/news/NewsTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getAdminNews().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.news.title")} backHref="/admin" backLabel={t("admin.title")} />
      <Link href="/admin/news/new" className="self-start text-body font-bold text-navy underline">
        {t("admin.news.add")}
      </Link>
      {firstPage ? <NewsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("news.error")} />}
    </div>
  );
}

export default function AdminNewsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
