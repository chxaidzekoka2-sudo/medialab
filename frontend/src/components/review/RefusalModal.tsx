"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { commentSchema, type ReviewKind } from "@/api/review/types";
import { FormAlert } from "@/components/auth/FormAlert";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";
import { TextArea } from "@/components/ui/TextArea";

type Props = {
  decision: "return" | "reject";
  kind: ReviewKind;
  busy: boolean;
  onClose: () => void;
  onConfirm: (comment: string) => void;
};

// დაბრუნება ან უარყოფა: ახსნა სავალდებულოა. ყოველ გახსნაზე ფორმა ცარიელია.
export function RefusalModal({ decision, kind, busy, onClose, onConfirm }: Props) {
  const t = useTranslations();
  const [empty, setEmpty] = useState(false);

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const comment = commentSchema.safeParse(new FormData(event.currentTarget).get("comment"));
    setEmpty(!comment.success);
    if (comment.success) onConfirm(comment.data);
  }

  return (
    <Modal open title={t(`review.${decision}`)} closeLabel={t("admin.actions.cancel")} onClose={onClose}>
      <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
        <p className="text-body">{t(`review.${decision}Hint.${kind}`)}</p>
        <TextArea name="comment" label={t(`review.${decision}Comment`)} maxLength={2000} />
        <FormAlert message={empty ? t("review.commentRequired") : null} />
        <div className="flex justify-end">
          <Button type="submit" disabled={busy}>
            {t(`review.${decision}`)}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
