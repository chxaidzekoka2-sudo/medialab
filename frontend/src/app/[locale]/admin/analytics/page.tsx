import { getTranslations } from "next-intl/server";
import { getAnalytics } from "@/api/analytics/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { AnalyticsTable } from "@/components/admin/analytics/AnalyticsTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations("admin");
  const firstPage = await getAnalytics().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("analytics.title")} backHref="/admin" backLabel={t("title")} />
      <p className="text-body text-muted">{t("analytics.note")}</p>
      {firstPage ? <AnalyticsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("analytics.error")} />}
    </div>
  );
}

export default function AdminAnalyticsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
