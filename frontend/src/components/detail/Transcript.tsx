import { useTranslations } from "next-intl";

// ტექსტის ყოველი ხაზი ცალკე აბზაცია; „ვინ:“ მუქად ჩანს.
export function Transcript({ text }: { text: string | null }) {
  const t = useTranslations("audio");

  return (
    <section className="border-t border-line pt-6">
      <h2 className="font-heading text-card text-navy">{t("transcript")}</h2>
      {text ? (
        text.split("\n").filter(Boolean).map((line, index) => {
          const speaker = line.match(/^[^:]{1,30}:/)?.[0];
          return (
            <p key={index} className="mt-4 text-body text-ink">
              {speaker && <strong>{speaker}</strong>}
              {line.slice(speaker?.length ?? 0)}
            </p>
          );
        })
      ) : (
        <p className="mt-4 text-body text-muted">{t("noTranscript")}</p>
      )}
    </section>
  );
}
