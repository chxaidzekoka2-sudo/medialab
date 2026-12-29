import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { LogoutButton } from "@/components/auth/LogoutButton";
import { Link } from "@/i18n/navigation";

async function Home() {
  const t = await getTranslations("admin");
  const nav = await getTranslations("nav");
  const review = await getTranslations("review");
  const me = await getMe();

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="font-heading text-section text-navy">{t("title")}</h1>
          <p className="text-lead text-muted">{t("signedInAs", { name: me ? `${me.firstName} ${me.lastName}` : "" })}</p>
        </div>
        <LogoutButton />
      </div>
      <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {[
          { href: "/panel/review", label: review("title") },
          { href: "/admin/requests", label: t("requests.title") },
          { href: "/admin/users", label: t("users.title") },
          { href: "/admin/history", label: t("history.title") },
          { href: "/admin/materials", label: t("materials.title") },
          { href: "/admin/news", label: t("news.title") },
          { href: "/admin/pages/about", label: nav("about") },
          { href: "/admin/pages/contact", label: nav("contact") },
        ].map((section) => (
          <li key={section.href}>
            <Link href={section.href} className="block rounded-base bg-surface px-6 py-8 font-heading text-card text-navy hover:underline">
              {section.label}
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default function AdminPage() {
  return (
    <AdminGuard>
      <Home />
    </AdminGuard>
  );
}
