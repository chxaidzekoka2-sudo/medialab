"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useRoleRequests } from "@/api/role-requests/list";
import type { RoleRequestPage } from "@/api/role-requests/types";
import { PeopleTable } from "@/components/admin/PeopleTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { RequestActions } from "./RequestActions";

export function RequestTable({ firstPage }: { firstPage: RoleRequestPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useRoleRequests(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("admin.requests.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  // ბოლო გვერდი დაცარიელდა: წინაზე ვბრუნდებით.
  if (data.items.length === 0 && page > 0) setPage(page - 1);
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.requests.empty")} />;

  return (
    <PeopleTable
      rows={data.items}
      details={[{ key: "role", header: t("admin.requests.role"), text: (row) => t(`auth.roles.${row.role}`) }]}
      actions={(row) => <RequestActions request={row} />}
      page={page}
      totalPages={data.totalPages}
      onPage={setPage}
    />
  );
}
