import { getTranslations } from "next-intl/server";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/news/AdminHeading";
import { NewsForm } from "@/components/admin/news/NewsForm";
import { academicYear } from "@/components/material/academicYear";

async function Content() {
  const t = await getTranslations("admin.news");

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("add")} backHref="/admin/news" backLabel={t("title")} />
      <NewsForm defaultYear={academicYear(new Date())} />
    </div>
  );
}

export default function NewNewsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
