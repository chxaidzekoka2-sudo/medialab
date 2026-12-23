"use client";

import DownloadIcon from '@mui/icons-material/Download';
import { useTranslations } from "next-intl";
import { StateMessage } from "@/components/ui/StateMessage";
import { FlipBook } from "./FlipBook";
import { usePdf } from "./usePdf";

export function MagazineViewer({ url }: { url: string }) {
  const t = useTranslations("magazine");
  const state = usePdf(url);

  return (
    <div className="flex min-w-0 flex-col gap-4">
      {state === "loading" && <StateMessage state="loading" text={t("loading")} />}
      {state === "error" && <StateMessage state="error" text={t("error")} />}
      {typeof state === "object" && <FlipBook pdf={state.pdf} ratio={state.ratio} />}
      <a href={url} download className="inline-flex items-center gap-2 self-center text-body font-bold text-navy underline">
        <DownloadIcon fontSize="small" />
        {t("download")}
      </a>
    </div>
  );
}
