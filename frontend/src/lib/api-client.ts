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
export async function apiSend(method: "POST" | "PUT", path: string, body?: unknown): Promise<Response> {
  const offline = () => {
    throw new Error(apiErrors.network);
  };
  if (!csrfCookie()) await fetch("/api/auth/csrf", { cache: "no-store" }).catch(offline);

  const response = await fetch(`/api${path}`, {
    method,
    headers: { "content-type": "application/json", "x-xsrf-token": decodeURIComponent(csrfCookie() ?? "") },
    body: body === undefined ? undefined : JSON.stringify(body),
  }).catch(offline);
  if (response.status === 401) throw new Error(apiErrors.unauthorized);
  if (response.status === 400) throw new Error(apiErrors.invalid);
  if (response.status === 409) throw new Error(apiErrors.conflict);
  if (response.status === 422) throw new Error(apiErrors.incomplete);
  if (!response.ok) throw new Error(apiErrors.response);
  return response;
}
