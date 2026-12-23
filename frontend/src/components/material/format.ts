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

export function materialMeta(material: Material) {
  const authors = material.authors.map((a) => `${a.firstName} ${a.lastName}`).join(", ");
  return [authors, formatDate(material.publishedAt)].filter(Boolean).join(" · ");
}

export function materialHref(material: Material) {
  return `/m/${material.publicId}`;
}
