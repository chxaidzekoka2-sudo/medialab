import { useId, type TextareaHTMLAttributes } from "react";
import { fieldBase } from "./field-style";

type Props = Omit<TextareaHTMLAttributes<HTMLTextAreaElement>, "className" | "id"> & { label: string };

export function TextArea({ label, ...props }: Props) {
  const id = useId();
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={id} className="text-meta text-muted">
        {label}
      </label>
      <textarea id={id} rows={10} className={`py-3 ${fieldBase}`} {...props} />
    </div>
  );
}
