"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useDeactivateNews } from "@/api/news/deactivate";
import { usePublishNews } from "@/api/news/publish";
import type { NewsStatus } from "@/api/news/types";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";

type Props = { publicId: string; title: string; status: NewsStatus };

export function NewsActions({ publicId, title, status }: Props) {
  const t = useTranslations("admin.news");
  const [confirming, setConfirming] = useState(false);
  const publish = usePublishNews();
  const deactivate = useDeactivateNews(() => setConfirming(false));

  return (
    <div className="flex flex-col items-start gap-1 sm:items-end">
      {status === "PUBLISHED" ? (
        <Button onClick={() => setConfirming(true)}>{t("deactivate")}</Button>
      ) : (
        <Button onClick={() => publish.mutate(publicId)} disabled={publish.isPending}>
          {t("publish")}
        </Button>
      )}
      {(publish.isError || deactivate.isError) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t("actionFailed")}
        </p>
      )}
      <Modal open={confirming} title={t("deactivate")} closeLabel={t("cancel")} onClose={() => setConfirming(false)}>
        <p className="mb-4 text-body">{t("confirmDeactivate", { title })}</p>
        <div className="flex justify-end">
          <Button onClick={() => deactivate.mutate(publicId)} disabled={deactivate.isPending}>
            {t("deactivate")}
          </Button>
        </div>
      </Modal>
    </div>
  );
}
