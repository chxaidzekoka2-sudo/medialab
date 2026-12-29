"use client";

import { useTranslations } from "next-intl";
import { useEffect, useState } from "react";
import { useRequestRemoval } from "@/api/materials/request-removal";
import { removalKinds, type AdminMaterial, type RemovalKind } from "@/api/materials/types";
import { FormAlert } from "@/components/auth/FormAlert";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";
import { useRouter } from "@/i18n/navigation";
import { apiErrors } from "@/lib/api-client";
import { canRequestRemoval } from "./canEdit";

// მოხსნას ან წაშლას ამტვირთავი მხოლოდ ითხოვს, წყვეტს ადმინი.
export function RemovalActions({ item }: { item: AdminMaterial }) {
  const t = useTranslations();
  const router = useRouter();
  const [asking, setAsking] = useState<RemovalKind | null>(null);
  const { mutate, isPending, error, reset } = useRequestRemoval();

  // გვერდის დატოვებისას ძველი შეცდომა იშლება: Next გვერდის მდგომარეობას ინახავს.
  useEffect(() => reset, [reset]);

  if (!canRequestRemoval(item)) return null;
  // საიტიდან მხოლოდ გამოქვეყნებული მოიხსნება.
  const kinds = removalKinds.filter((kind) => kind === "DELETE" || item.status === "PUBLISHED");

  function send(kind: RemovalKind) {
    mutate(
      { publicId: item.publicId, kind },
      {
        onSuccess: () => {
          router.push("/panel");
          router.refresh();
        },
        onSettled: () => setAsking(null),
      },
    );
  }

  return (
    <section className="flex max-w-3xl flex-col items-start gap-3 border-t border-line pt-8">
      <h2 className="font-heading text-card text-navy">{t("panel.removal.title")}</h2>
      <p className="text-body text-muted">{t("panel.removal.hint")}</p>
      <div className="flex flex-wrap gap-2">
        {kinds.map((kind) => (
          <Button key={kind} onClick={() => setAsking(kind)} disabled={isPending}>
            {t(`panel.removal.${kind}.button`)}
          </Button>
        ))}
      </div>
      <FormAlert message={error && t(error.message === apiErrors.conflict ? "admin.conflict" : "admin.failed")} />
      {asking && (
        <Modal
          open
          title={t(`panel.removal.${asking}.button`)}
          closeLabel={t("admin.actions.cancel")}
          onClose={() => setAsking(null)}
        >
          <p className="mb-4 text-body">{t(`panel.removal.${asking}.confirm`, { title: item.title })}</p>
          <div className="flex justify-end">
            <Button onClick={() => send(asking)} disabled={isPending}>
              {t("panel.removal.send")}
            </Button>
          </div>
        </Modal>
      )}
    </section>
  );
}
