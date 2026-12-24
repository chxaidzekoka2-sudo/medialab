"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";
import { TextArea } from "@/components/ui/TextArea";

type Props = { label: string; fieldLabel: string; busy: boolean; onSend: (comment: string, close: () => void) => void };

// დაბრუნება, უარყოფა ან უარი: მიზეზი სავალდებულოა და ამტვირთველს უჩანს (BRD 4).
export function CommentAction({ label, fieldLabel, busy, onSend }: Props) {
  const t = useTranslations("admin");
  const [open, setOpen] = useState(false);
  const [missing, setMissing] = useState(false);
  const close = () => {
    setOpen(false);
    setMissing(false);
  };

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const comment = String(new FormData(event.currentTarget).get("comment") ?? "").trim();
    setMissing(!comment);
    if (comment) onSend(comment, close);
  }

  return (
    <>
      <Button onClick={() => setOpen(true)} disabled={busy}>
        {label}
      </Button>
      <Modal open={open} title={label} closeLabel={t("actions.cancel")} onClose={close}>
        <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
          <TextArea name="comment" label={fieldLabel} rows={4} maxLength={2000} />
          {missing && (
            <p role="alert" className="text-meta font-bold text-ink">
              {t("review.commentRequired")}
            </p>
          )}
          <div className="flex justify-end gap-2">
            <Button onClick={close}>{t("actions.cancel")}</Button>
            <Button type="submit" disabled={busy}>
              {label}
            </Button>
          </div>
        </form>
      </Modal>
    </>
  );
}
