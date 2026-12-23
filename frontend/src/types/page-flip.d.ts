// page-flip-ს ტიპები არ მოჰყვება; აქ მხოლოდ ის არის, რასაც ვიყენებთ.
declare module "page-flip" {
  type Orientation = "portrait" | "landscape";
  type Settings = {
    width: number;
    height: number;
    size: "fixed" | "stretch";
    minWidth: number;
    maxWidth: number;
    minHeight: number;
    maxHeight: number;
    startPage: number;
    showCover: boolean;
    usePortrait: boolean;
    maxShadowOpacity: number;
    flippingTime: number;
  };
  export class PageFlip {
    constructor(element: HTMLElement, settings: Partial<Settings>);
    loadFromHTML(pages: HTMLElement[]): void;
    on(event: "init", handler: (e: { data: { page: number; mode: Orientation } }) => void): void;
    on(event: "flip", handler: (e: { data: number }) => void): void;
    on(event: "changeOrientation", handler: (e: { data: Orientation }) => void): void;
    flipNext(): void;
    flipPrev(): void;
    destroy(): void;
  }
}
