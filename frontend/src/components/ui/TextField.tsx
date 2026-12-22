import { useId, type InputHTMLAttributes } from "react";
import { fieldStyle } from "./field-style";

type Props = Omit<InputHTMLAttributes<HTMLInputElement>, "className" | "id"> & {
  label: string;
  error?: string;
};

export function TextField({ label, error, ...props }: Props) {
  const id = useId();
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={id} className="text-meta text-muted">
        {label}
      </label>
      <input
        id={id}
        className={fieldStyle}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `${id}-error` : undefined}
        {...props}
      />
      {error && (
        <p id={`${id}-error`} className="text-meta font-bold text-ink">
          {error}
        </p>
      )}
    </div>
  );
}
