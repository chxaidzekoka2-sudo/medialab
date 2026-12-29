import { useTranslations } from "next-intl";
import type { AdminMaterial } from "@/api/materials/types";

// რედაქტორის შენიშვნა ან უარყოფის მიზეზი.
export function DecisionNote({ item }: { item: AdminMaterial }) {
  const t = useTranslations("panel");
  if (!item.decisionComment || (item.status !== "RETURNED" && item.status !== "REJECTED")) return null;

  return (
    <div className="max-w-3xl rounded-base bg-surface p-4 text-body text-ink">
      <p className="font-bold">{t(`note.${item.status}`)}</p>
      <p className="break-words whitespace-pre-line">{item.decisionComment}</p>
    </div>
  );
}
