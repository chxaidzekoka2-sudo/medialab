"use client";

import { useTranslations } from "next-intl";
import { useDeactivateMaterial } from "@/api/materials/deactivate";
import { useDeleteMaterial } from "@/api/materials/delete";
import { usePublishMaterial } from "@/api/materials/publish";
import type { MaterialStatus } from "@/api/materials/types";
import { ActionError } from "@/components/admin/ActionError";
import { ConfirmAction } from "@/components/admin/ConfirmAction";
import { StatusActions } from "@/components/admin/StatusActions";
import { useRouter } from "@/i18n/navigation";

// ადმინი: გამოქვეყნება, დეაქტივაცია და წაშლა (წაშლამდე ეკითხება, BRD 8).
export function MaterialActions(props: { publicId: string; title: string; status: MaterialStatus }) {
  const t = useTranslations("admin.actions");
  const router = useRouter();
  const remove = useDeleteMaterial();
  const publish = usePublishMaterial();
  const deactivate = useDeactivateMaterial();

  return (
    <div className="flex flex-col items-start gap-2 sm:items-end">
      {props.status !== "REJECTED" && <StatusActions {...props} publish={publish} deactivate={deactivate} />}
      <ConfirmAction
        label={t("delete")}
        text={t("confirmDelete", { title: props.title })}
        busy={remove.isPending}
        onConfirm={(close) => remove.mutate(props.publicId, { onSuccess: () => router.refresh(), onSettled: close })}
      />
      <ActionError error={remove.error} />
    </div>
  );
}
