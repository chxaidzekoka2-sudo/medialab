import type { ReactNode } from "react";

type Props = { label: string; onClick: () => void; disabled?: boolean; children: ReactNode };

export function IconButton({ label, onClick, disabled, children }: Props) {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={disabled}
      aria-label={label}
      className="flex size-12 cursor-pointer items-center justify-center rounded-base bg-deep text-on-deep focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-navy disabled:cursor-default disabled:opacity-50"
    >
      {children}
    </button>
  );
}
