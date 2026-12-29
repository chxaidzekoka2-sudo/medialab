import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getAdminMaterial } from "@/api/materials/admin-detail";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { AdminMaterialForm } from "@/components/admin/materials/AdminMaterialForm";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

type Props = PageProps<"/[locale]/admin/materials/[publicId]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations();
  const item = await getAdminMaterial(publicId).catch(() => "error" as const);

  if (item === "error") return <StateMessage state="error" text={t("states.error")} />;
  if (!item) notFound();

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.materials.edit")} backHref="/admin/materials" backLabel={t("admin.materials.title")} />
      {item.status !== "DRAFT" && (
        <Link href={`/admin/materials/${item.publicId}/versions`} className="self-start text-body font-bold text-navy underline">
          {t("admin.versions.title")}
        </Link>
      )}
      <AdminMaterialForm key={item.publicId} item={item} defaultYear={item.academicYear} />
    </div>
  );
}

export default function EditMaterialPage({ params }: Props) {
  return (
    <AdminGuard>
      <Content params={params} />
    </AdminGuard>
  );
}
