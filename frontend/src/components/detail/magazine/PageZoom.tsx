import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import CloseIcon from '@mui/icons-material/Close';
import ZoomInIcon from '@mui/icons-material/ZoomIn';
import ZoomOutIcon from '@mui/icons-material/ZoomOut';
import { useTranslations } from "next-intl";
import { useEffect, useRef, useState, type KeyboardEvent } from "react";
import { StateMessage } from "@/components/ui/StateMessage";
import { IconButton } from "./IconButton";
import type { Pdf } from "./pdf";
import { usePageImage } from "./usePageImage";

const widths = ["max-w-2xl", "max-w-4xl", "w-[150%]", "w-[250%]"];

// გადიდებული გვერდი: გადაადგილება გადახვევით.
export function PageZoom({ pdf, start, onClose }: { pdf: Pdf; start: number; onClose: () => void }) {
  const t = useTranslations("magazine");
  const ref = useRef<HTMLDialogElement>(null);
  const [page, setPage] = useState(start);
  const [level, setLevel] = useState(1);
  const image = usePageImage(pdf, page + 1);

  useEffect(() => {
    if (!ref.current?.open) ref.current?.showModal();
  }, []);

  const step = (by: number) => setPage((current) => Math.min(Math.max(current + by, 0), pdf.numPages - 1));

  function onKeyDown(event: KeyboardEvent) {
    event.stopPropagation(); // ისრები უკან დარჩენილ წიგნს არ ფურცლავს
    if (event.key === "ArrowRight") step(1);
    if (event.key === "ArrowLeft") step(-1);
  }

  return (
    <dialog
      ref={ref}
      onClose={onClose}
      onKeyDown={onKeyDown}
      aria-label={t("zoom")}
      className="m-0 h-dvh max-h-none w-full max-w-none flex-col bg-surface open:flex"
    >
      <div className="flex flex-wrap items-center justify-center gap-3 bg-white p-3">
        <IconButton label={t("previous")} onClick={() => step(-1)} disabled={page === 0}>
          <ChevronLeftIcon />
        </IconButton>
        <p aria-live="polite" className="text-meta text-muted">{page + 1} / {pdf.numPages}</p>
        <IconButton label={t("next")} onClick={() => step(1)} disabled={page === pdf.numPages - 1}>
          <ChevronRightIcon />
        </IconButton>
        <IconButton label={t("zoomOut")} onClick={() => setLevel(level - 1)} disabled={level === 0}>
          <ZoomOutIcon />
        </IconButton>
        <IconButton label={t("zoomIn")} onClick={() => setLevel(level + 1)} disabled={level === widths.length - 1}>
          <ZoomInIcon />
        </IconButton>
        <IconButton label={t("close")} onClick={onClose}>
          <CloseIcon />
        </IconButton>
      </div>
      <div className="flex-1 overflow-auto p-3">
        <div className={`mx-auto w-full ${widths[level]}`}>
          {image === "error" && <StateMessage state="error" text={t("error")} />}
          {image === "loading" && <StateMessage state="loading" text={t("loading")} />}
          {image !== "error" && image !== "loading" && (
            // PDF-დან ბრაუზერში დახატული სურათია, next/image აქ არ გამოდგება.
            // eslint-disable-next-line @next/next/no-img-element
            <img src={image.url} alt={t("page", { number: page + 1 })} className="w-full" />
          )}
        </div>
      </div>
    </dialog>
  );
}
