"use client";

import { usePathname, useSearchParams } from "next/navigation";
import { useEffect, useState } from "react";

type Status = "idle" | "loading" | "done";

// ოქროსფერი ხაზი ეკრანის თავში, სანამ შემდეგი გვერდი იტვირთება.
// იწყება საიტის შიდა ბმულზე დაჭერისას, მთავრდება, როცა მისამართი შეიცვლება.
export function NavigationProgress() {
  const url = `${usePathname()}?${useSearchParams()}`;
  const [status, setStatus] = useState<Status>("idle");
  const [run, setRun] = useState(0);
  const [seenUrl, setSeenUrl] = useState(url);

  if (seenUrl !== url) {
    setSeenUrl(url);
    if (status === "loading") setStatus("done");
  }

  useEffect(() => {
    function onClick(e: MouseEvent) {
      if (e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
      const link = e.target instanceof Element ? e.target.closest("a") : null;
      if (!link || (link.target && link.target !== "_self") || link.hasAttribute("download")) return;
      const next = new URL(link.href, location.href);
      if (next.origin !== location.origin || next.pathname.startsWith("/api/")) return;
      if (next.pathname === location.pathname && next.search === location.search) return;
      setRun((n) => n + 1);
      setStatus("loading");
    }
    // capture: Next.js-ის Link ბმულს თვითონ ამუშავებს, ამიტომ დაჭერას მანამდე ვიჭერთ.
    document.addEventListener("click", onClick, true);
    return () => document.removeEventListener("click", onClick, true);
  }, []);

  useEffect(() => {
    if (status !== "done") return;
    const timer = setTimeout(() => setStatus("idle"), 500);
    return () => clearTimeout(timer);
  }, [status]);

  if (status === "idle") return null;

  return (
    <div
      key={run}
      aria-hidden
      style={{ viewTransitionName: "nav-progress" }}
      className={`pointer-events-none fixed top-0 left-0 z-50 h-1 bg-gold ${
        status === "loading"
          ? "w-4/5 transition-[width] duration-[8s] ease-out starting:w-0"
          : "w-full opacity-0 transition-[width,opacity] delay-[0s,200ms] duration-300"
      } motion-reduce:transition-none`}
    />
  );
}
