"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useRoleRequests } from "@/api/role-requests/list";
import type { RoleRequest, RoleRequestPage } from "@/api/role-requests/types";
import { Button } from "@/components/ui/Button";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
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

  const role = (request: RoleRequest) => t(`auth.roles.${request.role}`);
  const actions = (request: RoleRequest) => <RequestActions request={request} />;

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(request) => String(request.id)}
        columns={[
          {
            key: "name",
            header: t("admin.requests.user"),
            cell: (request) => (
              <>
                <p className="font-bold">
                  {request.firstName} {request.lastName}
                </p>
                <p className="text-meta break-all text-muted">{request.email}</p>
                {/* ტელეფონზე როლი და ღილაკები სახელის ქვეშაა. */}
                <div className="mt-2 flex flex-col items-start gap-2 sm:hidden">
                  <p className="text-meta text-muted">{role(request)}</p>
                  {actions(request)}
                </div>
              </>
            ),
          },
          { key: "role", header: t("admin.requests.role"), wideOnly: true, cell: role },
          { key: "actions", header: "", wideOnly: true, cell: actions },
        ]}
      />
      {data.totalPages > 1 && (
        <div className="flex items-center justify-center gap-4">
          <Button onClick={() => setPage(page - 1)} disabled={page === 0}>
            {t("admin.actions.previous")}
          </Button>
          <p className="text-meta text-muted">
            {page + 1} / {data.totalPages}
          </p>
          <Button onClick={() => setPage(page + 1)} disabled={page + 1 >= data.totalPages}>
            {t("admin.actions.next")}
          </Button>
        </div>
      )}
    </>
  );
}
