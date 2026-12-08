// Pure helpers for ingest. Kept free of Deno APIs so `node --test lib.test.ts` can run them.

export type Parsed = { title: string; url: string; excerpt: string | null; image: string | null; published: string | null; videoId: string | null };
export const TOPICS = ["models", "startups", "security", "gadgets", "dev", "other"] as const;

// Canonical URL: strip utm_*, fragment, trailing slash.
export function canon(raw: string): string {
  const u = new URL(raw);
  for (const k of [...u.searchParams.keys()]) if (k.startsWith("utm_")) u.searchParams.delete(k);
  u.hash = "";
  return u.toString().replace(/\/$/, "");
}

const unescape = (s: string) =>
  s.replace(/<!\[CDATA\[([\s\S]*?)\]\]>/g, "$1").replace(/&lt;/g, "<").replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"').replace(/&#0?39;/g, "'").replace(/&amp;/g, "&").trim();
const text = (html: string) => unescape(html).replace(/<[^>]*>/g, " ").replace(/\s+/g, " ").trim();

// shortcut: regex parse, fine for well-formed feeds; swap for a real XML parser (needs a dependency) if a feed breaks it.
export function parseFeed(xml: string): Parsed[] {
  const blocks = xml.match(/<(item|entry)[\s>][\s\S]*?<\/\1>/g) ?? [];
  return blocks.flatMap((b) => {
    const title = b.match(/<title[^>]*>([\s\S]*?)<\/title>/)?.[1];
    const url = b.match(/<link[^>]*href="([^"]+)"/)?.[1] ?? b.match(/<link[^>]*>([\s\S]*?)<\/link>/)?.[1];
    if (!title || !url) return [];
    const desc = b.match(/<(?:media:description|description|summary|content)[^>]*>([\s\S]*?)<\/(?:media:description|description|summary|content)>/)?.[1];
    const videoId = b.match(/<yt:videoId>([^<]+)</)?.[1] ?? null;
    const image = videoId ? `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`
      : b.match(/<media:(?:thumbnail|content)[^>]*url="([^"]+)"/)?.[1]
        ?? b.match(/<enclosure[^>]*url="([^"]+)"[^>]*type="image/)?.[1]
        ?? (desc && unescape(desc).match(/<img[^>]*src="(https?:[^"]+)"/)?.[1]) ?? null;
    const pub = b.match(/<(?:pubDate|published|updated)>([^<]+)</)?.[1];
    return [{
      title: text(title), url: unescape(url), videoId,
      excerpt: desc ? text(desc).slice(0, 500) || null : null,
      image: image ? unescape(image) : null,
      published: pub && !isNaN(Date.parse(pub)) ? new Date(pub).toISOString() : null,
    }];
  });
}

const tokens = (t: string) => new Set(t.toLowerCase().replace(/[^a-z0-9\s]/g, " ").split(/\s+/).filter(Boolean));
export function similar(a: string, b: string, threshold = 0.8): boolean {
  const x = tokens(a), y = tokens(b);
  if (!x.size || !y.size) return false;
  let both = 0;
  for (const t of x) if (y.has(t)) both++;
  return both / (x.size + y.size - both) >= threshold;
}

export type Meta = { summary: string; topic: string; importance: number };
// Model output is untrusted: accept only the exact shape, else null (item is stored without a summary).
export function validateMeta(raw: string): Meta | null {
  try {
    const j = JSON.parse(raw.slice(raw.indexOf("{"), raw.lastIndexOf("}") + 1));
    const { summary, topic, importance } = j;
    if (typeof summary !== "string" || !summary.trim() || summary.trim().split(/\s+/).length > 45) return null;
    if (!(TOPICS as readonly string[]).includes(topic)) return null;
    if (!Number.isInteger(importance) || importance < 1 || importance > 5) return null;
    return { summary: summary.trim(), topic, importance };
  } catch {
    return null;
  }
}

// Reads og:image / twitter:image from page HTML; returns an absolute https URL or null.
export function ogImage(html: string, base: string): string | null {
  for (const tag of html.slice(0, 200_000).match(/<meta\b[^>]*>/gi) ?? []) {
    if (!/(property|name)\s*=\s*["'](og:image(:secure_url)?|twitter:image)["']/i.test(tag)) continue;
    const c = tag.match(/content\s*=\s*["']([^"']+)["']/i)?.[1];
    if (!c) continue;
    try {
      const u = new URL(c.replace(/&amp;/g, "&"), base);
      if (u.protocol === "https:") return u.href; // http images would be blocked as mixed content on an https page
    } catch { /* try the next tag */ }
  }
  return null;
}
