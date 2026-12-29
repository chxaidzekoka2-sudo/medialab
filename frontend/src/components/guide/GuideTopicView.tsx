import type { GuideTopic } from "./guideParts";

export function GuideTopicView({ id, topic }: { id: string; topic: GuideTopic }) {
  return (
    <section id={id} className="flex scroll-mt-8 flex-col gap-3 text-body text-ink">
      <h3 className="font-heading text-card text-navy">{topic.title}</h3>
      {topic.steps.length > 0 && (
        <ol className="flex list-decimal flex-col gap-2 pl-6">
          {topic.steps.map((step) => (
            <li key={step}>{step}</li>
          ))}
        </ol>
      )}
      {topic.notes.length > 0 && (
        <ul className="flex list-disc flex-col gap-2 pl-6">
          {topic.notes.map((note) => (
            <li key={note}>{note}</li>
          ))}
        </ul>
      )}
    </section>
  );
}
