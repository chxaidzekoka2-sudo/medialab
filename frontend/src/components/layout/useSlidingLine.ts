"use client";

import { useLayoutEffect, useRef } from "react";

// ოქროსფერი ხაზის კლასები: კონტეინერს relative სჭირდება, ხაზი მის ქვედა კიდეზეა.
export const slidingLineClass =
  "pointer-events-none absolute bottom-0 left-0 h-0.5 bg-gold opacity-0 data-ready:transition-[transform,width,opacity] data-ready:duration-300 data-ready:ease-out motion-reduce:transition-none";

// ერთი ოქროსფერი ხაზი კონტეინერში, რომელიც [data-selected="true"] ელემენტზე გადაცურავს.
// selectedKey იცვლება, როცა მონიშნული პუნქტი იცვლება.
// startFrom: თუ კომპონენტი თავიდან გამოჩნდა (მაგ. ენის შეცვლისას), ხაზი ჯერ აქ დგება და იქიდან გადაცურავს.
export function useSlidingLine<T extends HTMLElement>(selectedKey: string, startFrom?: (container: T) => HTMLElement | null) {
  const containerRef = useRef<T>(null);
  const lineRef = useRef<HTMLSpanElement>(null);

  useLayoutEffect(() => {
    const container = containerRef.current;
    const line = lineRef.current;
    if (!container || !line) return;
    const selected = () => container.querySelector<HTMLElement>('[data-selected="true"]');
    // true, თუ ხაზი დადგა (ელემენტი ჩანს).
    const moveTo = (target: HTMLElement | null) => {
      if (!target) {
        line.style.opacity = "0";
        return false;
      }
      if (target.offsetWidth === 0) return false; // ჯერ არ ჩანს
      const left = target.getBoundingClientRect().left - container.getBoundingClientRect().left;
      line.style.opacity = "1";
      line.style.width = `${target.offsetWidth}px`;
      line.style.transform = `translateX(${left}px)`;
      return true;
    };
    const enableSliding = (then?: () => void) =>
      requestAnimationFrame(() => {
        line.dataset.ready = "true";
        if (then) requestAnimationFrame(then);
      });

    const start = startFrom?.(container) ?? null;
    if (start && start.offsetWidth > 0) {
      // ძველ ადგილზე გადაცურების გარეშე, მერე ახალზე გადაცურავს.
      delete line.dataset.ready;
      moveTo(start);
      enableSliding(() => moveTo(selected()));
    } else if (moveTo(selected()) && !line.dataset.ready) {
      // პირველად ადგილზე დგება გადაცურების გარეშე.
      enableSliding();
    }

    const observer = new ResizeObserver(() => {
      if (moveTo(selected()) && !line.dataset.ready) enableSliding();
    });
    observer.observe(container);
    return () => observer.disconnect();
    // startFrom მხოლოდ გამოჩენისას იკითხება.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedKey]);

  return { containerRef, lineRef };
}
