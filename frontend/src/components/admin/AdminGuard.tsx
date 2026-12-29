import type { ReactNode } from "react";
import { RoleGuard } from "./RoleGuard";

export function AdminGuard({ children }: { children: ReactNode }) {
  return <RoleGuard roles={["ADMIN"]}>{children}</RoleGuard>;
}
