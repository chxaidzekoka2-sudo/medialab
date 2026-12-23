import { getTranslations } from "next-intl/server";
import { getMe } from "@/api/auth/me";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { LogoutButton } from "@/components/admin/LogoutButton";
import { Link } from "@/i18n/navigation";

async function Home() {
  const t = await getTranslations("admin");
  const me = await getMe();

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="font-heading text-section text-navy">{t("title")}</h1>
          <p className="text-lead text-muted">{t("signedInAs", { name: me?.username ?? "" })}</p>
        </div>
        <LogoutButton />
      </div>
      <Link href="/admin/news" className="rounded-base bg-surface px-6 py-8 font-heading text-card text-navy hover:underline">
        {t("news.title")}
      </Link>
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
