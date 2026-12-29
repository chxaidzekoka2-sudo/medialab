import { useTranslations } from "next-intl";
import type { AdminMaterial } from "@/api/materials/types";

// შენიშვნები და მიზეზები: მასალაზე, შესწორებასა და მოხსნის ან წაშლის მოთხოვნაზე.
export function DecisionNote({ item }: { item: AdminMaterial }) {
  const t = useTranslations("panel.note");
  const { editStatus, editComment, removal, removalComment } = item.change;
  const notes: { title: string; text: string }[] = [];

  if (item.decisionComment && (item.status === "RETURNED" || item.status === "REJECTED")) {
    notes.push({ title: t(item.status), text: item.decisionComment });
  }
  if (editComment && (editStatus === "RETURNED" || editStatus === "REJECTED")) {
    notes.push({ title: t(`EDIT_${editStatus}`), text: editComment });
  }
  if (removal && removalComment) notes.push({ title: t(removal), text: removalComment });

  return notes.map((note) => (
    <div key={note.title} className="max-w-3xl rounded-base bg-surface p-4 text-body text-ink">
      <p className="font-bold">{note.title}</p>
      <p className="break-words whitespace-pre-line">{note.text}</p>
    </div>
  ));
}
