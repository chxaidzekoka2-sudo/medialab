"use client";

import { useTranslations } from "next-intl";
import { useEffect, useState } from "react";
import { useSubmitMaterial } from "@/api/materials/submit";
import { FormAlert } from "@/components/auth/FormAlert";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";
import { apiErrors } from "@/lib/api-client";

export function SubmitAction({ publicId, title }: { publicId: string; title: string }) {
  const t = useTranslations();
  const [confirming, setConfirming] = useState(false);
  const { mutate, isPending, error, reset } = useSubmitMaterial();

  // გვერდის დატოვებისას ძველი შეცდომა იშლება: Next გვერდის მდგომარეობას ინახავს.
  useEffect(() => reset, [reset]);

  return (
    <div className="flex flex-col items-start gap-1 sm:items-end">
      <Button onClick={() => setConfirming(true)} disabled={isPending}>
        {t("panel.submit")}
      </Button>
      <FormAlert message={error && t(error.message === apiErrors.incomplete ? "panel.incomplete" : "admin.failed")} />
      <Modal
        open={confirming}
        title={t("panel.submitTitle")}
        closeLabel={t("admin.actions.cancel")}
        onClose={() => setConfirming(false)}
      >
        <p className="mb-4 text-body">{t("panel.confirmSubmit", { title })}</p>
        <div className="flex justify-end">
          <Button onClick={() => mutate(publicId, { onSettled: () => setConfirming(false) })} disabled={isPending}>
            {t("panel.submit")}
          </Button>
        </div>
      </Modal>
    </div>
  );
}
