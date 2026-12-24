import { useTranslations } from "next-intl";
import type { ReactNode } from "react";
import { Table } from "@/components/ui/Table";
import { Pager } from "./Pager";

type Person = { id: number; firstName: string; lastName: string; email: string };
type Detail<Row> = { key: string; header: string; text: (row: Row) => string };

type Props<Row> = {
  rows: Row[];
  details: Detail<Row>[];
  actions: (row: Row) => ReactNode;
  page: number;
  totalPages: number;
  onPage: (page: number) => void;
};

// მოთხოვნებისა და მომხმარებლების საერთო ცხრილი.
export function PeopleTable<Row extends Person>({ rows, details, actions, page, totalPages, onPage }: Props<Row>) {
  const t = useTranslations("admin.requests");

  return (
    <>
      <Table
        rows={rows}
        rowKey={(row) => String(row.id)}
        columns={[
          {
            key: "name",
            header: t("user"),
            cell: (row) => (
              <>
                <p className="font-bold">
                  {row.firstName} {row.lastName}
                </p>
                <p className="text-meta break-all text-muted">{row.email}</p>
                {/* ტელეფონზე დანარჩენი სახელის ქვეშაა. */}
                <div className="mt-2 flex flex-col items-start gap-2 sm:hidden">
                  <p className="text-meta text-muted">{details.map((detail) => detail.text(row)).join(" · ")}</p>
                  {actions(row)}
                </div>
              </>
            ),
          },
          ...details.map(({ key, header, text }) => ({ key, header, wideOnly: true, cell: text })),
          { key: "actions", header: "", wideOnly: true, cell: actions },
        ]}
      />
      <Pager page={page} totalPages={totalPages} onPage={onPage} />
    </>
  );
}
