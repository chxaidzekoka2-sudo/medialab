import { getTranslations } from "next-intl/server";
import { getMyMaterials } from "@/api/materials/my-list";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { MyMaterialsTable } from "@/components/panel/MyMaterialsTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

async function Content() {
  const t = await getTranslations();
  const firstPage = await getMyMaterials().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("panel.title")} backHref="/account" backLabel={t("auth.accountTitle")} />
      <Link href="/panel/new" className="self-start text-body font-bold text-navy underline">
        {t("admin.materials.add")}
      </Link>
      {firstPage ? <MyMaterialsTable firstPage={firstPage} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function PanelPage() {
  return (
    <RoleGuard>
      <Content />
    </RoleGuard>
  );
}
