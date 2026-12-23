import { getTranslations } from "next-intl/server";
import { getAdminMaterials } from "@/api/materials/admin-list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { MaterialsTable } from "@/components/admin/materials/MaterialsTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getAdminMaterials().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.materials.title")} backHref="/admin" backLabel={t("admin.title")} />
      <Link href="/admin/materials/new" className="self-start text-body font-bold text-navy underline">
        {t("admin.materials.add")}
      </Link>
      {firstPage ? <MaterialsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function AdminMaterialsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
