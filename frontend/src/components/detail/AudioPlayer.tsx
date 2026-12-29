"use client";

import { useTranslations } from "next-intl";
import { PlayButton } from "@/components/player/PlayButton";
import { playerStore, type Track } from "@/components/player/playerStore";
import { SeekBar } from "@/components/player/SeekBar";
import { usePlayer } from "@/components/player/usePlayer";
import { StateMessage } from "@/components/ui/StateMessage";

// PUB-006, ფლეერი გვერდზე. თვითონ ხმა ქვედა ზოლშია (PUB-007) და გვერდის დატოვებისას გრძელდება.
export function AudioPlayer({ track }: { track: Track }) {
  const t = useTranslations("audio");
  const player = usePlayer();
  const current = player.track?.id === track.id;

  return (
    <div className="flex flex-col gap-4">
      <div className="flex items-center gap-4 rounded-base bg-surface p-4">
        <PlayButton
          playing={current && player.playing}
          disabled={current && !player.ready}
          labels={{ play: t("play"), pause: t("pause") }}
          onClick={() => (current ? playerStore.toggle() : playerStore.open(track))}
        />
        <SeekBar
          label={t("seek")}
          positionMs={current ? player.positionMs : 0}
          durationMs={current ? player.durationMs : track.durationMs}
          disabled={!current || !player.ready}
          onSeek={playerStore.seek}
        />
      </div>
      {player.failedId === track.id && <StateMessage state="error" text={t("failed")} />}
    </div>
  );
}
