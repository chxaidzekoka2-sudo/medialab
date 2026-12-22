import Image from "next/image";
import Link from "next/link";
import type { ReactNode } from "react";

type Props = {
  href: string;
  image?: string;
  badge?: { icon: ReactNode; text: string };
  eyebrow: string;
  title: string;
  meta: string;
};

// PUB-001, „ადრე გამოქვეყნებული“.
export function Card({ href, image, badge, eyebrow, title, meta }: Props) {
  return (
    <Link href={href} className="group block focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-navy">
      <div className="relative aspect-video overflow-hidden rounded-base bg-surface">
        {image && <Image src={image} alt="" fill sizes="(min-width: 1024px) 394px, 100vw" className="object-cover" />}
        {badge && (
          <span className="absolute bottom-3 left-3 flex items-center gap-1.5 rounded-base bg-navy px-2 py-1 text-eyebrow font-bold text-white">
            {badge.icon}
            {badge.text}
          </span>
        )}
      </div>
      <p className="mt-4 text-eyebrow font-bold text-indigo uppercase">{eyebrow}</p>
      <h3 className="mt-2 font-heading text-card text-navy group-hover:underline">{title}</h3>
      <p className="mt-3 text-meta text-muted">{meta}</p>
    </Link>
  );
}
