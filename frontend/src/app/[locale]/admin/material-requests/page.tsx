import { getTranslations } from "next-intl/server";
import { getMaterialRequests } from "@/api/material-requests/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { RemovalQueue } from "@/components/admin/material-requests/RemovalQueue";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getMaterialRequests().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.materialRequests.title")} backHref="/admin" backLabel={t("admin.title")} />
      {firstPage ? <RemovalQueue firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function MaterialRequestsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
