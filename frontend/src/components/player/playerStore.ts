import type { Widget } from "./widgetApi";

export type Track = { id: string; title: string; authors: string; coverUrl: string | null; url: string; durationMs: number };

type PlayerState = {
  track: Track | null;
  ready: boolean;
  playing: boolean;
  positionMs: number;
  durationMs: number;
  failedId: string | null; // ბოლო ჩანაწერი, რომელიც ვერ ჩაიტვირთა
};

const closed: PlayerState = { track: null, ready: false, playing: false, positionMs: 0, durationMs: 0, failedId: null };

// ერთი ფლეერი მთელ საიტზე: მდგომარეობა გვერდების გარეთაა და გადასვლისას არ იკარგება.
let state = closed;
let widget: Widget | null = null;
const listeners = new Set<() => void>();

function set(changes: Partial<PlayerState>) {
  state = { ...state, ...changes };
  listeners.forEach((listener) => listener());
}

export const playerStore = {
  get: () => state,
  getServer: () => closed,
  subscribe(listener: () => void) {
    listeners.add(listener);
    return () => void listeners.delete(listener);
  },
  open(track: Track) {
    widget = null;
    set({ ...closed, track, durationMs: track.durationMs });
  },
  toggle() {
    if (state.playing) widget?.pause();
    else widget?.play();
  },
  seek(positionMs: number) {
    widget?.seekTo(positionMs);
    set({ positionMs });
  },
  close: () => {
    widget = null;
    set(closed);
  },
  fail: () => {
    widget = null;
    set({ ...closed, failedId: state.track?.id ?? null });
  },
  connect(newWidget: Widget) {
    widget = newWidget;
  },
  update: (changes: Partial<Pick<PlayerState, "ready" | "playing" | "positionMs" | "durationMs">>) => set(changes),
};
