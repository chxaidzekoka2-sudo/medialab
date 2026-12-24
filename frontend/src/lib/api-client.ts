import type { z } from "zod";

// ერთადერთი ადგილი, საიდანაც ბექს მივმართავთ. შეცდომის ტექსტებიც აქაა.
export const apiErrors = {
  network: "სერვერთან დაკავშირება ვერ მოხერხდა",
  response: "სერვერმა შეცდომა დააბრუნა",
  format: "სერვერის პასუხი მოულოდნელია",
  notFound: "ვერ მოიძებნა",
  unauthorized: "შესვლა საჭიროა",
  invalid: "შეყვანილი მონაცემი არასწორია",
  conflict: "ჩანაწერი ამასობაში შეიცვალა",
  incomplete: "სავალდებულო ველი ცარიელია",
  tooLarge: "ფაილი ზღვარზე დიდია",
  unsupported: "ფაილის ფორმატი დაუშვებელია",
  tooSmall: "სურათი ზომით პატარაა",
  damaged: "ფაილი დაზიანებულია ან პაროლით არის დაცული",
  emailDomain: "რეგისტრაცია შესაძლებელია მხოლოდ სეუ-ს მეილით",
  invalidToken: "ბმული არასწორია ან ვადა გაუვიდა",
  notConfirmed: "მეილი არ არის დადასტურებული",
  emailTaken: "ეს მეილი უკვე რეგისტრირებულია",
  lastAdmin: "ბოლო ადმინისტრატორის გაუქმება შეუძლებელია",
  tooMany: "ძალიან ბევრი ცდა, სცადეთ 15 წუთში",
  forbidden: "ამ მოქმედების უფლება არ გაქვთ",
} as const;

async function serverRequest(): Promise<{ base: string; headers: HeadersInit }> {
  // სერვერზე (SSR) საჭიროა სრული მისამართი და მომხმარებლის cookie.
  const { cookies } = await import("next/headers");
  return {
    base: `${process.env.BACKEND_URL}/api`,
    headers: { cookie: (await cookies()).toString() },
  };
}

export async function apiGet<T>(path: string, schema: z.ZodType<T>): Promise<T> {
  const { base, headers } =
    typeof window === "undefined" ? await serverRequest() : { base: "/api", headers: {} };

  const response = await fetch(`${base}${path}`, { headers, cache: "no-store" }).catch(() => {
    throw new Error(apiErrors.network);
  });
  if (response.status === 401) throw new Error(apiErrors.unauthorized);
  if (response.status === 404) throw new Error(apiErrors.notFound);
  if (!response.ok) throw new Error(apiErrors.response);

  const parsed = schema.safeParse(await response.json());
  if (!parsed.success) throw new Error(apiErrors.format);
  return parsed.data;
}

const csrfCookie = () => document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1];

// ცვლილების მოთხოვნა: მხოლოდ ბრაუზერიდან, CSRF ნიშნით.
async function send(method: "POST" | "PUT" | "DELETE", path: string, body: BodyInit | undefined, contentType?: string): Promise<Response> {
  const offline = () => {
    throw new Error(apiErrors.network);
  };
  if (!csrfCookie()) await fetch("/api/auth/csrf", { cache: "no-store" }).catch(offline);

  const headers: Record<string, string> = { "x-xsrf-token": decodeURIComponent(csrfCookie() ?? "") };
  if (contentType) headers["content-type"] = contentType;
  return fetch(`/api${path}`, { method, headers, body }).catch(offline);
}

const statusErrors: Record<number, string> = {
  400: apiErrors.invalid,
  401: apiErrors.unauthorized,
  403: apiErrors.forbidden,
  409: apiErrors.conflict,
  422: apiErrors.incomplete,
};

// ბექის კოდები, რომელთაც საკუთარი ტექსტი აქვთ.
const codeErrors: Record<string, string> = {
  EMAIL_DOMAIN: apiErrors.emailDomain,
  INVALID_TOKEN: apiErrors.invalidToken,
  EMAIL_NOT_CONFIRMED: apiErrors.notConfirmed,
  EMAIL_TAKEN: apiErrors.emailTaken,
  LAST_ADMIN: apiErrors.lastAdmin,
  TOO_MANY: apiErrors.tooMany,
};

async function sendError(response: Response): Promise<Error> {
  const body = (await response.json().catch(() => null)) as { code?: string } | null;
  return new Error(codeErrors[body?.code ?? ""] ?? statusErrors[response.status] ?? apiErrors.response);
}

export async function apiSend(method: "POST" | "PUT" | "DELETE", path: string, body?: unknown): Promise<Response> {
  const response = await send(method, path, body === undefined ? undefined : JSON.stringify(body), "application/json");
  if (!response.ok) throw await sendError(response);
  return response;
}

const uploadErrors: Record<number, string> = {
  401: apiErrors.unauthorized,
  413: apiErrors.tooLarge,
  415: apiErrors.unsupported,
};

export async function apiUpload<T>(path: string, form: FormData, schema: z.ZodType<T>): Promise<T> {
  const response = await send("POST", path, form);
  if (response.status === 422) {
    const { code } = (await response.json()) as { code?: string };
    throw new Error(code === "IMAGE_TOO_SMALL" ? apiErrors.tooSmall : apiErrors.damaged);
  }
  if (!response.ok) throw new Error(uploadErrors[response.status] ?? apiErrors.response);

  const parsed = schema.safeParse(await response.json());
  if (!parsed.success) throw new Error(apiErrors.format);
  return parsed.data;
}
