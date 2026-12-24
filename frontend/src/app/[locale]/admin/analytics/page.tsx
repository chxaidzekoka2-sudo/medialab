import { getTranslations } from "next-intl/server";
import { getAnalytics } from "@/api/analytics/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { AnalyticsTable } from "@/components/admin/analytics/AnalyticsTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getAnalytics().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.analytics.title")} backHref="/admin" backLabel={t("admin.title")} />
      <p className="max-w-180 text-body text-ink">{t("admin.analytics.note")}</p>
      {firstPage ? <AnalyticsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function AnalyticsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
