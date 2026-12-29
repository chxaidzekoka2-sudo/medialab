import { getTranslations } from "next-intl/server";
import { getDocuments } from "@/api/documents/list";
import { documentKinds } from "@/api/documents/types";

// ატვირთული დოკუმენტების ბმულები. თუ არაფერია ატვირთული ან ვერ ჩაიტვირთა, არაფერი ჩანს.
export async function DocumentLinks() {
  const t = await getTranslations("documents");
  const documents = await getDocuments().catch(() => []);
  if (documents.length === 0) return null;

  return (
    <ul aria-label={t("label")} className="flex flex-col gap-2 sm:flex-row sm:flex-wrap sm:gap-x-8">
      {documentKinds.map((kind) => {
        const document = documents.find((item) => item.kind === kind);
        return (
          document && (
            <li key={kind}>
              <a href={document.url} target="_blank" rel="noopener" className="text-meta text-navy underline">
                {t(`kinds.${kind}`)} (PDF)
              </a>
            </li>
          )
        );
      })}
    </ul>
  );
}
