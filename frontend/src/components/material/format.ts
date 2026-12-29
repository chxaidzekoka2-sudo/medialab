import type { Material } from "@/api/materials/types";

const dateFormat = new Intl.DateTimeFormat("en-GB", {
  timeZone: "Asia/Tbilisi",
  day: "2-digit",
  month: "2-digit",
  year: "numeric",
});

export function formatDate(iso: string) {
  return dateFormat.format(new Date(iso)).replaceAll("/", ".");
}

const timeFormat = new Intl.DateTimeFormat("en-GB", { timeZone: "Asia/Tbilisi", hour: "2-digit", minute: "2-digit" });

export function formatDateTime(iso: string) {
  return `${formatDate(iso)}, ${timeFormat.format(new Date(iso))}`;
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
export function listAuthors(material: Pick<Material, "authors">) {
  return material.authors
    .filter((a) => !a.supervisor)
    .map((a) => `${a.firstName} ${a.lastName}`)
    .join(", ");
}

export function materialMeta(material: Material) {
  return [listAuthors(material), formatDate(material.publishedAt)].filter(Boolean).join(" · ");
}

export function materialHref(material: Material) {
  return `/m/${material.publicId}`;
}
