import { getTranslations } from "next-intl/server";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { AdminMaterialForm } from "@/components/admin/materials/AdminMaterialForm";
import { academicYear } from "@/components/material/academicYear";

async function Content() {
  const t = await getTranslations("admin.materials");

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("add")} backHref="/admin/materials" backLabel={t("title")} />
      <AdminMaterialForm defaultYear={academicYear(new Date())} />
    </div>
  );
}

export default function NewMaterialPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
