import { getTranslations } from "next-intl/server";
import { getMyMaterials } from "@/api/materials/panel-list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { MyMaterialsTable } from "@/components/admin/my/MyMaterialsTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getMyMaterials().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.my.title")} backHref="/admin" backLabel={t("admin.title")} />
      <Link href="/admin/my/new" className="self-start text-body font-bold text-navy underline">
        {t("admin.my.add")}
      </Link>
      {firstPage ? <MyMaterialsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function MyMaterialsPage() {
  return (
    <AdminGuard allow="panel">
      <Content />
    </AdminGuard>
  );
}
