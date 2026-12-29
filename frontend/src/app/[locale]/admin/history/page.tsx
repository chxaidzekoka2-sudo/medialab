import { getTranslations } from "next-intl/server";
import { getAudit } from "@/api/audit/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { HistoryTable } from "@/components/admin/history/HistoryTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations("admin");
  const firstPage = await getAudit().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("history.title")} backHref="/admin" backLabel={t("title")} />
      {firstPage ? <HistoryTable firstPage={firstPage} /> : <StateMessage state="error" text={t("history.error")} />}
    </div>
  );
}

export default function AdminHistoryPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
