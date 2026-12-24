"use client";

import { useTranslations } from "next-intl";
import { useDocuments } from "@/api/documents/list";
import { documentCodes, type SiteDocument } from "@/api/documents/types";
import { StateMessage } from "@/components/ui/StateMessage";
import { DocumentRow } from "./DocumentRow";

export function DocumentsManager({ initial }: { initial: SiteDocument[] }) {
  const states = useTranslations("states");
  const { data, isError } = useDocuments(initial);

  if (isError) return <StateMessage state="error" text={states("error")} />;

  return (
    <ul className="flex flex-col gap-4">
      {documentCodes.map((code) => (
        <DocumentRow key={code} code={code} document={data.find((d) => d.code === code)} />
      ))}
    </ul>
  );
}
