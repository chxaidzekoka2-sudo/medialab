"use client";

import { useTranslations } from "next-intl";
import { useEffect, useState } from "react";
import { DeleteModal } from "@/components/review/DeleteModal";
import { Button } from "@/components/ui/Button";
import { useRouter } from "@/i18n/navigation";

type Mutation = {
  mutateAsync: (publicId: string) => Promise<void>;
  isPending: boolean;
  error: Error | null;
  reset: () => void;
};

type Props = { publicId: string; confirmText: string; remove: Mutation };

// სამუდამოდ წაშლა: სიახლესა და მასალას საერთო აქვთ.
export function DeleteAction({ publicId, confirmText, remove }: Props) {
  const t = useTranslations();
  const router = useRouter();
  const [confirming, setConfirming] = useState(false);
  const { mutateAsync, isPending, error, reset } = remove;

  // გვერდის დატოვებისას ძველი შეცდომა იშლება: Next გვერდის მდგომარეობას ინახავს.
  useEffect(() => reset, [reset]);

  // წაშლის შემდეგ ეს სტრიქონი სიაში აღარ არის, ამიტომ პასუხს აქ ველოდებით და არა mutate-ის onSuccess-ში.
  async function confirm() {
    try {
      await mutateAsync(publicId);
      router.refresh();
    } catch {
      // შეცდომა ღილაკის ქვეშ ჩანს.
    }
    setConfirming(false);
  }

  return (
    <div className="flex flex-col items-start gap-1 sm:items-end">
      <Button onClick={() => setConfirming(true)}>{t("review.deleteButton")}</Button>
      {error && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t("admin.failed")}
        </p>
      )}
      {confirming && (
        <DeleteModal text={confirmText} busy={isPending} onClose={() => setConfirming(false)} onConfirm={confirm} />
      )}
    </div>
  );
}
