"use client";

import CloseIcon from '@mui/icons-material/Close';
import { useTranslations } from "next-intl";
import Image from "next/image";
import { formatDuration, materialHref } from "@/components/material/format";
import { Link } from "@/i18n/navigation";
import { useAudioPlayer } from "./audioPlayerContext";
import { PlayButton } from "./PlayButton";
import { ProgressBar } from "./ProgressBar";

// PUB-007: ქვედა ზოლი. ჩანს, სანამ მნახველი არ დახურავს, ყველა გვერდზე.
export function MiniPlayer() {
  const t = useTranslations("audio");
  const { track, status, position, duration, toggle, seek, close } = useAudioPlayer();
  if (!track) return null;

  return (
    <section aria-label={t("player")} style={{ viewTransitionName: "mini-player" }} className="fixed inset-x-0 bottom-0 z-40 border-t border-line bg-white">
      <div className="mx-auto flex max-w-360 flex-wrap items-center gap-x-4 gap-y-2 px-4 py-3 lg:flex-nowrap lg:gap-6 lg:px-20">
        <Link href={materialHref(track)} className="flex min-w-0 flex-1 items-center gap-3 lg:w-80 lg:flex-none">
          <span className="relative size-12 shrink-0 overflow-hidden rounded-base bg-surface">
            {track.coverUrl && <Image src={track.coverUrl} alt="" fill sizes="48px" unoptimized={track.coverUrl.startsWith("https://")} className="object-cover" />}
          </span>
          <span className="min-w-0">
            <span className="block truncate text-body font-bold text-ink">{track.title}</span>
            <span className="block truncate text-meta text-muted">{track.authors}</span>
          </span>
        </Link>

        {status === "error" ? (
          <p role="alert" className="text-meta text-muted lg:grow">
            {t("failed")}
          </p>
        ) : (
          <>
            <PlayButton size="small" playing={status === "playing"} busy={status === "loading"} onClick={toggle} />
            <div className="order-last flex w-full items-center gap-3 text-meta text-muted lg:order-none lg:w-auto lg:grow">
              <span className="w-12 text-right">{formatDuration(Math.floor(position))}</span>
              <ProgressBar position={position} duration={duration} label={t("seek")} onSeek={seek} />
              <span className="w-12">{duration ? formatDuration(duration) : ""}</span>
            </div>
          </>
        )}

        <button
          type="button"
          onClick={close}
          aria-label={t("close")}
          className="flex size-11 shrink-0 cursor-pointer items-center justify-center rounded-base text-navy hover:bg-surface focus-visible:outline-2 focus-visible:outline-navy"
        >
          <CloseIcon />
        </button>
      </div>
    </section>
  );
}
