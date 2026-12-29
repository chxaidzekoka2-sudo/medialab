import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { getSummary } from "@/api/notifications/summary";
import type { Summary } from "@/api/notifications/types";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { LogoutButton } from "@/components/auth/LogoutButton";
import { SummaryCount } from "@/components/notifications/SummaryCount";
import { Link } from "@/i18n/navigation";

type Section = { href: string; label: string; count?: keyof Summary };

async function Home() {
  const t = await getTranslations("admin");
  const nav = await getTranslations("nav");
  const review = await getTranslations("review");
  const guide = await getTranslations("guide");
  const notifications = await getTranslations("notifications");
  const [me, summary] = await Promise.all([getMe(), getSummary().catch(() => null)]);

  const sections: Section[] = [
    { href: "/panel/notifications", label: notifications("title"), count: "unread" },
    { href: "/panel/review", label: review("title"), count: "reviews" },
    { href: "/admin/requests", label: t("requests.title"), count: "roleRequests" },
    { href: "/admin/users", label: t("users.title") },
    { href: "/admin/analytics", label: t("analytics.title") },
    { href: "/admin/history", label: t("history.title") },
    { href: "/admin/materials", label: t("materials.title") },
    { href: "/admin/news", label: t("news.title") },
    { href: "/admin/sections", label: t("sections.title") },
    { href: "/admin/documents", label: t("documents.title") },
    { href: "/admin/pages/about", label: nav("about") },
    { href: "/admin/pages/contact", label: nav("contact") },
    { href: "/panel/guide", label: guide("title") },
  ];

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="font-heading text-section text-navy">{t("title")}</h1>
          <p className="text-lead text-muted">{t("signedInAs", { name: me ? `${me.firstName} ${me.lastName}` : "" })}</p>
        </div>
        <LogoutButton />
      </div>
      {summary && summary.failedEmails > 0 && (
        <p role="alert" className="text-body font-bold text-ink">
          {notifications("failedEmails", { count: summary.failedEmails })}
        </p>
      )}
      <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {sections.map((section) => (
          <li key={section.href}>
            <Link href={section.href} className="block rounded-base bg-surface px-6 py-8 font-heading text-card text-navy hover:underline">
              {section.label}
              {summary && section.count && <SummaryCount of={section.count} initial={summary} />}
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
