import type { ReactNode } from "react";
import { Link } from "@/i18n/navigation";
import { Cover } from "./Cover";

type Props = {
  href: string;
  image?: string | null;
  badge?: { icon: ReactNode; text: string };
  eyebrow: string;
  title: string;
  meta: string;
};

// PUB-001, „ადრე გამოქვეყნებული“.
export function Card({ href, image, badge, eyebrow, title, meta }: Props) {
  return (
    <Link href={href} className="group block focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-navy">
      <Cover image={image} badge={badge} sizes="(min-width: 1024px) 394px, 100vw" />
      <p className="mt-4 text-eyebrow font-bold text-indigo">{eyebrow}</p>
      <h3 className="mt-2 font-heading text-card text-navy group-hover:underline">{title}</h3>
      <p className="mt-3 text-meta text-muted">{meta}</p>
    </Link>
  );
}
