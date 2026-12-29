import type { MaterialChange, MaterialStatus } from "@/api/materials/types";

type Item = { status: MaterialStatus; change: MaterialChange };

// მოხსნის ან წაშლის მოთხოვნა გადაწყვეტილებას ელოდება.
export function removalPending({ change }: Item) {
  return change.removal !== null && change.removalComment === null;
}

// ამ სამ წესს ბექიც ამოწმებს.
export function canEdit(item: Item) {
  if (removalPending(item)) return false;
  if (item.status === "PUBLISHED") return item.change.editStatus !== "PENDING";
  return item.status === "DRAFT" || item.status === "RETURNED";
}

// გამოქვეყნებულისას იგზავნება შენახული შესწორება.
export function canSubmit(item: Item) {
  const { editStatus } = item.change;
  return canEdit(item) && (item.status !== "PUBLISHED" || editStatus === "DRAFT" || editStatus === "RETURNED");
}

export function canRequestRemoval(item: Item) {
  return !removalPending(item) && item.status !== "PENDING" && item.change.editStatus !== "PENDING";
}
