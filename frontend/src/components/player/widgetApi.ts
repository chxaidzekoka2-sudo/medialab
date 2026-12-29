// SoundCloud-ის საკუთარი ბიბლიოთეკა ფლეერის სამართავად. მხოლოდ იმას აღვწერთ, რასაც ვიყენებთ.
export type WidgetEvent = "ready" | "play" | "pause" | "finish" | "playProgress" | "error";

export type Widget = {
  bind(event: WidgetEvent, listener: (data?: { currentPosition: number }) => void): void;
  play(): void;
  pause(): void;
  seekTo(milliseconds: number): void;
  getDuration(callback: (milliseconds: number | null) => void): void;
};

declare global {
  interface Window {
    SC?: { Widget: (frame: HTMLIFrameElement) => Widget };
  }
}

let loading: Promise<void> | null = null;

// იტვირთება მხოლოდ პირველი მოსმენისას; წარუმატებელი ცდა შემდეგ ჯერზე მეორდება.
export function loadWidgetApi(): Promise<void> {
  loading ??= new Promise<void>((resolve, reject) => {
    const script = document.createElement("script");
    script.src = "https://w.soundcloud.com/player/api.js";
    script.onload = () => resolve();
    script.onerror = () => {
      script.remove();
      loading = null;
      reject(new Error("widget api"));
    };
    document.head.append(script);
  });
  return loading;
}
