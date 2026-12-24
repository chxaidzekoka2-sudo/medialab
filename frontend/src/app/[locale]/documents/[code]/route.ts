import { getDocuments } from "@/api/documents/list";
import { documentCodes } from "@/api/documents/types";

// მუდმივი ბმული (საიტის ქვედა ნაწილი, რეგისტრაცია): ბოლოს ატვირთულ PDF-ზე 307-ით გადადის.
// აუტვირთავის ან შეცდომისას – დოკუმენტების გვერდზე, სადაც ეს ჩანს.
export async function GET(_request: Request, { params }: RouteContext<"/[locale]/documents/[code]">) {
  const { locale, code: requested } = await params;
  const code = documentCodes.find((c) => c === requested);
  if (!code) return new Response(null, { status: 404 });

  const documents = await getDocuments().catch(() => null);
  const document = documents?.find((d) => d.code === code);
  const location = document ? document.url : `/${encodeURIComponent(locale)}/documents`;
  return new Response(null, { status: 307, headers: { Location: location, "Cache-Control": "no-store" } });
}
