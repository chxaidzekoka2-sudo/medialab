"use client";

import { useCreateMaterial } from "@/api/materials/create";
import type { AdminMaterial } from "@/api/materials/types";
import { useUpdateMaterial } from "@/api/materials/update";
import { MaterialForm } from "./MaterialForm";

export function AdminMaterialForm({ item, defaultYear }: { item?: AdminMaterial; defaultYear: number }) {
  const create = useCreateMaterial();
  const update = useUpdateMaterial(item?.publicId ?? "");
  return <MaterialForm item={item} defaultYear={defaultYear} save={item ? update : create} listPath="/admin/materials" />;
}
