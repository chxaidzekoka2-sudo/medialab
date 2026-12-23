import type { PDFDocumentProxy } from "pdfjs-dist";

export type Pdf = PDFDocumentProxy;

// pdf.js მხოლოდ ბრაუზერში იტვირთება. ფაილი ნაწილებად მოდის: მხოლოდ საჭირო გვერდები.
export function openPdf(url: string) {
  return import("pdfjs-dist/legacy/build/pdf.mjs").then((pdfjs) => {
    pdfjs.GlobalWorkerOptions.workerSrc = new URL("pdfjs-dist/legacy/build/pdf.worker.min.mjs", import.meta.url).toString();
    return pdfjs.getDocument({
      url,
      cMapUrl: "/pdfjs/cmaps/",
      standardFontDataUrl: "/pdfjs/standard_fonts/",
      wasmUrl: "/pdfjs/wasm/",
      disableAutoFetch: true,
      disableStream: true,
    });
  });
}

// გვერდს მოცემული სიგანის სურათად ხატავს და მის დროებით მისამართს აბრუნებს.
export async function renderPage(pdf: Pdf, number: number, width: number): Promise<string> {
  const page = await pdf.getPage(number);
  const viewport = page.getViewport({ scale: width / page.getViewport({ scale: 1 }).width });
  const canvas = document.createElement("canvas");
  canvas.width = Math.floor(viewport.width);
  canvas.height = Math.floor(viewport.height);
  await page.render({ canvas, viewport }).promise;
  const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, "image/jpeg", 0.9));
  if (!blob) throw new Error("page render failed");
  return URL.createObjectURL(blob);
}
