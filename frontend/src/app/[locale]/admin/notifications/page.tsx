import { getTranslations } from "next-intl/server";
import { getNotifications } from "@/api/notifications/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { NotificationList } from "@/components/admin/notifications/NotificationList";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getNotifications().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.notifications.title")} backHref="/admin" backLabel={t("admin.title")} />
      {firstPage ? <NotificationList firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function NotificationsPage() {
  return (
    <AdminGuard allow="panel">
      <Content />
    </AdminGuard>
  );
}
