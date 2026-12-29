import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getVersions } from "@/api/materials/versions";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { VersionsTable } from "@/components/admin/materials/VersionsTable";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/admin/materials/[publicId]/versions">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId } = await params;
  const t = await getTranslations("admin.versions");
  const firstPage = await getVersions(publicId).catch(() => "error" as const);

  if (!firstPage) notFound();

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("title")} backHref={`/admin/materials/${publicId}`} backLabel={t("back")} />
      <p className="text-body text-muted">{t("hint")}</p>
      {firstPage === "error" ? (
        <StateMessage state="error" text={t("error")} />
      ) : (
        <VersionsTable key={publicId} publicId={publicId} firstPage={firstPage} />
      )}
    </div>
  );
}

export default function VersionsPage({ params }: Props) {
  return (
    <AdminGuard>
      <Content params={params} />
    </AdminGuard>
  );
}
