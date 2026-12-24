"use client";

import { createContext, useContext } from "react";

export type Track = {
  publicId: string;
  title: string;
  authors: string;
  coverUrl: string | null;
  audioUrl: string;
  durationSeconds: number | null;
};

export type PlayerStatus = "loading" | "playing" | "paused" | "error";

export type AudioPlayer = {
  track: Track | null;
  status: PlayerStatus;
  position: number; // წამი
  duration: number | null; // წამი
  play: (track: Track) => void;
  toggle: () => void;
  seek: (seconds: number) => void;
  close: () => void;
};

export const AudioPlayerContext = createContext<AudioPlayer | null>(null);

export function useAudioPlayer() {
  const player = useContext(AudioPlayerContext);
  if (!player) throw new Error("useAudioPlayer: AudioPlayerProvider აკლია");
  return player;
}
