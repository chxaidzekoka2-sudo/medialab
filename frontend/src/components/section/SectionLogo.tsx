import Image from "next/image";
import type { SiteSection } from "@/api/sections/types";
import { SectionIcon } from "@/components/material/SectionIcon";

// ატვირთული ლოგო; სანამ არ არის, დროებით ხატულაა.
export function SectionLogo({ code, logoUrl }: Pick<SiteSection, "code" | "logoUrl">) {
  if (logoUrl) return <Image src={logoUrl} alt="" width={72} height={72} unoptimized className="size-18 shrink-0 object-contain" />;
  return (
    <span className="flex size-18 shrink-0 items-center justify-center rounded-base bg-indigo text-sky">
      <SectionIcon code={code} />
    </span>
  );
}
