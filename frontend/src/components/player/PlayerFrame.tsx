"use client";

import { useEffect, useRef, useState } from "react";
import { playerStore, type Track } from "./playerStore";
import { soundcloudEmbed } from "./soundcloud";
import { loadWidgetApi, type WidgetEvent } from "./widgetApi";

const TIMEOUT_MS = 20_000;

// SoundCloud-ის ფანჯარა (ვიწრო ვერსია): თვითონ უკრავს, ჩვენი ღილაკები მას მართავს.
export function PlayerFrame({ track }: { track: Track }) {
  const frame = useRef<HTMLIFrameElement>(null);
  const [src, setSrc] = useState<string>();

  useEffect(() => {
    let active = true;
    const timer = setTimeout(() => !playerStore.get().ready && playerStore.fail(), TIMEOUT_MS);
    loadWidgetApi().then(
      () => active && setSrc(soundcloudEmbed(track.url)),
      () => active && playerStore.fail(),
    );

    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [track.url]);

  useEffect(() => {
    if (!src || !frame.current || !window.SC) return;
    const widget = window.SC.Widget(frame.current);
    let active = true;
    // დახურული ფლეერის დაგვიანებული შეტყობინება ახალს არ უნდა შეეხოს.
    const on = (event: WidgetEvent, listener: (data?: { currentPosition: number }) => void) =>
      widget.bind(event, (data) => active && listener(data));
    playerStore.connect(widget);
    // გაუქმებულ ბმულზე ჯერ „error“ მოდის, მერე „ready“.
    on("error", playerStore.fail);
    on("ready", () => {
      playerStore.update({ ready: true });
      widget.getDuration((durationMs) => active && durationMs && playerStore.update({ durationMs }));
    });
    on("play", () => playerStore.update({ playing: true }));
    on("pause", () => playerStore.update({ playing: false }));
    on("finish", () => playerStore.update({ playing: false, positionMs: 0 }));
    on("playProgress", (data) => data && playerStore.update({ positionMs: data.currentPosition }));
    return () => {
      active = false;
    };
  }, [src]);

  return <iframe ref={frame} src={src} title={track.title} allow="autoplay" className="h-5 w-full" />;
}
