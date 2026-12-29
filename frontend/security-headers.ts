const isDev = process.env.NODE_ENV === "development";

// CSP: ბრაუზერი მხოლოდ ამ მისამართებიდან ჩატვირთავს კოდს, სურათსა და ფლეერს.
const csp = [
  "default-src 'self'",
  // unsafe-inline: Next.js წინასწარ აგებულ გვერდში მონაცემს ასეთი სკრიპტით აწვდის.
  // wasm-unsafe-eval: ჟურნალის გვერდების ხატვა (pdf.js). w.soundcloud.com: აუდიოს ფლეერი.
  `script-src 'self' 'unsafe-inline' 'wasm-unsafe-eval' https://w.soundcloud.com${isDev ? " 'unsafe-eval'" : ""}`,
  "style-src 'self' 'unsafe-inline'",
  // https: ყდა და ფოტო გარე ბმულითაც შეიძლება დაემატოს.
  "img-src 'self' data: blob: https:",
  "font-src 'self' data:",
  "frame-src https://www.youtube-nocookie.com https://w.soundcloud.com",
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join("; ");

export const securityHeaders = [
  { key: "Content-Security-Policy", value: csp },
  { key: "X-Content-Type-Options", value: "nosniff" },
  { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
];
