import type { ButtonHTMLAttributes } from "react";

// PUB-001, „მეტის ჩვენება“.
export function Button({ type = "button", ...props }: Omit<ButtonHTMLAttributes<HTMLButtonElement>, "className">) {
  return (
    <button
      type={type}
      className="h-12 cursor-pointer rounded-base border border-navy bg-white px-8 text-body font-bold text-navy hover:bg-surface focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-navy disabled:cursor-default disabled:opacity-50"
      {...props}
    />
  );
}
