import { useTranslations } from "next-intl";
import { authorKinds, maxCourse, type FormAuthor } from "@/api/materials/types";
import { SelectField } from "@/components/ui/SelectField";
import { TextField } from "@/components/ui/TextField";

export type AuthorDetails = Pick<FormAuthor, "kind" | "program" | "course">;

type Props = { row: Partial<AuthorDetails>; onChange: (patch: Partial<AuthorDetails>) => void };

const courses = Array.from({ length: maxCourse }, (_, index) => String(index + 1));

// ვინ არის ავტორი. პროგრამა და კურსი მხოლოდ სტუდენტს აქვს. საიტზე არაფერი აქედან არ ჩანს.
export function AuthorDetailFields({ row, onChange }: Props) {
  const t = useTranslations("admin.author");
  const none = { value: "", label: t("none") };

  return (
    <div className="flex flex-col gap-1 sm:col-span-4">
      <div className="grid gap-3 sm:grid-cols-3">
        <SelectField
          label={t("kind")}
          value={row.kind ?? ""}
          onChange={(e) => onChange({ kind: authorKinds.find((kind) => kind === e.target.value) ?? null })}
          options={[none, ...authorKinds.map((kind) => ({ value: kind, label: t(`kinds.${kind}`) }))]}
        />
        {row.kind === "STUDENT" && (
          <>
            <TextField label={t("program")} value={row.program ?? ""} onChange={(e) => onChange({ program: e.target.value })} maxLength={200} />
            <SelectField
              label={t("course")}
              value={row.course ?? ""}
              onChange={(e) => onChange({ course: Number(e.target.value) || null })}
              options={[none, ...courses.map((course) => ({ value: course, label: course }))]}
            />
          </>
        )}
      </div>
      <p className="text-meta text-muted">{t("hidden")}</p>
    </div>
  );
}
