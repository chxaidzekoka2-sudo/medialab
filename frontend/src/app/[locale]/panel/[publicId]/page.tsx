import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getMyMaterial } from "@/api/materials/my-detail";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { DecisionNote } from "@/components/panel/DecisionNote";
import { MyMaterialForm } from "@/components/panel/MyMaterialForm";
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
      <MyMaterialForm key={item.publicId} item={item} defaultYear={item.academicYear} />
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
