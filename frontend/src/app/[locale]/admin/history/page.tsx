import { getTranslations } from "next-intl/server";
import { getHistory } from "@/api/history/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { HistoryTable } from "@/components/admin/history/HistoryTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getHistory().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.history.title")} backHref="/admin" backLabel={t("admin.title")} />
      {firstPage ? <HistoryTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function HistoryPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
