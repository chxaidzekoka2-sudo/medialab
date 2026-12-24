import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getPanelMaterial } from "@/api/materials/panel-detail";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { MaterialPreview } from "@/components/admin/review/MaterialPreview";
import { ReviewActions } from "@/components/admin/review/ReviewActions";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/admin/review/[publicId]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations();
  const item = await getPanelMaterial(publicId).catch(() => "error" as const);

  if (item === "error") return <StateMessage state="error" text={t("states.error")} />;
  if (!item) notFound();
  const queued = item.status === "PENDING" || item.requestKind === "EDIT";

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t(`admin.review.kind.${item.requestKind === "EDIT" ? "EDIT" : "PUBLISH"}`)} backHref="/admin/review" backLabel={t("admin.review.title")} />
      <div className="flex flex-col gap-2 rounded-base bg-surface p-6">
        <p className="text-body">
          {t("admin.review.owner")}: <span className="font-bold">{item.ownerName ?? "—"}</span>
        </p>
        {item.requestKind === "EDIT" && <p className="text-body">{t("admin.review.edit")}</p>}
        {!queued && <p className="text-body">{t(`admin.status.${item.status}`)}</p>}
      </div>
      {queued && (item.mine ? <p className="text-body text-muted">{t("admin.review.ownWork")}</p> : <ReviewActions publicId={item.publicId} />)}
      <MaterialPreview item={item} />
    </div>
  );
}

export default function ReviewMaterialPage({ params }: Props) {
  return (
    <AdminGuard allow="reviewer">
      <Content params={params} />
    </AdminGuard>
  );
}
