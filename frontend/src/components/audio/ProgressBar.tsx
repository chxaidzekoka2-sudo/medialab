"use client";

type Props = {
  position: number;
  duration: number | null;
  label: string;
  onSeek?: (seconds: number) => void; // არ არის: მხოლოდ ჩვენებაა
};

// PUB-006, PUB-007: თხელი ზოლი. გადასახვევად ზედ უხილავი სლაიდერია (კლავიატურითაც მუშაობს).
export function ProgressBar({ position, duration, label, onSeek }: Props) {
  const percent = duration ? Math.min(100, (position / duration) * 100) : 0;

  return (
    <div className="relative h-1 w-full rounded-base bg-line focus-within:outline-2 focus-within:outline-offset-4 focus-within:outline-navy">
      <div className="h-full rounded-base bg-navy" style={{ width: `${percent}%` }} />
      {onSeek && duration ? (
        <input
          type="range"
          min={0}
          max={duration}
          step={1}
          value={Math.floor(position)}
          onChange={(event) => onSeek(Number(event.target.value))}
          aria-label={label}
          className="absolute -inset-y-2 inset-x-0 w-full cursor-pointer opacity-0"
        />
      ) : null}
    </div>
  );
}
