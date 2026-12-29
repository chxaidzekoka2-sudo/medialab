"use client";

import { useReadMutation } from "../useReadMutation";
import { readAllNotifications } from "./readAllNotifications";

export function useReadAllNotifications() {
  return useReadMutation(readAllNotifications);
}
