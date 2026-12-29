import { getTranslations } from "next-intl/server";
import { getReviews } from "@/api/review/list";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { PanelHeading } from "@/components/panel/PanelHeading";
import { ReviewTable } from "@/components/review/ReviewTable";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getReviews().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <PanelHeading title={t("review.title")} />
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
