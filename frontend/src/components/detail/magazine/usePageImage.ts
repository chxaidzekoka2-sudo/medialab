import { useEffect, useState } from "react";
import { renderPage, type Pdf } from "./pdf";

type State = { number: number; url: string } | "loading" | "error";

// ერთი გვერდი მაღალი გარჩევადობით, გადიდებისთვის.
export function usePageImage(pdf: Pdf, number: number): State {
  const [state, setState] = useState<State>("loading");

  useEffect(() => {
    let cancelled = false;
    let created: string | null = null;

    renderPage(pdf, number, 2400)
      .then((url) => {
        if (cancelled) return URL.revokeObjectURL(url);
        created = url;
        setState({ number, url });
      })
      .catch(() => {
        if (!cancelled) setState("error");
      });

    return () => {
      cancelled = true;
      if (created) URL.revokeObjectURL(created);
    };
  }, [pdf, number]);

  return typeof state === "object" && state.number !== number ? "loading" : state;
}
