// M1 proof script. Run: node backend/scripts/fetch.ts   (Node 22.6+ runs .ts directly)
// Seen URLs persist in backend/scripts/.seen.json so a second run prints only new items.
import { readFileSync, writeFileSync, existsSync } from "node:fs";
import assert from "node:assert/strict";

type Item = { kind: "article" | "video"; source: string; title: string; url: string };
type Feed = { name: string; kind: "rss" | "youtube" | "hn"; url: string };

const FEEDS: Feed[] = [
  { name: "Hacker News", kind: "hn", url: "https://hacker-news.firebaseio.com/v0/topstories.json" },
  { name: "TechCrunch AI", kind: "rss", url: "https://techcrunch.com/category/artificial-intelligence/feed/" },
  { name: "The Verge", kind: "rss", url: "https://www.theverge.com/rss/index.xml" },
  { name: "Ars Technica", kind: "rss", url: "https://feeds.arstechnica.com/arstechnica/index" },
  { name: "Simon Willison", kind: "rss", url: "https://simonwillison.net/atom/everything/" },
  { name: "Fireship", kind: "youtube", url: "https://www.youtube.com/feeds/videos.xml?channel_id=UCsBjURrPoezykLs9EqgamOA" },
  { name: "Two Minute Papers", kind: "youtube", url: "https://www.youtube.com/feeds/videos.xml?channel_id=UCbfYPyITQ-7l4upoX8nvctg" },
];
const SEEN = new URL(".seen.json", import.meta.url);
const PER_FEED = 5;

// Canonical URL: strip utm_*, fragment, trailing slash.
export function canon(raw: string): string {
  const u = new URL(raw);
  for (const k of [...u.searchParams.keys()]) if (k.startsWith("utm_")) u.searchParams.delete(k);
  u.hash = "";
  return u.toString().replace(/\/$/, "");
}

const unescape = (s: string) =>
  s.replace(/<!\[CDATA\[([\s\S]*?)\]\]>/g, "$1").replace(/&amp;/g, "&").replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">").replace(/&quot;/g, '"').replace(/&#0?39;/g, "'").trim();

// shortcut: regex parse, fine for well-formed feeds; use a real XML parser in the Edge Function.
export function parseXml(xml: string): { title: string; url: string }[] {
  const blocks = xml.match(/<(item|entry)[\s>][\s\S]*?<\/\1>/g) ?? [];
  return blocks.flatMap((b) => {
    const title = b.match(/<title[^>]*>([\s\S]*?)<\/title>/)?.[1];
    const url = b.match(/<link[^>]*href="([^"]+)"/)?.[1] ?? b.match(/<link[^>]*>([\s\S]*?)<\/link>/)?.[1];
    return title && url ? [{ title: unescape(title), url: unescape(url) }] : [];
  });
}

async function get(url: string): Promise<string> {
  const r = await fetch(url, { headers: { "user-agent": "skim-m1/0.1" }, signal: AbortSignal.timeout(15000) });
  if (!r.ok) throw new Error(`HTTP ${r.status}`);
  return r.text();
}

async function load(f: Feed): Promise<Item[]> {
  if (f.kind === "hn") {
    const ids: number[] = JSON.parse(await get(f.url)).slice(0, 20);
    const rows = await Promise.all(ids.map((id) => get(`https://hacker-news.firebaseio.com/v0/item/${id}.json`).then(JSON.parse)));
    return rows.filter((r) => r?.url).slice(0, PER_FEED).map((r) => ({ kind: "article", source: f.name, title: r.title, url: r.url }));
  }
  return parseXml(await get(f.url)).slice(0, PER_FEED)
    .map((i) => ({ kind: f.kind === "youtube" ? "video" : "article", source: f.name, ...i }));
}

async function main() {
  const seen = new Set<string>(existsSync(SEEN) ? JSON.parse(readFileSync(SEEN, "utf8")) : []);
  const fresh: Item[] = [];
  const results = await Promise.allSettled(FEEDS.map(load));
  results.forEach((r, i) => {
    if (r.status === "rejected") return console.error(`FAILED ${FEEDS[i].name}: ${r.reason}`);
    for (const it of r.value) {
      let url: string;
      try { url = canon(it.url); } catch { continue; }
      if (seen.has(url)) continue;
      seen.add(url);
      fresh.push({ ...it, url });
    }
  });
  for (const it of fresh) console.log(`[${it.kind}] ${it.source}: ${it.title}\n    ${it.url}`);
  console.log(`\n${fresh.length} new items (${fresh.filter((i) => i.kind === "video").length} videos)`);
  writeFileSync(SEEN, JSON.stringify([...seen]));
}

if (process.argv.includes("--test")) {
  assert.equal(canon("https://a.com/x/?utm_source=t&id=1#top"), "https://a.com/x/?id=1".replace("/?", "/?"));
  assert.deepEqual(parseXml(`<rss><item><title><![CDATA[A &amp; B]]></title><link>https://a.com/1</link></item></rss>`), [{ title: "A & B", url: "https://a.com/1" }]);
  assert.equal(parseXml(`<feed><entry><title>T</title><link href="https://y.com/v"/></entry></feed>`)[0].url, "https://y.com/v");
  console.log("ok");
} else await main();
