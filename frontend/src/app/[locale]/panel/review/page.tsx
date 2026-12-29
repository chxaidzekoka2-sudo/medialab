import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { getReviews } from "@/api/review/list";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { ReviewTable } from "@/components/review/ReviewTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const [me, firstPage] = await Promise.all([getMe().catch(() => null), getReviews().catch(() => null)]);
  const back = me?.role === "ADMIN" ? { href: "/admin", label: t("admin.title") } : { href: "/panel", label: t("panel.title") };

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("review.title")} backHref={back.href} backLabel={back.label} />
      {firstPage ? <ReviewTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function ReviewListPage() {
  return (
    <RoleGuard roles={["EDITOR", "ADMIN"]}>
      <Content />
    </RoleGuard>
  );
}
