"use client";

import { useCreateMyMaterial } from "@/api/materials/my-create";
import { useUpdateMyMaterial } from "@/api/materials/my-update";
import type { AdminMaterial } from "@/api/materials/types";
import { MaterialForm } from "@/components/admin/materials/MaterialForm";
import { canEdit } from "./canEdit";

export function MyMaterialForm({ item, defaultYear }: { item?: AdminMaterial; defaultYear: number }) {
  const create = useCreateMyMaterial();
  const update = useUpdateMyMaterial(item?.publicId ?? "");
  return (
    <MaterialForm
      item={item}
      defaultYear={defaultYear}
      save={item ? update : create}
      listPath="/panel"
      readOnly={item && !canEdit(item.status)}
    />
  );
}
