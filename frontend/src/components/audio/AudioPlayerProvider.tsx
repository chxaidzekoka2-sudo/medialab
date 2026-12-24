"use client";

import { useCallback, useMemo, useRef, useState, type ReactNode } from "react";
import { AudioPlayerContext, type PlayerStatus, type Track } from "./audioPlayerContext";
import { MiniPlayer } from "./MiniPlayer";
import { embedUrl, loadWidgetApi, type Widget } from "./soundcloud";

// საიტის ჩარჩოშია (layout), ამიტომ გვერდიდან გვერდზე გადასვლისას მოსმენა არ წყდება (BRD 6, TD-13.3).
export function AudioPlayerProvider({ children }: { children: ReactNode }) {
  const [track, setTrack] = useState<Track | null>(null);
  const [status, setStatus] = useState<PlayerStatus>("loading");
  const [position, setPosition] = useState(0);
  const [duration, setDuration] = useState<number | null>(null);
  const widget = useRef<Widget | null>(null);

  const play = useCallback((next: Track) => {
    setStatus("loading");
    // სკრიპტი ჯერ უნდა ჩაიტვირთოს, რომ ფლეერის „მზადაა“ შეტყობინება არ გამოგვრჩეს.
    loadWidgetApi().then(
      () => {
        widget.current = null;
        setPosition(0);
        setDuration(next.durationSeconds);
        setTrack(next);
      },
      () => {
        setTrack(next);
        setStatus("error");
      },
    );
  }, []);

  const connect = useCallback((iframe: HTMLIFrameElement) => {
    const api = window.SC?.Widget;
    if (!api) return setStatus("error");
    const current = api(iframe);
    widget.current = current;
    current.bind(api.Events.READY, () => current.getDuration((ms) => ms > 0 && setDuration(Math.round(ms / 1000))));
    current.bind(api.Events.PLAY, () => setStatus("playing"));
    current.bind(api.Events.PAUSE, () => setStatus("paused"));
    current.bind(api.Events.FINISH, () => {
      setStatus("paused");
      setPosition(0);
    });
    current.bind(api.Events.PLAY_PROGRESS, (progress) => setPosition(progress.currentPosition / 1000));
    current.bind(api.Events.ERROR, () => setStatus("error"));
  }, []);

  const value = useMemo(
    () => ({
      track,
      status,
      position,
      duration,
      play,
      toggle: () => (status === "playing" ? widget.current?.pause() : widget.current?.play()),
      seek: (seconds: number) => {
        widget.current?.seekTo(seconds * 1000);
        setPosition(seconds);
      },
      close: () => {
        widget.current?.pause();
        widget.current = null;
        setTrack(null);
      },
    }),
    [track, status, position, duration, play],
  );

  return (
    <AudioPlayerContext.Provider value={value}>
      {children}
      {track && (
        <>
          {/* ქვედა ზოლი გვერდის ბოლოს არ უნდა ფარავდეს */}
          <div aria-hidden className="h-24 lg:h-20" />
          <MiniPlayer />
          {status !== "error" && (
            <iframe
              key={`${track.publicId}:${track.audioUrl}`}
              src={embedUrl(track.audioUrl)}
              onLoad={(event) => connect(event.currentTarget)}
              allow="autoplay"
              title={track.title}
              tabIndex={-1}
              aria-hidden
              className="pointer-events-none fixed bottom-0 left-0 size-px opacity-0"
            />
          )}
        </>
      )}
    </AudioPlayerContext.Provider>
  );
}
