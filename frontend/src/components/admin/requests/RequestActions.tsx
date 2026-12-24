"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useApproveRoleRequest } from "@/api/role-requests/approve";
import { useRejectRoleRequest } from "@/api/role-requests/reject";
import type { RoleRequest } from "@/api/role-requests/types";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";

export function RequestActions({ request }: { request: RoleRequest }) {
  const t = useTranslations("admin");
  const [confirming, setConfirming] = useState(false);
  const approve = useApproveRoleRequest();
  const reject = useRejectRoleRequest();
  const busy = approve.isPending || reject.isPending;
  const name = `${request.firstName} ${request.lastName}`;

  return (
    <div className="flex flex-col items-start gap-1 sm:items-end">
      <div className="flex flex-wrap gap-2">
        <Button onClick={() => approve.mutate(request.id)} disabled={busy}>
          {t("requests.approve")}
        </Button>
        <Button onClick={() => setConfirming(true)} disabled={busy}>
          {t("requests.reject")}
        </Button>
      </div>
      {(approve.isError || reject.isError) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t("failed")}
        </p>
      )}
      <Modal open={confirming} title={t("requests.reject")} closeLabel={t("actions.cancel")} onClose={() => setConfirming(false)}>
        <p className="mb-4 text-body">{t("requests.confirmReject", { name })}</p>
        <div className="flex justify-end">
          <Button onClick={() => reject.mutate(request.id, { onSettled: () => setConfirming(false) })} disabled={busy}>
            {t("requests.reject")}
          </Button>
        </div>
      </Modal>
    </div>
  );
}
