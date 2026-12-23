"use client";

import LinkIcon from '@mui/icons-material/Link';
import { useTranslations } from "next-intl";
import { useState } from "react";
import { Button } from "@/components/ui/Button";

// სოციალური ქსელების სია ჯერ არ არის დადგენილი, ამიტომ მხოლოდ ბმულის კოპირებაა.
export function ShareLink() {
  const t = useTranslations("detail");
  const [result, setResult] = useState<"copied" | "copyFailed" | null>(null);

  async function copy() {
    try {
      await navigator.clipboard.writeText(window.location.href);
      setResult("copied");
    } catch {
      setResult("copyFailed");
    }
  }

  return (
    <div>
      <Button onClick={copy}>
        <span className="flex items-center gap-2">
          <LinkIcon fontSize="small" />
          {t("copy")}
        </span>
      </Button>
      <p role="status" className="mt-2 text-meta text-muted">
        {result && t(result)}
      </p>
    </div>
  );
}
