import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { getMyMaterials } from "@/api/materials/my-list";
import { getSummary } from "@/api/notifications/summary";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { SummaryCount } from "@/components/notifications/SummaryCount";
import { MyMaterialsTable } from "@/components/panel/MyMaterialsTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

async function Content() {
  const t = await getTranslations();
  const [me, summary, firstPage] = await Promise.all([
    getMe().catch(() => null),
    getSummary().catch(() => null),
    getMyMaterials().catch(() => null),
  ]);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("panel.title")} backHref="/account" backLabel={t("auth.accountTitle")} />
      <div className="flex flex-wrap gap-6">
        <Link href="/panel/new" className="text-body font-bold text-navy underline">
          {t("admin.materials.add")}
        </Link>
        {me && me.role !== "UPLOADER" && (
          <Link href="/panel/review" className="text-body font-bold text-navy underline">
            {t("review.title")}
            {summary && <SummaryCount of="reviews" initial={summary} />}
          </Link>
        )}
        {me && (
          <Link href={`/u/${me.profileCode}`} className="text-body font-bold text-navy underline">
            {t("profile.mine")}
          </Link>
        )}
        <Link href="/panel/notifications" className="text-body font-bold text-navy underline">
          {t("notifications.title")}
          {summary && <SummaryCount of="unread" initial={summary} />}
        </Link>
        <Link href="/panel/guide" className="text-body font-bold text-navy underline">
          {t("guide.title")}
        </Link>
      </div>
      {firstPage ? <MyMaterialsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function PanelPage() {
  return (
    <RoleGuard>
      <Content />
    </RoleGuard>
  );
}
