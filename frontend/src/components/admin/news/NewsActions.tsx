"use client";

import { useTranslations } from "next-intl";
import { useDeactivateNews } from "@/api/news/deactivate";
import { useDeleteNews } from "@/api/news/delete";
import { usePublishNews } from "@/api/news/publish";
import type { NewsStatus } from "@/api/news/types";
import { DeleteAction } from "@/components/admin/DeleteAction";
import { StatusActions } from "@/components/admin/StatusActions";

type Props = { publicId: string; title: string; status: NewsStatus };

export function NewsActions(props: Props) {
  const t = useTranslations("admin.news");
  const publish = usePublishNews();
  const deactivate = useDeactivateNews();
  const remove = useDeleteNews();

  return (
    <div className="flex flex-col gap-2">
      <StatusActions {...props} publish={publish} deactivate={deactivate} />
      <DeleteAction
        publicId={props.publicId}
        confirmText={t("deleteConfirm", { title: props.title })}
        remove={remove}
      />
    </div>
  );
}
