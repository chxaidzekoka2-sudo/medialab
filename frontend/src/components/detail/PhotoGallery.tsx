"use client";

import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import CloseIcon from '@mui/icons-material/Close';
import Image from "next/image";
import { useTranslations } from "next-intl";
import { useEffect, useRef, useState, type KeyboardEvent } from "react";
import { StateMessage } from "@/components/ui/StateMessage";

const control = "absolute flex size-12 cursor-pointer items-center justify-center rounded-base bg-deep text-on-deep";

export function PhotoGallery({ photos }: { photos: string[] }) {
  const t = useTranslations("photo");
  const ref = useRef<HTMLDialogElement>(null);
  const [current, setCurrent] = useState<number | null>(null);
  const open = current !== null;

  useEffect(() => {
    const dialog = ref.current;
    if (open && !dialog?.open) dialog?.showModal();
    if (!open && dialog?.open) dialog.close();
  }, [open]);

  if (photos.length === 0) return <StateMessage state="empty" text={t("empty")} />;

  // ბოლოდან პირველზე გადადის და პირიქით.
  const step = (by: number) => setCurrent((i) => (i === null ? i : (i + by + photos.length) % photos.length));

  function onKeyDown(event: KeyboardEvent) {
    if (event.key === "ArrowRight") step(1);
    if (event.key === "ArrowLeft") step(-1);
  }

  return (
    <>
      <ul className="grid grid-cols-2 gap-3 sm:grid-cols-3">
        {photos.map((photo, index) => (
          <li key={index}>
            <button
              type="button"
              onClick={() => setCurrent(index)}
              aria-label={t("open", { number: index + 1 })}
              className="relative block aspect-video w-full cursor-pointer overflow-hidden rounded-base bg-surface focus-visible:outline-2 focus-visible:outline-navy"
            >
              <Image src={photo} unoptimized={photo.startsWith("https://")} alt="" fill sizes="(min-width: 1024px) 270px, 50vw" className="object-cover" />
            </button>
          </li>
        ))}
      </ul>

      <dialog
        ref={ref}
        onClose={() => setCurrent(null)}
        onKeyDown={onKeyDown}
        aria-label={t("viewer")}
        className="m-0 h-dvh max-h-none w-full max-w-none bg-deep"
      >
        {current !== null && (
          <div className="relative size-full">
            <Image src={photos[current]} unoptimized={photos[current].startsWith("https://")} alt={t("alt", { number: current + 1 })} fill sizes="100vw" className="object-contain" />
            <button type="button" onClick={() => setCurrent(null)} aria-label={t("close")} className={`${control} top-3 right-3`}>
              <CloseIcon />
            </button>
            <button type="button" onClick={() => step(-1)} aria-label={t("previous")} className={`${control} top-1/2 left-3 -translate-y-1/2`}>
              <ChevronLeftIcon />
            </button>
            <button type="button" onClick={() => step(1)} aria-label={t("next")} className={`${control} top-1/2 right-3 -translate-y-1/2`}>
              <ChevronRightIcon />
            </button>
            <p aria-live="polite" className="absolute bottom-3 left-1/2 -translate-x-1/2 rounded-base bg-deep px-3 py-1 text-meta text-on-deep">
              {current + 1} / {photos.length}
            </p>
          </div>
        )}
      </dialog>
    </>
  );
}
