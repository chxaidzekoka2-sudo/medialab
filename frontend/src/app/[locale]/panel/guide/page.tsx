import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { RoleGuard } from "@/components/admin/RoleGuard";
import { GuideView } from "@/components/guide/GuideView";
import { PanelHeading } from "@/components/panel/PanelHeading";

async function Content() {
  const t = await getTranslations("guide");
  const me = await getMe();

  return (
    <div className="flex flex-col gap-8">
      <PanelHeading title={t("title")} />
      {me && <GuideView role={me.role} />}
    </div>
  );
}

export default function GuidePage() {
  return (
    <RoleGuard>
      <Content />
    </RoleGuard>
  );
}
