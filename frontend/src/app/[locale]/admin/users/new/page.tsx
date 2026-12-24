import { getTranslations } from "next-intl/server";
import { AdminGuard } from "@/components/admin/AdminGuard";
import { AdminHeading } from "@/components/admin/AdminHeading";
import { AddUserForm } from "@/components/admin/users/AddUserForm";

async function Content() {
  const t = await getTranslations("admin.users");

  return (
    <div className="flex flex-col gap-8">
      <AdminHeading title={t("new")} backHref="/admin/users" backLabel={t("title")} />
      <AddUserForm />
    </div>
  );
}

export default function NewUserPage() {
  return (
    <AdminGuard>
      <Content />
    </AdminGuard>
  );
}
