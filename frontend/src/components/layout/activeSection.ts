"use client";

import { useEffect, useSyncExternalStore } from "react";
import type { SectionCode } from "@/api/materials/types";

// მასალის მისამართში (/m/...) განყოფილება არ ჩანს, ამიტომ გვერდი თვითონ ატყობინებს მენიუს.
let current: SectionCode | null = null;
const listeners = new Set<() => void>();

function set(code: SectionCode | null) {
  current = code;
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

export function useActiveSection() {
  return useSyncExternalStore(subscribe, () => current, () => null);
}

export function ActiveSection({ code }: { code: SectionCode }) {
  useEffect(() => {
    set(code);
    return () => set(null);
  }, [code]);
  return null;
}
