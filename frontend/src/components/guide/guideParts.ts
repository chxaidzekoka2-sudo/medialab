import { roles, type Role } from "@/api/auth/types";

export type GuideTopic = { title: string; steps: string[]; notes: string[] };
export type GuidePart = { title: string; topics: GuideTopic[] };

// ყველა როლი წინას საქმესაც აკეთებს: რედაქტორი მასალასაც ამატებს, ადმინი კი ყველაფერს.
export function guideRoles(role: Role): Role[] {
  return roles.slice(0, roles.indexOf(role) + 1);
}
