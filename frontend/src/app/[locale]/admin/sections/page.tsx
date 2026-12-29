import { getTranslations } from "next-intl/server";
import { getSections } from "@/api/sections/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { SectionsForm } from "@/components/admin/sections/SectionsForm";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations("admin");
  const sections = await getSections().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("sections.title")} backHref="/admin" backLabel={t("title")} />
      <p className="max-w-3xl text-body text-muted">{t("sections.hint")}</p>
      {sections ? <SectionsForm initial={sections} /> : <StateMessage state="error" text={t("sections.error")} />}
    </div>
  );
}

export default function AdminSectionsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
