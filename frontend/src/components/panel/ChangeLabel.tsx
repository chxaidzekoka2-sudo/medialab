import { useTranslations } from "next-intl";
import type { MaterialChange } from "@/api/materials/types";

// სტატუსის ქვეშ: რა ხდება მასალის შესწორებასა და მოთხოვნაზე.
export function ChangeLabel({ change }: { change: MaterialChange }) {
  const t = useTranslations("panel.change");
  return (
    <>
      {change.editStatus && <span className="block text-meta text-muted">{t(`EDIT_${change.editStatus}`)}</span>}
      {change.removal && (
        <span className="block text-meta text-muted">
          {t(change.removalComment === null ? `${change.removal}_PENDING` : `${change.removal}_RETURNED`)}
        </span>
      )}
    </>
  );
}
