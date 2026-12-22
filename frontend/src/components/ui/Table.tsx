import type { ReactNode } from "react";

type Column<Row> = { key: string; header: string; cell: (row: Row) => ReactNode };

type Props<Row> = { columns: Column<Row>[]; rows: Row[]; rowKey: (row: Row) => string };

// PUB-005, სია. ვიწრო ეკრანზე ცხრილი გვერდზე იძვრება.
export function Table<Row>({ columns, rows, rowKey }: Props<Row>) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full text-left">
        <thead>
          <tr className="border-b border-navy">
            {columns.map((column) => (
              <th key={column.key} scope="col" className="px-3 py-3 text-meta font-normal text-muted">
                {column.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={rowKey(row)} className="border-b border-line">
              {columns.map((column) => (
                <td key={column.key} className="px-3 py-5 text-body text-ink">
                  {column.cell(row)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
