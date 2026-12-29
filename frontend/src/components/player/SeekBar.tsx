"use client";

import { formatDuration } from "@/components/material/format";

type Props = { label: string; positionMs: number; durationMs: number; disabled: boolean; onSeek: (positionMs: number) => void };

const time = (milliseconds: number) => formatDuration(Math.floor(milliseconds / 1000));

export function SeekBar({ label, positionMs, durationMs, disabled, onSeek }: Props) {
  return (
    <div className="flex w-full items-center gap-3 text-meta text-muted">
      <span className="tabular-nums">{time(positionMs)}</span>
      <input
        type="range"
        aria-label={label}
        aria-valuetext={time(positionMs)}
        min={0}
        max={Math.max(durationMs, 1)}
        step={1000}
        value={Math.min(positionMs, durationMs)}
        disabled={disabled}
        onChange={(event) => onSeek(Number(event.target.value))}
        className="h-5 min-w-0 flex-1 cursor-pointer accent-navy disabled:cursor-default"
      />
      <span className="tabular-nums">{durationMs ? time(durationMs) : ""}</span>
    </div>
  );
}
