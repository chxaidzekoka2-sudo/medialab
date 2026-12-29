"use client";

import InfoOutlinedIcon from '@mui/icons-material/InfoOutlined';
import { useId } from "react";

// „i“ ნიშანი (მშობელი `relative` უნდა იყოს): ტექსტი ჩანს მაუსის მიტანისას, კლავიატურით ან ტელეფონზე შეხებისას.
export function InfoTip({ label, text }: { label: string; text: string }) {
  const id = useId();
  return (
    <span className="group inline-flex">
      <button
        type="button"
        aria-label={label}
        aria-describedby={id}
        onClick={(event) => event.currentTarget.focus()}
        className="inline-flex cursor-help rounded-base text-navy focus-visible:outline-2 focus-visible:outline-navy"
      >
        <InfoOutlinedIcon fontSize="small" />
      </button>
      <span
        id={id}
        role="tooltip"
        className="invisible absolute top-full left-0 z-10 mt-1 w-64 rounded-base bg-deep p-3 text-meta text-on-deep group-focus-within:visible group-hover:visible"
      >
        {text}
      </span>
    </span>
  );
}
