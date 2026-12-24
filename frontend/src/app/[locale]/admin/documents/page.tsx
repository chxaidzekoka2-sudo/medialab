import { getTranslations } from "next-intl/server";
import { getDocuments } from "@/api/documents/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { DocumentsManager } from "@/components/admin/documents/DocumentsManager";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations();
  const documents = await getDocuments().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("admin.documents.title")} backHref="/admin" backLabel={t("admin.title")} />
      <p className="max-w-180 text-body text-ink">{t("admin.documents.note")}</p>
      {documents ? <DocumentsManager initial={documents} /> : <StateMessage state="error" text={t("states.error")} />}
    </div>
  );
}

export default function DocumentsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
