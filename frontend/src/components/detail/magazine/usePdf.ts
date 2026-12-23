import { useEffect, useState } from "react";
import { openPdf, type Pdf } from "./pdf";

type State = { pdf: Pdf; ratio: number } | "loading" | "error";

// ხსნის PDF-ს და იგებს პირველი გვერდის პროპორციას (სიმაღლე / სიგანე).
export function usePdf(url: string): State {
  const [state, setState] = useState<State>("loading");

  useEffect(() => {
    let cancelled = false;
    const task = openPdf(url);

    task
      .then(async (loading) => {
        const pdf = await loading.promise;
        const { width, height } = (await pdf.getPage(1)).getViewport({ scale: 1 });
        if (!cancelled) setState({ pdf, ratio: height / width });
      })
      .catch(() => {
        if (!cancelled) setState("error");
      });

    return () => {
      cancelled = true;
      setState("loading");
      task.then((loading) => loading.destroy()).catch(() => {});
    };
  }, [url]);

  return state;
}
