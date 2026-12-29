import { getTranslations } from "next-intl/server";
import { getReview } from "@/api/review/detail";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { MaterialView } from "@/components/detail/MaterialView";
import { formatDateTime } from "@/components/material/format";
import { DecisionPanel } from "@/components/review/DecisionPanel";
import { Cover } from "@/components/ui/Cover";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/panel/review/[publicId]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations();
  const review = await getReview(publicId).catch(() => "error" as const);

  if (review === "error") return <StateMessage state="error" text={t("states.error")} />;

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("review.one")} backHref="/panel/review" backLabel={t("review.title")} />
      {review ? (
        <>
          <p className="text-body text-muted">
            {[review.creatorName, formatDateTime(review.submittedAt)].filter(Boolean).join(" · ")}
          </p>
          <DecisionPanel key={publicId} publicId={publicId} />
          <div className="border-t border-line pt-8">
            <MaterialView detail={review.detail} />
          </div>
          {/* ყდა მასალის გვერდზე ყველა განყოფილებას არ უჩანს, რედაქტორმა კი უნდა ნახოს. */}
          <section className="max-w-md">
            <h2 className="mb-3 font-heading text-card text-navy">{t("review.cover")}</h2>
            <Cover image={review.detail.material.coverUrl} sizes="448px" unpublished />
          </section>
        </>
      ) : (
        <StateMessage state="empty" text={t("review.decided")} />
      )}
    </div>
  );
}

export default function ReviewPage({ params }: Props) {
  return (
    <RoleGuard roles={["EDITOR", "ADMIN"]}>
      <Content params={params} />
    </RoleGuard>
  );
}
