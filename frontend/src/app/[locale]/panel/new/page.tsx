import { getTranslations } from "next-intl/server";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { MyMaterialForm } from "@/components/panel/MyMaterialForm";
import { academicYear } from "@/components/material/academicYear";

async function Content() {
  const t = await getTranslations();

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.materials.add")} backHref="/panel" backLabel={t("panel.title")} />
      <MyMaterialForm defaultYear={academicYear(new Date())} />
    </div>
  );
}

export default function NewMyMaterialPage() {
  return (
    <RoleGuard>
      <Content />
    </RoleGuard>
  );
}
