import { renderPage, type Pdf } from "./pdf";

const AHEAD = 4; // რამდენი გვერდი იხატება წინასწარ მიმდინარის ორივე მხარეს
const KEEP = 8; // უფრო შორს მყოფი გვერდები მეხსიერებიდან იშლება

// ხატავს მხოლოდ გახსნილ და მეზობელ გვერდებს.
export function createLazyPages(pdf: Pdf, images: HTMLImageElement[]) {
  const urls = new Map<number, string>();
  const busy = new Set<number>();
  let closed = false;

  async function draw(index: number) {
    if (urls.has(index) || busy.has(index)) return;
    busy.add(index);
    try {
      const width = Math.min(images[index].parentElement!.clientWidth * window.devicePixelRatio || 1200, 1600);
      const url = await renderPage(pdf, index + 1, width);
      if (closed) return URL.revokeObjectURL(url);
      urls.set(index, url);
      images[index].src = url;
    } catch {
      // დახურვისას ხატვა წყდება; სხვა შემთხვევაში გვერდი შემდეგ გადაფურცვლაზე თავიდან იცდება.
    } finally {
      busy.delete(index);
    }
  }

  return {
    show(current: number) {
      for (const [index, url] of urls) {
        if (Math.abs(index - current) <= KEEP) continue;
        images[index].removeAttribute("src");
        URL.revokeObjectURL(url);
        urls.delete(index);
      }
      for (let index = current - AHEAD; index <= current + AHEAD; index++) {
        if (index >= 0 && index < images.length) void draw(index);
      }
    },
    close() {
      closed = true;
      urls.forEach((url) => URL.revokeObjectURL(url));
      urls.clear();
    },
  };
}
