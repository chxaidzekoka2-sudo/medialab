import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { getAdminInfoPage } from "@/api/pages/admin-detail";
import { infoPageCodes } from "@/api/pages/types";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { InfoPageForm } from "@/components/admin/pages/InfoPageForm";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/admin/pages/[code]">;

async function Content({ params }: { params: Props["params"] }) {
  const { code } = await params;
  const match = infoPageCodes.find((known) => known === code);
  if (!match) notFound();

  const t = await getTranslations();
  const page = await getAdminInfoPage(match).catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t(`nav.${match}`)} backHref="/admin" backLabel={t("admin.title")} />
      {page ? <InfoPageForm key={match} code={match} page={page} /> : <StateMessage state="error" text={t("info.error")} />}
    </div>
  );
}

export default function EditInfoPage({ params }: Props) {
  return (
    <AdminGuard>
      <Content params={params} />
    </AdminGuard>
  );
}
