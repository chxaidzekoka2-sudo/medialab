// ზოგ PDF-ს (შრიფტი, JPEG 2000 სურათი) pdf.js-ის დამხმარე ფაილები სჭირდება.
import { cpSync } from "node:fs";

for (const folder of ["cmaps", "standard_fonts", "wasm"]) {
  cpSync(`node_modules/pdfjs-dist/${folder}`, `public/pdfjs/${folder}`, { recursive: true });
}
