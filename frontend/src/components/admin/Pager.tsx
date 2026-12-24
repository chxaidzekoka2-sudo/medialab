import { useTranslations } from "next-intl";
import { Button } from "@/components/ui/Button";

type Props = { page: number; totalPages: number; onPage: (page: number) => void };

export function Pager({ page, totalPages, onPage }: Props) {
  const t = useTranslations("admin.actions");
  if (totalPages <= 1) return null;

  return (
    <div className="flex items-center justify-center gap-4">
      <Button onClick={() => onPage(page - 1)} disabled={page === 0}>
        {t("previous")}
      </Button>
      <p className="text-meta text-muted">
        {page + 1} / {totalPages}
      </p>
      <Button onClick={() => onPage(page + 1)} disabled={page + 1 >= totalPages}>
        {t("next")}
      </Button>
    </div>
  );
}
