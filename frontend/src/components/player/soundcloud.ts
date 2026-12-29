// ჩანაწერის სუფთა მისამართი SoundCloud-ის ბმულიდან. სხვა მისამართზე null.
export function soundcloudTrack(url: string | null): string | null {
  if (!url || !URL.canParse(url)) return null;
  const { protocol, hostname, pathname } = new URL(url);
  if (protocol !== "https:" || hostname.replace(/^(www|m)\./, "") !== "soundcloud.com") return null;
  // მესამე ნაწილი „s-…“ დახურული ჩანაწერის გასაღებია.
  const track = pathname.match(/^\/[\w-]+\/(?!(?:sets|tracks|albums|likes|reposts)(?:\/|$))[\w-]+(?:\/s-\w+)?(?=\/?$)/)?.[0];
  return track ? `https://soundcloud.com${track}` : null;
}

// ფლეერის ფანჯრის მისამართი. ფერი თემიდან მოდის.
export function soundcloudEmbed(track: string): string {
  const color = getComputedStyle(document.documentElement).getPropertyValue("--color-navy").trim();
  const options = new URLSearchParams({ url: track, color, auto_play: "true", hide_related: "true", show_comments: "false", visual: "false" });
  return `https://w.soundcloud.com/player/?${options}`;
}
