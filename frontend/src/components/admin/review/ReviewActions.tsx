"use client";

import { useTranslations } from "next-intl";
import { useApproveMaterial } from "@/api/review/approve";
import { useRejectMaterial } from "@/api/review/reject";
import { useReturnMaterial } from "@/api/review/return";
import { ActionError } from "@/components/admin/ActionError";
import { CommentAction } from "@/components/admin/CommentAction";
import { Button } from "@/components/ui/Button";
import { useRouter } from "@/i18n/navigation";

// დადასტურება, დაბრუნება შენიშვნით ან უარყოფა მიზეზით (BRD 4, სცენარი 9).
export function ReviewActions({ publicId }: { publicId: string }) {
  const t = useTranslations("admin.review");
  const router = useRouter();
  const approve = useApproveMaterial();
  const sendBack = useReturnMaterial();
  const reject = useRejectMaterial();
  const busy = approve.isPending || sendBack.isPending || reject.isPending;
  const done = () => {
    router.push("/admin/review");
    router.refresh();
  };

  return (
    <div className="flex flex-col items-start gap-2">
      <div className="flex flex-wrap gap-2">
        <Button onClick={() => approve.mutate(publicId, { onSuccess: done })} disabled={busy}>
          {t("approve")}
        </Button>
        <CommentAction
          label={t("return")}
          fieldLabel={t("comment")}
          busy={busy}
          onSend={(comment, close) => sendBack.mutate({ publicId, comment }, { onSuccess: done, onSettled: close })}
        />
        <CommentAction
          label={t("reject")}
          fieldLabel={t("comment")}
          busy={busy}
          onSend={(comment, close) => reject.mutate({ publicId, comment }, { onSuccess: done, onSettled: close })}
        />
      </div>
      <ActionError error={approve.error ?? sendBack.error ?? reject.error} />
    </div>
  );
}
