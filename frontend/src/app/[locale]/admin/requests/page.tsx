import { getTranslations } from "next-intl/server";
import { getRoleRequests } from "@/api/role-requests/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { RequestTable } from "@/components/admin/requests/RequestTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations("admin");
  const firstPage = await getRoleRequests().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("requests.title")} backHref="/admin" backLabel={t("title")} />
      {firstPage ? <RequestTable firstPage={firstPage} /> : <StateMessage state="error" text={t("requests.error")} />}
    </div>
  );
}

export default function AdminRequestsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
