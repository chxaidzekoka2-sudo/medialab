import { getTranslations } from "next-intl/server";
import { getSections } from "@/api/sections/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { SectionForm } from "@/components/admin/sections/SectionForm";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const sections = await getSections().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.sections.title")} backHref="/admin" backLabel={t("admin.title")} />
      <p className="max-w-180 text-body text-ink">{t("admin.sections.note")}</p>
      {sections ? (
        <ul className="flex flex-col gap-4">
          {sections.map((section) => (
            <li key={section.code}>
              <SectionForm section={section} />
            </li>
          ))}
        </ul>
      ) : (
        <StateMessage state="error" text={t("states.error")} />
      )}
    </div>
  );
}

export default function SectionsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
