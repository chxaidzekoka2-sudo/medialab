import { soundCloudUrl } from "@/api/materials/types";

// SoundCloud-ის ფლეერის (Widget API) კავშირი. აუდიო SoundCloud-ზე ინახება (TD-18.7),
// საიტი მხოლოდ მის ფლეერს მართავს: ჩართვა, პაუზა, გადახვევა.

type Progress = { currentPosition: number; relativePosition: number };

export type Widget = {
  bind(event: string, listener: (progress: Progress) => void): void;
  play(): void;
  pause(): void;
  seekTo(milliseconds: number): void;
  getDuration(callback: (milliseconds: number) => void): void;
};

type WidgetApi = {
  (iframe: HTMLIFrameElement): Widget;
  Events: { READY: string; PLAY: string; PAUSE: string; FINISH: string; PLAY_PROGRESS: string; ERROR: string };
};

declare global {
  interface Window {
    SC?: { Widget: WidgetApi };
  }
}


export function isSoundCloud(url: string) {
  return soundCloudUrl.test(url);
}

export function embedUrl(url: string) {
  const params = new URLSearchParams({ url, auto_play: "true", visual: "false", show_artwork: "false" });
  return `https://w.soundcloud.com/player/?${params}`;
}

let loading: Promise<WidgetApi> | null = null;

// სკრიპტი ერთხელ იტვირთება, პირველი ჩართვისას.
export function loadWidgetApi(): Promise<WidgetApi> {
  if (window.SC) return Promise.resolve(window.SC.Widget);
  loading ??= new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = "https://w.soundcloud.com/player/api.js";
    script.async = true;
    script.onload = () => (window.SC ? resolve(window.SC.Widget) : reject(new Error("SoundCloud")));
    script.onerror = () => {
      loading = null;
      reject(new Error("SoundCloud"));
    };
    document.head.append(script);
  });
  return loading;
}
