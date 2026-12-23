import { getTranslations } from "next-intl/server";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { MaterialForm } from "@/components/admin/materials/MaterialForm";
import { academicYear } from "@/components/material/academicYear";

async function Content() {
  const t = await getTranslations("admin.materials");

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("add")} backHref="/admin/materials" backLabel={t("title")} />
      <MaterialForm defaultYear={academicYear(new Date())} />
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
