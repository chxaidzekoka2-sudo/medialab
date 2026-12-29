import Image from "next/image";
import type { ReactNode } from "react";

type Props = {
  image?: string | null;
  badge?: { icon: ReactNode; text: string };
  sizes: string;
  badgeSide?: "left" | "right";
  preload?: boolean;
  squareOnDesktop?: boolean; // PUB-006
  unpublished?: boolean;
};

// unpublished: Next-ის სურათის დამმუშავებელს სესია არ აქვს და გამოუქვეყნებელ ფაილს ვერ ხედავს.
export function Cover({ image, badge, sizes, badgeSide = "left", preload, squareOnDesktop, unpublished = false }: Props) {
  return (
    <div className={`relative aspect-video overflow-hidden rounded-base bg-surface ${squareOnDesktop ? "lg:aspect-square" : ""}`}>
      {image && <Image src={image} alt="" fill sizes={sizes} preload={preload} unoptimized={unpublished || image.startsWith("https://")} className="object-cover" />}
      {badge && (
        <span
          className={`absolute flex items-center gap-1.5 rounded-base bg-navy px-2 py-1 text-eyebrow font-bold text-white ${
            badgeSide === "left" ? "bottom-3 left-3" : "right-1.5 bottom-1.5"
          }`}
        >
          {badge.icon}
          {badge.text}
        </span>
      )}
    </div>
  );
}
