"use client";

import { useQuery } from "@tanstack/react-query";
import { defaultSections } from "../types";
import { getSections } from "./getSections";

export function useSections() {
  const { data } = useQuery({ queryKey: ["sections"], queryFn: getSections });
  return data ?? defaultSections;
}
