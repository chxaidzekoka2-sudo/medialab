import { apiGet } from "@/lib/api-client";
import { userPageSchema, type UserPage } from "../types";

export function getUsers(page = 0): Promise<UserPage> {
  return apiGet(`/admin/users?page=${page}`, userPageSchema);
}
