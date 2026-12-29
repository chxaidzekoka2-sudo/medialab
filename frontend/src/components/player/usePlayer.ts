"use client";

import { useSyncExternalStore } from "react";
import { playerStore } from "./playerStore";

export function usePlayer() {
  return useSyncExternalStore(playerStore.subscribe, playerStore.get, playerStore.getServer);
}
