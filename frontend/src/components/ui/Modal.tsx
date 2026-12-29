"use client";

import CloseIcon from '@mui/icons-material/Close';
import { useEffect, useId, useRef, type ReactNode } from "react";

type Props = {
  open: boolean;
  title: string;
  closeLabel: string;
  onClose: () => void;
  children: ReactNode;
};

// დიზაინში ფანჯარა არ არის: აწყობილია თემის ფერებითა და ზომებით.
export function Modal({ open, title, closeLabel, onClose, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();

  useEffect(() => {
    const dialog = ref.current;
    if (open) dialog?.showModal();
    // გვერდის დატოვებისას იხურება: Next გვერდს მალავს და ღია ფანჯარა სხვა გვერდსაც დაბლოკავდა.
    return () => dialog?.close();
  }, [open]);

  return (
    <dialog
      ref={ref}
      // თავიდან გახსნილ ფანჯარას წინა დახურვის დაგვიანებული შეტყობინება არ ხურავს.
      onClose={() => !ref.current?.open && onClose()}
      aria-labelledby={titleId}
      className="m-auto w-full max-w-md rounded-base bg-white p-6 text-ink backdrop:bg-navy/60"
    >
      <div className="mb-4 flex items-start justify-between gap-4">
        <h2 id={titleId} className="font-heading text-card text-navy">
          {title}
        </h2>
        <button type="button" onClick={onClose} aria-label={closeLabel} className="cursor-pointer text-muted">
          <CloseIcon fontSize="small" />
        </button>
      </div>
      {children}
    </dialog>
  );
}
