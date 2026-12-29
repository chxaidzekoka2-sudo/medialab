"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { updateSections } from "./updateSections";

// განყოფილების სახელი მასალების ყველა სიაშიც ჩანს, ამიტომ ყველაფერი ახლდება.
export function useUpdateSections() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: updateSections, onSuccess: () => queryClient.invalidateQueries() });
}
