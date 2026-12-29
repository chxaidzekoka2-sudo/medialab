import { getTranslations } from "next-intl/server";
import { getDocuments } from "@/api/documents/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { DocumentList } from "@/components/admin/documents/DocumentList";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content() {
  const t = await getTranslations("admin");
  const documents = await getDocuments().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("documents.title")} backHref="/admin" backLabel={t("title")} />
      <p className="text-body text-muted">{t("documents.hint")}</p>
      {documents ? <DocumentList initial={documents} /> : <StateMessage state="error" text={t("documents.error")} />}
    </div>
  );
}

export default function AdminDocumentsPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
