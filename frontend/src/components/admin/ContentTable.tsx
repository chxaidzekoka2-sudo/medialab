import { useTranslations } from "next-intl";
import type { ReactNode } from "react";
import type { MaterialStatus } from "@/api/materials/types";
import { formatDate } from "@/components/material/format";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";
import { Pager } from "./Pager";

type Row = {
  publicId: string;
  title: string;
  status: MaterialStatus;
  publishedAt: string | null;
  note?: string;
  // სტატუსის ქვეშ დასამატებელი.
  state?: ReactNode;
};

type Props<R> = {
  rows: R[];
  editPath: string;
  actions: (row: R) => ReactNode;
  page: number;
  totalPages: number;
  onPage: (page: number) => void;
};

export function ContentTable<R extends Row>({ rows, editPath, actions, page, totalPages, onPage }: Props<R>) {
  const t = useTranslations();

  return (
    <>
      <Table
        rows={rows}
        rowKey={(row) => row.publicId}
        columns={[
          {
            key: "title",
            header: t("table.title"),
            cell: (row) => (
              <>
                <Link href={`${editPath}/${row.publicId}`} className="font-bold text-navy underline">
                  {row.title}
                </Link>
                {row.note && <p className="text-meta text-muted">{row.note}</p>}
                {/* ტელეფონზე სტატუსი და ღილაკი სათაურის ქვეშაა, რომ ეკრანზე დაეტიოს. */}
                <div className="mt-2 flex flex-col items-start gap-2 sm:hidden">
                  <div className="text-meta text-muted">
                    {t(`admin.status.${row.status}`)}
                    {row.state}
                  </div>
                  {actions(row)}
                </div>
              </>
            ),
          },
          {
            key: "status",
            header: t("admin.actions.status"),
            wideOnly: true,
            cell: (row) => (
              <>
                {t(`admin.status.${row.status}`)}
                {row.state}
              </>
            ),
          },
          {
            key: "date",
            header: t("table.date"),
            wideOnly: true,
            cell: (row) => (row.publishedAt ? formatDate(row.publishedAt) : "—"),
          },
          { key: "actions", header: "", wideOnly: true, cell: actions },
        ]}
      />
      <Pager page={page} totalPages={totalPages} onPage={onPage} />
    </>
  );
}
