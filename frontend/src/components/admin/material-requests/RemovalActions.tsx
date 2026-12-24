"use client";

import { useTranslations } from "next-intl";
import { useApproveMaterialRequest } from "@/api/material-requests/approve";
import { useDeclineMaterialRequest } from "@/api/material-requests/decline";
import type { QueueRow } from "@/api/materials/types";
import { ActionError } from "@/components/admin/ActionError";
import { CommentAction } from "@/components/admin/CommentAction";
import { ConfirmAction } from "@/components/admin/ConfirmAction";

// დეაქტივაციისა და წაშლის მოთხოვნებს მხოლოდ ადმინი წყვეტს (BRD 7).
export function RemovalActions({ row }: { row: QueueRow }) {
  const t = useTranslations("admin.materialRequests");
  const approve = useApproveMaterialRequest();
  const decline = useDeclineMaterialRequest();
  const busy = approve.isPending || decline.isPending;

  return (
    <div className="flex flex-col items-start gap-2 sm:items-end">
      <div className="flex flex-wrap gap-2">
        <ConfirmAction
          label={t("approve")}
          text={t(row.kind === "DELETE" ? "confirmDelete" : "confirmDeactivate", { title: row.title })}
          busy={busy}
          onConfirm={(close) => approve.mutate(row.publicId, { onSettled: close })}
        />
        <CommentAction
          label={t("decline")}
          fieldLabel={t("declineReason")}
          busy={busy}
          onSend={(comment, close) => decline.mutate({ publicId: row.publicId, comment }, { onSettled: close })}
        />
      </div>
      <ActionError error={approve.error ?? decline.error} />
    </div>
  );
}
