import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { AdminHeading } from "@/components/admin/AdminHeading";

// ადმინს უკან თავის პანელში აბრუნებს, დანარჩენებს „ჩემს მასალებში“.
export async function PanelHeading({ title }: { title: string }) {
  const t = await getTranslations();
  const me = await getMe().catch(() => null);
  const back = me?.role === "ADMIN" ? { href: "/admin", label: t("admin.title") } : { href: "/panel", label: t("panel.title") };

  return <AdminHeading title={title} backHref={back.href} backLabel={back.label} />;
}
