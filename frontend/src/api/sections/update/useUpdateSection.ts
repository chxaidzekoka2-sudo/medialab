"use client";

import { useMutation } from "@tanstack/react-query";
import type { SectionCode } from "@/api/materials/types";
import type { SectionInput } from "../types";
import { updateSection } from "./updateSection";

export function useUpdateSection(code: SectionCode) {
  return useMutation({ mutationFn: (input: SectionInput) => updateSection(code, input) });
}
