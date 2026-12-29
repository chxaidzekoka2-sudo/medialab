"use client";

import { useTranslations } from "next-intl";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";

type Props = { title: string; busy: boolean; onClose: () => void; onConfirm: () => void };

// წაშლა უკან აღარ ბრუნდება, ამიტომ ჯერ ვეკითხებით.
export function DeleteModal({ title, busy, onClose, onConfirm }: Props) {
  const t = useTranslations();
  return (
    <Modal open title={t("review.deleteTitle")} closeLabel={t("admin.actions.cancel")} onClose={onClose}>
      <p className="mb-4 text-body">{t("review.deleteConfirm", { title })}</p>
      <div className="flex justify-end">
        <Button onClick={onConfirm} disabled={busy}>
          {t("review.deleteButton")}
        </Button>
      </div>
    </Modal>
  );
}
