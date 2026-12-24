"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";

type Props = { label: string; text: string; busy: boolean; onConfirm: (close: () => void) => void };

// ღილაკი, რომელიც ჯერ ეკითხება (მაგ. წაშლა, BRD 8).
export function ConfirmAction({ label, text, busy, onConfirm }: Props) {
  const t = useTranslations("admin.actions");
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);

  return (
    <>
      <Button onClick={() => setOpen(true)} disabled={busy}>
        {label}
      </Button>
      <Modal open={open} title={label} closeLabel={t("cancel")} onClose={close}>
        <p className="mb-4 text-body">{text}</p>
        <div className="flex justify-end gap-2">
          <Button onClick={close}>{t("cancel")}</Button>
          <Button onClick={() => onConfirm(close)} disabled={busy}>
            {label}
          </Button>
        </div>
      </Modal>
    </>
  );
}
