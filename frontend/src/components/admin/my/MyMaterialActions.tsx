"use client";

import { useTranslations } from "next-intl";
import { useRequestDeactivation } from "@/api/materials/request-deactivation";
import { useRequestDeletion } from "@/api/materials/request-deletion";
import { useSubmitMaterial } from "@/api/materials/submit";
import type { AdminMaterial } from "@/api/materials/types";
import { ActionError } from "@/components/admin/ActionError";
import { ConfirmAction } from "@/components/admin/ConfirmAction";
import { Button } from "@/components/ui/Button";
import { useRouter } from "@/i18n/navigation";

// ამტვირთველი თავად ვერ აქვეყნებს, ვერ ადეაქტივირებს და ვერ შლის: მხოლოდ ითხოვს (BRD 4).
export function MyMaterialActions({ item }: { item: AdminMaterial }) {
  const t = useTranslations("admin.my");
  const router = useRouter();
  const submit = useSubmitMaterial();
  const deactivation = useRequestDeactivation();
  const deletion = useRequestDeletion();
  const busy = submit.isPending || deactivation.isPending || deletion.isPending;
  const done = () => router.refresh();

  const canSubmit = item.status === "DRAFT" || item.status === "RETURNED";
  // გამოქვეყნებულ მასალაზე ერთდროულად ერთი მოთხოვნაა.
  const canDeactivate = item.status === "PUBLISHED" && !item.requestKind;
  const canDelete = (item.status === "PUBLISHED" || item.status === "DEACTIVATED") && !item.requestKind;
  if (!canSubmit && !canDeactivate && !canDelete) return null;

  return (
    <div className="flex flex-col items-start gap-2">
      <div className="flex flex-wrap gap-2">
        {canSubmit && (
          <Button onClick={() => submit.mutate(item.publicId, { onSuccess: done })} disabled={busy}>
            {t("submit")}
          </Button>
        )}
        {canDeactivate && (
          <ConfirmAction
            label={t("requestDeactivation")}
            text={t("confirmDeactivation", { title: item.title })}
            busy={busy}
            onConfirm={(close) => deactivation.mutate(item.publicId, { onSuccess: done, onSettled: close })}
          />
        )}
        {canDelete && (
          <ConfirmAction
            label={t("requestDeletion")}
            text={t("confirmDeletion", { title: item.title })}
            busy={busy}
            onConfirm={(close) => deletion.mutate(item.publicId, { onSuccess: done, onSettled: close })}
          />
        )}
      </div>
      <ActionError error={submit.error ?? deactivation.error ?? deletion.error} />
    </div>
  );
}
