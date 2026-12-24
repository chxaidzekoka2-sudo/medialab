import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getDocuments } from "@/api/documents/list";
import { documentCodes } from "@/api/documents/types";
import { StateMessage } from "@/components/ui/StateMessage";

export const metadata: Metadata = { robots: { index: false, follow: true } };

// წესები და სარედაქციო პოლიტიკა: ატვირთულის ბმული ან შენიშვნა, რომ ჯერ არ არის.
async function List() {
  await connection();
  const t = await getTranslations("documents");
  const states = await getTranslations("states");
  const documents = await getDocuments().catch(() => null);
  if (!documents) return <StateMessage state="error" text={states("error")} />;

  return (
    <ul className="flex flex-col gap-4">
      {documentCodes.map((code) => {
        const document = documents.find((d) => d.code === code);
        return (
          <li key={code} className="rounded-base bg-surface px-6 py-6">
            {document ? (
              <a href={document.url} className="font-heading text-card text-navy underline">
                {t(code)} (PDF)
              </a>
            ) : (
              <>
                <p className="font-heading text-card text-navy">{t(code)}</p>
                <p className="text-meta text-muted">{t("missing")}</p>
              </>
            )}
          </li>
        );
      })}
    </ul>
  );
}

export default function DocumentsPage() {
  const t = useTranslations();

  return (
    <main className="mx-auto flex max-w-360 flex-col gap-8 px-4 py-12 lg:px-20">
      <h1 className="font-heading text-section text-navy">{t("documents.title")}</h1>
      <Suspense fallback={<StateMessage state="loading" text={t("states.loading")} />}>
        <List />
      </Suspense>
    </main>
  );
}
