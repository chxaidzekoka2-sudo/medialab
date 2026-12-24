import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { getInbox } from "@/api/notifications/inbox";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { LogoutButton } from "@/components/auth/LogoutButton";
import { Link } from "@/i18n/navigation";

type Tile = { href: string; label: string; note?: string; highlight?: boolean };

// პანელის მთავარი: ყველა როლი ხედავს საკუთარს, რედაქტორი – რიგს, ადმინი – ყველაფერს (BRD 7).
async function Home() {
  const t = await getTranslations("admin");
  const nav = await getTranslations("nav");
  const me = await getMe();
  const inbox = await getInbox().catch(() => null);
  const role = me?.role;

  const tiles: Tile[] = [
    { href: "/admin/my", label: t("panel.my") },
    ...(me ? [{ href: `/u/${me.profileCode}`, label: t("panel.myProfile"), note: t("panel.profileNote") }] : []),
    {
      href: "/admin/notifications",
      label: t("panel.notifications"),
      note: inbox ? t("panel.unread", { count: inbox.unread }) : undefined,
      highlight: Boolean(inbox?.unread),
    },
  ];
  if (role === "ADMIN" || role === "EDITOR") {
    tiles.push({
      href: "/admin/review",
      label: t("panel.review"),
      note: inbox ? t("panel.waiting", { count: inbox.review }) : undefined,
      highlight: Boolean(inbox?.review),
    });
  }
  if (role === "ADMIN") {
    tiles.push(
      {
        href: "/admin/requests",
        label: t("requests.title"),
        note: inbox ? t("panel.waiting", { count: inbox.roleRequests }) : undefined,
        highlight: Boolean(inbox?.roleRequests),
      },
      {
        href: "/admin/material-requests",
        label: t("panel.materialRequests"),
        note: inbox ? t("panel.waiting", { count: inbox.materialRequests }) : undefined,
        highlight: Boolean(inbox?.materialRequests),
      },
      { href: "/admin/materials", label: t("materials.title") },
      { href: "/admin/users", label: t("users.title") },
      { href: "/admin/news", label: t("news.title") },
      { href: "/admin/pages/about", label: nav("about") },
      { href: "/admin/pages/contact", label: nav("contact") },
      { href: "/admin/history", label: t("panel.history") },
      { href: "/admin/analytics", label: t("analytics.title") },
      { href: "/admin/documents", label: t("documents.title") },
      { href: "/admin/sections", label: t("sections.title") },
    );
  }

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
        {tiles.map((tile) => (
          <li key={tile.href}>
            <Link
              href={tile.href}
              className={`flex h-full flex-col gap-1 rounded-base border-l-4 bg-surface px-6 py-8 hover:underline ${
                tile.highlight ? "border-gold" : "border-transparent"
              }`}
            >
              <span className="font-heading text-card text-navy">{tile.label}</span>
              {tile.note && <span className="text-meta text-muted">{tile.note}</span>}
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default function AdminPage() {
  return (
    <AdminGuard allow="panel">
      <Home />
    </AdminGuard>
  );
}
