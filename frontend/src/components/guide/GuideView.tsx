import { getTranslations } from "next-intl/server";
import type { Role } from "@/api/auth/types";
import { guideRoles, type GuidePart } from "./guideParts";
import { GuideTopicView } from "./GuideTopicView";

export async function GuideView({ role }: { role: Role }) {
  const t = await getTranslations("guide");
  const parts = guideRoles(role).map((code) => ({ code, part: t.raw(`parts.${code}`) as GuidePart }));

  return (
    <div className="flex max-w-3xl flex-col gap-12">
      <nav aria-label={t("contents")} className="flex flex-col gap-4 rounded-base bg-surface p-6 text-body text-ink">
        {parts.map(({ code, part }) => (
          <div key={code}>
            <p className="font-bold">{part.title}</p>
            <ul>
              {part.topics.map((topic, index) => (
                <li key={topic.title}>
                  <a href={`#${code}-${index}`} className="text-navy underline">
                    {topic.title}
                  </a>
                </li>
              ))}
            </ul>
          </div>
        ))}
      </nav>
      {parts.map(({ code, part }) => (
        <section key={code} className="flex flex-col gap-8 border-t border-line pt-8">
          <h2 className="font-heading text-section text-navy">{part.title}</h2>
          {part.topics.map((topic, index) => (
            <GuideTopicView key={topic.title} id={`${code}-${index}`} topic={topic} />
          ))}
        </section>
      ))}
    </div>
  );
}
