import type { MaterialStatus } from "@/api/materials/types";

// გაგზავნილს და გამოქვეყნებულს დამმატებელი ვეღარ ცვლის; ბექიც ამოწმებს.
export function canEdit(status: MaterialStatus) {
  return status === "DRAFT" || status === "RETURNED";
}
