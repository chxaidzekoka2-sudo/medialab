import DeleteIcon from '@mui/icons-material/Delete';
import { useTranslations } from "next-intl";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";
import { AuthorDetailFields, type AuthorDetails } from "./AuthorDetailFields";

export type AuthorRow = { key: number; firstName: string; lastName: string; role: string; supervisor?: boolean; email?: string | null } & Partial<AuthorDetails>;

type Props = { rows: AuthorRow[]; onChange: (rows: AuthorRow[]) => void; minRows?: number; forMaterial?: boolean };

export function AuthorFields({ rows, onChange, minRows = 1, forMaterial }: Props) {
  const t = useTranslations("admin.form");
  const set = (key: number, patch: Partial<AuthorRow>) =>
    onChange(rows.map((row) => (row.key === key ? { ...row, ...patch } : row)));

  return (
    <fieldset className="flex flex-col gap-3">
      <legend className="mb-2 font-heading text-card text-navy">{t("authors")}</legend>
      {rows.map((row) => (
        <div key={row.key} className="grid items-end gap-3 sm:grid-cols-[1fr_1fr_1fr_auto]">
          <TextField label={t("firstName")} value={row.firstName} onChange={(e) => set(row.key, { firstName: e.target.value })} />
          <TextField label={t("lastName")} value={row.lastName} onChange={(e) => set(row.key, { lastName: e.target.value })} />
          <TextField label={t("role")} value={row.role} onChange={(e) => set(row.key, { role: e.target.value })} />
          <button
            type="button"
            onClick={() => onChange(rows.filter((r) => r.key !== row.key))}
            disabled={rows.length <= minRows}
            aria-label={t("removeAuthor")}
            className="flex size-12 cursor-pointer items-center justify-center text-navy disabled:cursor-default disabled:opacity-50"
          >
            <DeleteIcon />
          </button>
          {forMaterial && (
            <div className="sm:col-span-4">
              <TextField type="email" label={t("authorEmail")} value={row.email ?? ""} onChange={(e) => set(row.key, { email: e.target.value })} maxLength={200} />
            </div>
          )}
          {forMaterial && <AuthorDetailFields row={row} onChange={(patch) => set(row.key, patch)} />}
          {forMaterial && (
            <label className="flex items-center gap-2 text-meta text-ink sm:col-span-4">
              <input
                type="checkbox"
                checked={row.supervisor ?? false}
                onChange={(e) => set(row.key, { supervisor: e.target.checked })}
                className="size-4 accent-navy"
              />
              {t("supervisor")}
            </label>
          )}
        </div>
      ))}
      <div>
        <Button
          onClick={() => onChange([...rows, { key: Math.max(-1, ...rows.map((r) => r.key)) + 1, firstName: "", lastName: "", role: "" }])}
          disabled={rows.length >= 10}
        >
          {t("addAuthor")}
        </Button>
      </div>
    </fieldset>
  );
}
