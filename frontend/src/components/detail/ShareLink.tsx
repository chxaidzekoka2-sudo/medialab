"use client";

import LinkIcon from '@mui/icons-material/Link';
import ShareIcon from '@mui/icons-material/Share';
import { useTranslations } from "next-intl";
import { useState } from "react";
import { Button } from "@/components/ui/Button";

// გვერდის ბმულს აკოპირებს. მასალაზე ღილაკს „გაზიარება“ ჰქვია; სოციალური ქსელების ღილაკები გადაწყვეტილებით არ გვაქვს.
export function ShareLink({ label = "copy" }: { label?: "copy" | "share" }) {
  const Icon = label === "share" ? ShareIcon : LinkIcon;
  const t = useTranslations("detail");
  const [result, setResult] = useState<"copied" | "copyFailed" | null>(null);

  async function copy() {
    // მისამართის დანამატი (?… და #…) არ კოპირდება: ბმული ყოველთვის სუფთაა.
    try {
      await navigator.clipboard.writeText(window.location.origin + window.location.pathname);
      setResult("copied");
    } catch {
      setResult("copyFailed");
    }
  }

  return (
    <div>
      <Button onClick={copy}>
        <span className="flex items-center gap-2">
          <Icon fontSize="small" />
          {t(label)}
        </span>
      </Button>
      <p role="status" className="mt-2 text-meta text-muted">
        {result && t(result)}
      </p>
    </div>
  );
}
