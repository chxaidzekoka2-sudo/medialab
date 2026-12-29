import { useTranslations } from "next-intl";
import { ShareLink } from "./ShareLink";

type Author = { firstName: string; lastName: string; role: string };

type Props = { authors: Author[]; shareable?: boolean; shareLabel?: "copy" | "share"; authorsClassName?: string; shareClassName?: string };

export function AuthorsAndShare({ authors, shareable = true, shareLabel = "copy", authorsClassName, shareClassName }: Props) {
  const t = useTranslations("detail");

  return (
    <>
      <section className={authorsClassName}>
        <h2 className="font-heading text-card text-navy">{t("authors")}</h2>
        <ul className="divide-y divide-line">
          {authors.map((author, index) => (
            <li key={index} className="py-3">
              <p className="text-body font-bold text-ink">{author.firstName} {author.lastName}</p>
              <p className="text-meta text-muted">{author.role}</p>
            </li>
          ))}
        </ul>
      </section>
      {shareable && (
        <section className={shareClassName}>
          {/* ღილაკს თუ თვითონ „გაზიარება“ ჰქვია, იგივე სათაური ზედმეტია. */}
          {shareLabel === "copy" && <h2 className="mb-3 font-heading text-card text-navy">{t("share")}</h2>}
          <ShareLink label={shareLabel} />
        </section>
      )}
    </>
  );
}
