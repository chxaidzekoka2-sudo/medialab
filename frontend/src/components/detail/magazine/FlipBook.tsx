import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import ZoomInIcon from '@mui/icons-material/ZoomIn';
import { useTranslations } from "next-intl";
import { useState, type KeyboardEvent } from "react";
import { IconButton } from "./IconButton";
import { PageZoom } from "./PageZoom";
import type { Pdf } from "./pdf";
import { useFlipBook } from "./useFlipBook";

export function FlipBook({ pdf, ratio }: { pdf: Pdf; ratio: number }) {
  const t = useTranslations("magazine");
  const { ref, page, spread, next, previous } = useFlipBook(pdf, ratio, (number) => t("page", { number }));
  const [zoomed, setZoomed] = useState<number | null>(null);
  const total = pdf.numPages;
  // გაშლილ წიგნში ყდის შემდეგ ორი გვერდი ჩანს.
  const last = spread && page > 0 ? Math.min(page + 1, total - 1) : page;

  function onKeyDown(event: KeyboardEvent) {
    if (event.key === "ArrowRight") next();
    if (event.key === "ArrowLeft") previous();
  }

  return (
    <div tabIndex={0} onKeyDown={onKeyDown} aria-label={t("viewer")} role="group" className="focus-visible:outline-2 focus-visible:outline-navy">
      <div className="mb-4 flex items-center justify-center gap-3">
        <IconButton label={t("previous")} onClick={previous} disabled={page === 0}>
          <ChevronLeftIcon />
        </IconButton>
        <p aria-live="polite" data-testid="page-counter" className="min-w-24 text-center text-meta text-muted">
          {last > page ? `${page + 1}–${last + 1}` : page + 1} / {total}
        </p>
        <IconButton label={t("next")} onClick={next} disabled={last >= total - 1}>
          <ChevronRightIcon />
        </IconButton>
        <IconButton label={t("zoom")} onClick={() => setZoomed(page)}>
          <ZoomInIcon />
        </IconButton>
      </div>
      <div ref={ref} />
      {zoomed !== null && <PageZoom pdf={pdf} start={zoomed} onClose={() => setZoomed(null)} />}
    </div>
  );
}
