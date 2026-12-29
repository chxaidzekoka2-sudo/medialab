"use client";

import { useReadMutation } from "../useReadMutation";
import { readNotification } from "./readNotification";

export function useReadNotification() {
  return useReadMutation(readNotification);
}
