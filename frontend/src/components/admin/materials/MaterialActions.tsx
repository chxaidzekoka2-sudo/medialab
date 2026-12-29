"use client";

import { useTranslations } from "next-intl";
import { useDeactivateMaterial } from "@/api/materials/deactivate";
import { useDeleteMaterial } from "@/api/materials/delete";
import { usePublishMaterial } from "@/api/materials/publish";
import type { MaterialStatus } from "@/api/materials/types";
import { DeleteAction } from "@/components/admin/DeleteAction";
import { StatusActions } from "@/components/admin/StatusActions";

type Props = { publicId: string; title: string; status: MaterialStatus };

export function MaterialActions(props: Props) {
  const t = useTranslations("review");
  const publish = usePublishMaterial();
  const deactivate = useDeactivateMaterial();
  const remove = useDeleteMaterial();

  return (
    <div className="flex flex-col gap-2">
      {/* უარყოფილი საბოლოოა: ვეღარ გამოქვეყნდება. */}
      {props.status !== "REJECTED" && <StatusActions {...props} publish={publish} deactivate={deactivate} />}
      <DeleteAction
        publicId={props.publicId}
        confirmText={t("deleteConfirm", { title: props.title })}
        remove={remove}
      />
    </div>
  );
}
