import { getTranslations } from "next-intl/server";
import { getNotifications } from "@/api/notifications/list";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { NotificationTable } from "@/components/notifications/NotificationTable";
import { PanelHeading } from "@/components/panel/PanelHeading";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getNotifications().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <PanelHeading title={t("notifications.title")} />
      {firstPage ? <NotificationTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function NotificationsPage() {
  return (
    <RoleGuard>
      <Content />
    </RoleGuard>
  );
}
