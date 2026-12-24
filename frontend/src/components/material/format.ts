import type { Material } from "@/api/materials/types";

const dateFormat = new Intl.DateTimeFormat("en-GB", {
  timeZone: "Asia/Tbilisi",
  day: "2-digit",
  month: "2-digit",
  year: "numeric",
});

const dateTimeFormat = new Intl.DateTimeFormat("en-GB", {
  timeZone: "Asia/Tbilisi",
  day: "2-digit",
  month: "2-digit",
  year: "numeric",
  hour: "2-digit",
  minute: "2-digit",
  hourCycle: "h23",
});

// „24.12.2026 17:05“ (ისტორია, შეტყობინებები).
export function formatDateTime(iso: string) {
  return dateTimeFormat.format(new Date(iso)).replaceAll("/", ".").replace(",", "");
}

export function formatDate(iso: string) {
  return dateFormat.format(new Date(iso)).replaceAll("/", ".");
}

// „12 დეკემბერი 2026“. მხოლოდ სერვერზე გამოიყენება.
export function formatLongDate(iso: string, locale: string) {
  return new Intl.DateTimeFormat(locale === "ge" ? "ka-GE" : "en-GB", {
    timeZone: "Asia/Tbilisi",
    day: "numeric",
    month: "long",
    year: "numeric",
  }).format(new Date(iso));
}

export function formatDuration(seconds: number) {
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, "0")}`;
}

// სიებსა და ბარათებში ხელმძღვანელი არ ჩანს (PUB-001, PUB-005).
export function listAuthors(material: Material) {
  return material.authors
    .filter((a) => !a.supervisor)
    .map((a) => `${a.firstName} ${a.lastName}`)
    .join(", ");
}

export function materialMeta(material: Material) {
  return [listAuthors(material), formatDate(material.publishedAt)].filter(Boolean).join(" · ");
}

export function materialHref(material: Pick<Material, "publicId">) {
  return `/m/${material.publicId}`;
}
