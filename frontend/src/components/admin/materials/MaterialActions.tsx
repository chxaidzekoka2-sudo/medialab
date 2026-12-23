"use client";

import { useDeactivateMaterial } from "@/api/materials/deactivate";
import { usePublishMaterial } from "@/api/materials/publish";
import type { MaterialStatus } from "@/api/materials/types";
import { StatusActions } from "@/components/admin/StatusActions";

export function MaterialActions(props: { publicId: string; title: string; status: MaterialStatus }) {
  return <StatusActions {...props} publish={usePublishMaterial()} deactivate={useDeactivateMaterial()} />;
}
