import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getMyMaterial } from "@/api/materials/my-detail";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { DecisionNote } from "@/components/panel/DecisionNote";
import { MyMaterialForm } from "@/components/panel/MyMaterialForm";
import { RemovalActions } from "@/components/panel/RemovalActions";
import { canEdit } from "@/components/panel/canEdit";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/panel/[publicId]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations();
  const item = await getMyMaterial(publicId).catch(() => "error" as const);

  if (item === "error") return <StateMessage state="error" text={t("states.error")} />;
  if (!item) notFound();

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={item.title} backHref="/panel" backLabel={t("panel.title")} />
      <DecisionNote item={item} />
      {item.status === "PUBLISHED" && canEdit(item) && <p className="max-w-3xl text-body text-ink">{t("panel.editHint")}</p>}
      {/* გადაწყვეტილების შემდეგ ფორმა თავიდან ივსება. */}
      <MyMaterialForm key={`${item.publicId}-${item.change.editStatus}`} item={item} defaultYear={item.academicYear} />
      <RemovalActions item={item} />
    </div>
  );
}

export default function EditMyMaterialPage({ params }: Props) {
  return (
    <RoleGuard>
      <Content params={params} />
    </RoleGuard>
  );
}
