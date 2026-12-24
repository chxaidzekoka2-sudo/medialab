"use client";

import PauseIcon from '@mui/icons-material/Pause';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import { useTranslations } from "next-intl";

type Props = { playing: boolean; busy?: boolean; size: "large" | "small"; onClick: () => void };

// PUB-006 (დიდი) და PUB-007 (პატარა): მრგვალი ღილაკი.
export function PlayButton({ playing, busy, size, onClick }: Props) {
  const t = useTranslations("audio");

  return (
    <button
      type="button"
      onClick={onClick}
      disabled={busy}
      aria-busy={busy}
      aria-label={playing ? t("pause") : t("play")}
      className={`flex shrink-0 cursor-pointer items-center justify-center rounded-full border-2 border-navy text-navy hover:bg-surface focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-navy disabled:cursor-default disabled:opacity-50 ${
        size === "large" ? "size-14" : "size-11"
      }`}
    >
      {playing ? <PauseIcon fontSize={size === "large" ? "large" : "medium"} /> : <PlayArrowIcon fontSize={size === "large" ? "large" : "medium"} />}
    </button>
  );
}
