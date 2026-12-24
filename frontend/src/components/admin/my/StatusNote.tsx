import { useTranslations } from "next-intl";
import type { AdminMaterial } from "@/api/materials/types";

// რა მდგომარეობაშია მასალა და რა უნდა გააკეთოს ამტვირთველმა (BRD 7).
export function StatusNote({ item }: { item: AdminMaterial }) {
  const t = useTranslations("admin");

  return (
    <div className="flex flex-col gap-2 rounded-base bg-surface p-6" role="status">
      <p className="text-body font-bold text-navy">{t(`status.${item.status}`)}</p>
      <p className="text-body text-ink">{t(`my.notes.${item.status}`)}</p>
      {item.requestKind && <p className="text-body text-ink">{t(`my.requests.${item.requestKind}`)}</p>}
      {item.decisionComment && <p className="text-body text-ink">{t("my.comment", { comment: item.decisionComment })}</p>}
    </div>
  );
}
