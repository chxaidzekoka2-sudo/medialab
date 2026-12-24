import { z } from "zod";

export const roles = ["UPLOADER", "EDITOR", "ADMIN"] as const;
export const roleStates = ["UNCONFIRMED", "REQUESTED", "ACTIVE", "REJECTED", "REVOKED"] as const;

export const meSchema = z.object({
  firstName: z.string(),
  lastName: z.string(),
  email: z.string(),
  role: z.enum(roles),
  state: z.enum(roleStates),
  profileCode: z.string(),
});

const email = z.string().trim().min(1).max(200);
const newPassword = z.string().min(8).max(72);

export const loginSchema = z.object({ email, password: z.string().min(1).max(72) });
export const registerSchema = z.object({
  firstName: z.string().trim().min(1).max(100),
  lastName: z.string().trim().min(1).max(100),
  email,
  password: newPassword,
  role: z.enum(roles),
  acceptRules: z.literal(true),
});
export const forgotSchema = z.object({ email });
export const confirmSchema = z.object({ token: z.string().min(1).max(100), password: z.string().min(1).max(72) });
export const resetSchema = z.object({ token: z.string().min(1).max(100), password: newPassword });

export type Me = z.infer<typeof meSchema>;

// Google-ის ღილაკი მხოლოდ მაშინ ჩანს, როცა სერვერზე გასაღებია (TD-2.7).
export const loginOptionsSchema = z.object({ google: z.boolean() });
export const googlePendingSchema = z.object({ email: z.string(), firstName: z.string().nullable(), lastName: z.string().nullable() });
export const googleCompleteSchema = z.object({
  firstName: z.string().trim().min(1).max(100),
  lastName: z.string().trim().min(1).max(100),
  role: z.enum(roles),
  acceptRules: z.literal(true),
});
export type GooglePending = z.infer<typeof googlePendingSchema>;
export type GoogleCompleteInput = z.infer<typeof googleCompleteSchema>;
export type Role = Me["role"];
export type LoginInput = z.infer<typeof loginSchema>;
export type RegisterInput = z.infer<typeof registerSchema>;
export type ForgotInput = z.infer<typeof forgotSchema>;
export type TokenPasswordInput = z.infer<typeof confirmSchema>;
