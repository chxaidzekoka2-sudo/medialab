import Image from "next/image";
import type { SectionCode } from "@/api/materials/types";
import { SectionIcon } from "@/components/material/SectionIcon";

type Props = { code: SectionCode; logoUrl: string | null; size: "large" | "small" };

// ატვირთული ლოგო (SVG ან PNG) ან, სანამ ლოგო არ არის, განყოფილების ხატულა.
export function SectionLogo({ code, logoUrl, size }: Props) {
  const box = size === "large" ? "size-18" : "size-12";
  if (logoUrl) {
    return (
      <span className={`relative ${box} shrink-0`}>
        <Image src={logoUrl} alt="" fill unoptimized className="object-contain" />
      </span>
    );
  }
  return (
    <span className={`flex ${box} shrink-0 items-center justify-center rounded-base bg-indigo text-sky dark:bg-deep`}>
      <SectionIcon code={code} />
    </span>
  );
}
