"use client";

import { useTranslations } from "next-intl";
import { useEffect, useState } from "react";
import type { MaterialStatus } from "@/api/materials/types";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";
import { useRouter } from "@/i18n/navigation";
import { apiErrors } from "@/lib/api-client";

type Mutation = {
  mutate: (publicId: string, options: { onSuccess: () => void }) => void;
  isPending: boolean;
  error: Error | null;
  reset: () => void;
};

type Props = { publicId: string; title: string; status: MaterialStatus; publish: Mutation; deactivate: Mutation };

// გამოქვეყნება და გამორთვა: სიახლესა და მასალას საერთო აქვთ.
export function StatusActions({ publicId, title, status, publish, deactivate }: Props) {
  const t = useTranslations("admin");
  const router = useRouter();
  const [confirming, setConfirming] = useState(false);
  const error = publish.error ?? deactivate.error;
  const { reset: resetPublish } = publish;
  const { reset: resetDeactivate } = deactivate;

  // გვერდის დატოვებისას ძველი შეცდომა იშლება: Next გვერდის მდგომარეობას ინახავს.
  useEffect(
    () => () => {
      resetPublish();
      resetDeactivate();
    },
    [resetPublish, resetDeactivate],
  );

  // refresh: საჯარო გვერდები ძველ მონაცემს აღარ აჩვენებს.
  const done = () => {
    setConfirming(false);
    router.refresh();
  };

  return (
    <div className="flex flex-col items-start gap-1 sm:items-end">
      {status === "PUBLISHED" ? (
        <Button onClick={() => setConfirming(true)}>{t("actions.deactivate")}</Button>
      ) : (
        <Button onClick={() => publish.mutate(publicId, { onSuccess: done })} disabled={publish.isPending}>
          {t("actions.publish")}
        </Button>
      )}
      {error && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t(error.message === apiErrors.incomplete ? "actions.incomplete" : "failed")}
        </p>
      )}
      <Modal open={confirming} title={t("actions.deactivate")} closeLabel={t("actions.cancel")} onClose={() => setConfirming(false)}>
        <p className="mb-4 text-body">{t("actions.confirmDeactivate", { title })}</p>
        <div className="flex justify-end">
          <Button onClick={() => deactivate.mutate(publicId, { onSuccess: done })} disabled={deactivate.isPending}>
            {t("actions.deactivate")}
          </Button>
        </div>
      </Modal>
    </div>
  );
}
