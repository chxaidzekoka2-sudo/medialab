"use client";

import { useMutation } from "@tanstack/react-query";
import type { InfoPageCode, InfoPageInput } from "../types";
import { updateInfoPage } from "./updateInfoPage";

export function useUpdateInfoPage(code: InfoPageCode) {
  return useMutation({ mutationFn: (input: InfoPageInput) => updateInfoPage(code, input) });
}
