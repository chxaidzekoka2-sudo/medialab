"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useUsers } from "@/api/users/list";
import type { UserPage } from "@/api/users/types";
import { PeopleTable } from "@/components/admin/PeopleTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { UserActions } from "./UserActions";

export function UserTable({ firstPage }: { firstPage: UserPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useUsers(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("admin.users.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.users.empty")} />;

  return (
    <PeopleTable
      rows={data.items}
      details={[
        { key: "role", header: t("auth.role"), text: (row) => t(`auth.roles.${row.role}`) },
        { key: "state", header: t("admin.actions.status"), text: (row) => t(`admin.users.states.${row.state}`) },
      ]}
      actions={(row) => <UserActions user={row} />}
      page={page}
      totalPages={data.totalPages}
      onPage={setPage}
    />
  );
}
