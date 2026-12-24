import { getTranslations } from "next-intl/server";
import { getReviewQueue } from "@/api/review/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { ReviewQueue } from "@/components/admin/review/ReviewQueue";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getReviewQueue().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.review.title")} backHref="/admin" backLabel={t("admin.title")} />
      {firstPage ? <ReviewQueue firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function ReviewPage() {
  return (
    <AdminGuard allow="reviewer">
      <Content />
    </AdminGuard>
  );
}
