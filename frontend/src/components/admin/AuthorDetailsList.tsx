import { useTranslations } from "next-intl";
import type { FormAuthor } from "@/api/materials/types";

// ავტორების მონაცემები, რომლებიც მხოლოდ პანელში ჩანს. თუ არაფერია შევსებული, ბლოკი არ ჩანს.
export function AuthorDetailsList({ authors }: { authors: FormAuthor[] }) {
  const t = useTranslations("admin.author");
  const rows = authors.filter((author) => author.kind || author.email);
  if (rows.length === 0) return null;

  return (
    <section className="text-body text-ink">
      <h2 className="font-bold">{t("title")}</h2>
      <ul>
        {rows.map((author, index) => (
          <li key={index} className="break-words">
            {[
              `${author.firstName} ${author.lastName}`,
              author.kind && t(`kinds.${author.kind}`),
              author.program,
              author.course && t("courseNumber", { number: author.course }),
              author.email && t("linked", { email: author.email }),
            ]
              .filter(Boolean)
              .join(" · ")}
          </li>
        ))}
      </ul>
    </section>
  );
}
