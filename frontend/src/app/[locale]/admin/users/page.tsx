import { getTranslations } from "next-intl/server";
import { getUsers } from "@/api/users/list";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { UserTable } from "@/components/admin/users/UserTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

async function Content() {
  const t = await getTranslations("admin");
  const firstPage = await getUsers().catch(() => null);

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("users.title")} backHref="/admin" backLabel={t("title")} />
      <Link href="/admin/users/new" className="self-start text-body font-bold text-navy underline">
        {t("users.new")}
      </Link>
      {firstPage ? <UserTable firstPage={firstPage} /> : <StateMessage state="error" text={t("users.error")} />}
    </div>
  );
}

export default function AdminUsersPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
