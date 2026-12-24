"use client";

import OpenInNewIcon from '@mui/icons-material/OpenInNew';
import { useTranslations } from "next-intl";
import { useEffect } from "react";
import { formatDuration } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { useAudioPlayer, type Track } from "./audioPlayerContext";
import { PlayButton } from "./PlayButton";
import { ProgressBar } from "./ProgressBar";
import { loadWidgetApi } from "./soundcloud";

// PUB-006: ფლეერი აუდიოს გვერდზე. თავად ხმას საერთო ფლეერი უკრავს (PUB-007).
export function InlinePlayer({ track }: { track: Track }) {
  const t = useTranslations("audio");
  const player = useAudioPlayer();
  const current = player.track?.publicId === track.publicId;

  // სკრიპტი წინასწარ იტვირთება, რომ ღილაკზე დაჭერისას ხმა მაშინვე ჩაირთოს.
  useEffect(() => {
    loadWidgetApi().catch(() => undefined);
  }, []);

  if (current && player.status === "error") {
    return (
      <div className="flex flex-col gap-3 rounded-base bg-surface p-6">
        <StateMessage state="error" text={t("failed")} />
        <a href={track.audioUrl} target="_blank" rel="noopener noreferrer" className="inline-flex items-center gap-2 text-body font-bold text-navy underline">
          {t("listen")}
          <OpenInNewIcon fontSize="small" />
        </a>
      </div>
    );
  }

  const position = current ? player.position : 0;
  const duration = current ? player.duration : track.durationSeconds;

  return (
    <div className="flex items-center gap-5 rounded-base bg-surface p-6">
      <PlayButton
        size="large"
        playing={current && player.status === "playing"}
        busy={current && player.status === "loading"}
        onClick={() => (current ? player.toggle() : player.play(track))}
      />
      <div className="flex min-w-0 grow flex-col gap-2">
        <ProgressBar position={position} duration={duration} label={t("seek")} onSeek={current ? player.seek : undefined} />
        <div className="flex justify-between text-meta text-muted">
          <span>{formatDuration(Math.floor(position))}</span>
          <span>{duration ? formatDuration(duration) : ""}</span>
        </div>
      </div>
    </div>
  );
}
