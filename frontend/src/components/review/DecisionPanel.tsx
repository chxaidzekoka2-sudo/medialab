"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useApproveMaterial } from "@/api/review/approve";
import { useRejectMaterial } from "@/api/review/reject";
import { useReturnMaterial } from "@/api/review/return";
import type { ReviewKind } from "@/api/review/types";
import { FormAlert } from "@/components/auth/FormAlert";
import { Button } from "@/components/ui/Button";
import { useRouter } from "@/i18n/navigation";
import { apiErrors } from "@/lib/api-client";
import { DeleteModal } from "./DeleteModal";
import { RefusalModal } from "./RefusalModal";

export function DecisionPanel({ publicId, kind, title }: { publicId: string; kind: ReviewKind; title: string }) {
  const t = useTranslations();
  const router = useRouter();
  const [refusing, setRefusing] = useState<"return" | "reject" | null>(null);
  const [deleting, setDeleting] = useState(false);
  const approve = useApproveMaterial();
  const refusals = { return: useReturnMaterial(), reject: useRejectMaterial() };
  const busy = approve.isPending || refusals.return.isPending || refusals.reject.isPending;
  const error = approve.error ?? refusals.return.error ?? refusals.reject.error;

  function errorText() {
    if (!error) return null;
    if (error.message === apiErrors.conflict) return t("review.decided");
    return t(error.message === apiErrors.incomplete ? "admin.actions.incomplete" : "admin.failed");
  }

  // refresh: საჯარო გვერდები ძველ მონაცემს აღარ აჩვენებს.
  function done() {
    router.push("/panel/review");
    router.refresh();
  }

  const sendApproval = () =>
    approve.mutate({ publicId, kind }, { onSuccess: done, onSettled: () => setDeleting(false) });

  return (
    <div className="flex flex-col items-start gap-2">
      <div className="flex flex-wrap gap-2">
        <Button onClick={() => (kind === "DELETE" ? setDeleting(true) : sendApproval())} disabled={busy}>
          {t("review.approve")}
        </Button>
        <Button onClick={() => setRefusing("return")} disabled={busy}>
          {t("review.return")}
        </Button>
        {(kind === "MATERIAL" || kind === "EDIT") && (
          <Button onClick={() => setRefusing("reject")} disabled={busy}>
            {t("review.reject")}
          </Button>
        )}
      </div>
      <FormAlert message={errorText()} />
      {deleting && (
        <DeleteModal text={t("review.deleteConfirm", { title })} busy={busy} onClose={() => setDeleting(false)} onConfirm={sendApproval} />
      )}
      {refusing && (
        <RefusalModal
          decision={refusing}
          kind={kind}
          busy={busy}
          onClose={() => setRefusing(null)}
          onConfirm={(comment) =>
            refusals[refusing].mutate({ publicId, kind, comment }, { onSuccess: done, onSettled: () => setRefusing(null) })
          }
        />
      )}
    </div>
  );
}
