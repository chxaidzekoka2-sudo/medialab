import { PageFlip } from "page-flip";
import { useEffect, useRef, useState } from "react";
import { createLazyPages } from "./lazyPages";
import type { Pdf } from "./pdf";

// page-flip საკუთარ DOM-ს თვითონ მართავს, ამიტომ გვერდები React-ის გარეთ იქმნება.
export function useFlipBook(pdf: Pdf, ratio: number, pageLabel: (number: number) => string) {
  const ref = useRef<HTMLDivElement>(null);
  const book = useRef<PageFlip | null>(null);
  const [page, setPage] = useState(0);
  const [spread, setSpread] = useState(false);
  const label = useRef(pageLabel);

  useEffect(() => {
    const root = document.createElement("div");
    const images: HTMLImageElement[] = [];
    const pages = Array.from({ length: pdf.numPages }, (_, index) => {
      const element = document.createElement("div");
      element.className = "overflow-hidden border border-line bg-white";
      const image = document.createElement("img");
      image.alt = label.current(index + 1);
      image.className = "size-full object-contain";
      element.append(image);
      images.push(image);
      return element;
    });
    root.append(...pages);
    ref.current!.append(root);

    const lazy = createLazyPages(pdf, images);
    const flip = new PageFlip(root, {
      width: 400,
      height: Math.round(400 * ratio),
      size: "stretch",
      minWidth: 280,
      maxWidth: 600,
      minHeight: Math.round(280 * ratio),
      maxHeight: Math.round(600 * ratio),
      showCover: true,
      maxShadowOpacity: 0.3,
      flippingTime: window.matchMedia("(prefers-reduced-motion: reduce)").matches ? 1 : 700,
    });
    flip.on("init", ({ data }) => {
      setSpread(data.mode === "landscape");
      lazy.show(data.page);
    });
    flip.on("flip", ({ data }) => {
      setPage(data);
      lazy.show(data);
    });
    flip.on("changeOrientation", ({ data }) => setSpread(data === "landscape"));
    flip.loadFromHTML(pages);
    book.current = flip;

    return () => {
      book.current = null;
      lazy.close();
      flip.destroy();
      setPage(0);
    };
  }, [pdf, ratio]);

  return {
    ref,
    page,
    spread,
    next: () => book.current?.flipNext(),
    previous: () => book.current?.flipPrev(),
  };
}
