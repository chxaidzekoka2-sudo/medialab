import { useId, type SelectHTMLAttributes } from "react";
import { fieldStyle } from "./field-style";

type Props = Omit<SelectHTMLAttributes<HTMLSelectElement>, "className" | "id" | "children"> & {
  label: string;
  options: { value: string; label: string }[];
};

// PUB-005, წლისა და სემესტრის ფილტრი.
export function SelectField({ label, options, ...props }: Props) {
  const id = useId();
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={id} className="text-meta text-muted">
        {label}
      </label>
      <select id={id} className={fieldStyle} {...props}>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  );
}
