"use client";

import { useTranslations } from "next-intl";
import { useMaterials } from "@/api/materials/list";
import { HOME_PAGE_SIZE } from "@/api/materials/list/getMaterials";
import type { MaterialPage } from "@/api/materials/types";
import type { SiteSection } from "@/api/sections/types";
import { materialHref, materialMeta } from "@/components/material/format";
import { SectionIcon } from "@/components/material/SectionIcon";
import { useMaterialText } from "@/components/material/useMaterialText";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { StateMessage } from "@/components/ui/StateMessage";
import { Featured } from "./Featured";
import { SectionsBand } from "./SectionsBand";
import { SideList } from "./SideList";

type Props = { firstPage: MaterialPage; sections: SiteSection[] };

export function HomeFeed({ firstPage, sections }: Props) {
  const t = useTranslations();
  const text = useMaterialText();
  const { data, hasNextPage, fetchNextPage, isFetchingNextPage, isError } = useMaterials({ size: HOME_PAGE_SIZE }, firstPage);

  // გვერდებს შორის ახალი მასალა თუ გამოქვეყნდა, ერთი და იგივე ორჯერ არ გამოჩნდეს.
  const all = [...new Map(data.pages.flatMap((p) => p.items).map((m) => [m.publicId, m])).values()];
  const [featured, ...rest] = all;
  const side = rest.slice(0, 4);
  const earlier = rest.slice(4);
  // სანამ კიდევ არის ჩასატვირთი, ბადეში მხოლოდ სრული რიგები ჩანს.
  const visible = hasNextPage ? earlier.slice(0, earlier.length - (earlier.length % 3)) : earlier;

  return (
    <>
      <div className="mx-auto max-w-360 px-4 pb-16 lg:px-20">
        {featured ? (
          <div className="grid gap-12 lg:grid-cols-[742fr_490fr]">
            <Featured material={featured} />
            <SideList materials={side} />
          </div>
        ) : (
          <StateMessage state="empty" text={t("states.empty")} />
        )}
      </div>

      <SectionsBand sections={sections} />

      {earlier.length > 0 && (
        <section className="mx-auto max-w-360 px-4 py-16 lg:px-20">
          <h2 className="border-b border-line pb-5 font-heading text-card text-navy lg:text-section">
            {t("home.earlierTitle")}
          </h2>
          <ul className="mt-8 grid gap-x-12 gap-y-14 sm:grid-cols-2 lg:grid-cols-3">
            {visible.map((m) => {
              const badge = text.badge(m);
              return (
                <li key={m.publicId}>
                  <Card
                    href={materialHref(m)}
                    image={m.coverUrl}
                    badge={badge ? { icon: <SectionIcon code={m.section.code} fontSize="inherit" />, text: badge } : undefined}
                    eyebrow={text.eyebrow(m)}
                    title={m.title}
                    meta={materialMeta(m)}
                  />
                </li>
              );
            })}
          </ul>
          {isError && (
            <div className="mt-8">
              <StateMessage state="error" text={t("states.error")} />
            </div>
          )}
          {hasNextPage && (
            <div className="mt-12 flex justify-center">
              <Button onClick={() => fetchNextPage()} disabled={isFetchingNextPage}>
                {isFetchingNextPage ? t("states.loading") : t("home.showMore")}
              </Button>
            </div>
          )}
        </section>
      )}
    </>
  );
}
