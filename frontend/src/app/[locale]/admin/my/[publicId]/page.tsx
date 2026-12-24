import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getPanelMaterial } from "@/api/materials/panel-detail";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { MaterialForm } from "@/components/admin/materials/MaterialForm";
import { MyMaterialActions } from "@/components/admin/my/MyMaterialActions";
import { StatusNote } from "@/components/admin/my/StatusNote";
import { MaterialPreview } from "@/components/admin/review/MaterialPreview";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

type Props = PageProps<"/[locale]/admin/my/[publicId]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations();
  const item = await getPanelMaterial(publicId).catch(() => "error" as const);

  if (item === "error") return <StateMessage state="error" text={t("states.error")} />;
  if (!item || !item.mine) notFound();

  // ცვლილება შეიძლება მონახაზში, დაბრუნებულში და გამოქვეყნებულში (შესწორების მოთხოვნით).
  const editable =
    item.status === "DRAFT" ||
    item.status === "RETURNED" ||
    (item.status === "PUBLISHED" && (!item.requestKind || item.requestKind === "EDIT"));

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={item.title || t("admin.my.edit")} backHref="/admin/my" backLabel={t("admin.my.title")} />
      <StatusNote item={item} />
      <MyMaterialActions item={item} />
      {item.status === "PUBLISHED" && (
        <Link href={`/m/${item.publicId}`} className="self-start text-body text-navy underline">
          {t("admin.my.view")}
        </Link>
      )}
      {editable ? <MaterialForm key={`${item.publicId}:${item.status}:${item.requestKind}`} mode="panel" item={item} defaultYear={item.academicYear} /> : <MaterialPreview item={item} />}
    </div>
  );
}

export default function MyMaterialPage({ params }: Props) {
  return (
    <AdminGuard allow="panel">
      <Content params={params} />
    </AdminGuard>
  );
}
