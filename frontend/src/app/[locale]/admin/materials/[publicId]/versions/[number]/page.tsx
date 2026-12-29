import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getVersion } from "@/api/materials/version-detail";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { AuthorDetailsList } from "@/components/admin/AuthorDetailsList";
import { asUnpublished } from "@/components/detail/asUnpublished";
import { MaterialView } from "@/components/detail/MaterialView";
import { formatDateTime } from "@/components/material/format";
import { Cover } from "@/components/ui/Cover";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/admin/materials/[publicId]/versions/[number]">;

async function Content({ params }: { params: Props["params"] }) {
  const { publicId, number } = await params;
  if (!/^\d{1,6}$/.test(number)) notFound();
  const t = await getTranslations();
  const item = await getVersion(publicId, Number(number)).catch(() => "error" as const);

  if (item === "error") return <StateMessage state="error" text={t("admin.versions.error")} />;
  if (!item) notFound();

  const { version, detail, changed, authors } = item;
  return (
    <div className="flex flex-col gap-8">
      <AdminHeading
        title={t("admin.versions.one", { number: version.number })}
        backHref={`/admin/materials/${publicId}/versions`}
        backLabel={t("admin.versions.title")}
      />
      <div className="max-w-3xl rounded-base bg-surface p-4 text-body text-ink">
        <p>{t("admin.versions.replaced", { date: formatDateTime(version.replacedAt), name: version.replacedByName })}</p>
        <p>
          {changed.length > 0
            ? t("admin.versions.changed", { fields: changed.map((field) => t(`admin.form.fields.${field}`)).join(", ") })
            : t("admin.versions.unchanged")}
        </p>
      </div>
      <AuthorDetailsList authors={authors} />
      <div className="border-t border-line pt-8">
        <MaterialView detail={asUnpublished(detail)} />
      </div>
      {/* ყდა მასალის გვერდზე ყველა განყოფილებას არ უჩანს. */}
      <section className="max-w-md">
        <h2 className="mb-3 font-heading text-card text-navy">{t("review.cover")}</h2>
        <Cover image={detail.material.coverUrl} sizes="448px" unpublished />
      </section>
    </div>
  );
}

export default function VersionPage({ params }: Props) {
  return (
    <AdminGuard>
      <Content params={params} />
    </AdminGuard>
  );
}
