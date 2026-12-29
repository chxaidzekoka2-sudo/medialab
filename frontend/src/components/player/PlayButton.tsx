"use client";

import PauseIcon from '@mui/icons-material/Pause';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';

type Props = { playing: boolean; disabled?: boolean; labels: { play: string; pause: string }; onClick: () => void };

// PUB-006 და PUB-007, მრგვალი ღილაკი.
export function PlayButton({ playing, disabled, labels, onClick }: Props) {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={disabled}
      aria-label={playing ? labels.pause : labels.play}
      className="flex size-12 shrink-0 cursor-pointer items-center justify-center rounded-full border border-navy bg-white text-navy hover:bg-surface focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-navy disabled:cursor-default disabled:opacity-50"
    >
      {playing ? <PauseIcon /> : <PlayArrowIcon />}
    </button>
  );
}
