// YouTube-ის ბმულიდან ვიდეოს კოდი. სხვა მისამართზე null.
export function youtubeId(url: string | null): string | null {
  if (!url || !URL.canParse(url)) return null;
  const { hostname, pathname, searchParams } = new URL(url);
  const host = hostname.replace(/^(www|m)\./, "");

  let id: string | null = null;
  if (host === "youtu.be") id = pathname.slice(1);
  if (host === "youtube.com") {
    id = pathname === "/watch" ? searchParams.get("v") : (pathname.match(/^\/(?:embed|shorts|live)\/([^/]+)/)?.[1] ?? null);
  }
  return id && /^[\w-]{11}$/.test(id) ? id : null;
}
