"use client";

import CloseIcon from '@mui/icons-material/Close';
import { PlayButton } from "./PlayButton";
import { PlayerFrame } from "./PlayerFrame";
import { playerStore } from "./playerStore";
import { SeekBar } from "./SeekBar";
import { usePlayer } from "./usePlayer";

export type PlayerLabels = { player: string; play: string; pause: string; seek: string; close: string };

// PUB-007: ზოლი ეკრანის ბოლოში. ტელეფონზე დროის ხაზი მეორე რიგშია.
export function PlayerBar({ labels }: { labels: PlayerLabels }) {
  const { track, ready, playing, positionMs, durationMs } = usePlayer();
  if (!track) return null;

  return (
    <>
      {/* გვერდის ბოლო ზოლის ქვეშ არ უნდა მოექცეს. */}
      <div className="h-40 sm:h-28" />
      <section aria-label={labels.player} className="fixed inset-x-0 bottom-0 z-10 border-t border-navy bg-white">
        <div className="mx-auto grid max-w-360 grid-cols-[1fr_auto_auto] items-center gap-x-4 gap-y-2 px-4 py-3 sm:grid-cols-[1fr_auto_2fr_auto] lg:px-20">
          <div className="flex min-w-0 items-center gap-3">
            {track.coverUrl && (
              // პატარა ყდა: ზოლი Next-ის ხის გარეთაა, ამიტომ ჩვეულებრივი img.
              // eslint-disable-next-line @next/next/no-img-element
              <img src={track.coverUrl} alt="" className="size-12 shrink-0 rounded-base object-cover" />
            )}
            <div className="min-w-0">
              <p className="truncate text-body font-bold text-ink">{track.title}</p>
              <p className="truncate text-meta text-muted">{track.authors}</p>
            </div>
          </div>
          <PlayButton playing={playing} disabled={!ready} labels={labels} onClick={playerStore.toggle} />
          <div className="order-1 col-span-3 flex min-w-0 flex-col gap-1 sm:order-none sm:col-span-1">
            <SeekBar label={labels.seek} positionMs={positionMs} durationMs={durationMs} disabled={!ready} onSeek={playerStore.seek} />
            <PlayerFrame key={track.id} track={track} />
          </div>
          <button
            type="button"
            onClick={playerStore.close}
            aria-label={labels.close}
            className="flex size-12 cursor-pointer items-center justify-center rounded-base text-navy hover:bg-surface focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-navy"
          >
            <CloseIcon />
          </button>
        </div>
      </section>
    </>
  );
}
