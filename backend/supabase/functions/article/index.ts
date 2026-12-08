import { extract } from "./lib.ts";

const env = (k: string) => Deno.env.get(k) ?? (() => { throw new Error(`missing env ${k}`); })();
const CORS = { "access-control-allow-origin": "*", "access-control-allow-headers": "apikey, content-type", "content-type": "application/json" };
const json = (b: unknown, status = 200, extra: Record<string, string> = {}) => new Response(JSON.stringify(b), { status, headers: { ...CORS, ...extra } });
const PRIVATE = /^(localhost|127\.|10\.|192\.168\.|169\.254\.|172\.(1[6-9]|2\d|3[01])\.|0\.|\[)/i;

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response(null, { headers: CORS });
  const id = new URL(req.url).searchParams.get("id") ?? "";
  if (!/^[0-9a-f-]{36}$/i.test(id)) return json({ error: "bad id" }, 400);
  // Only URLs already stored from the source allowlist are ever fetched.
  const k = env("SUPABASE_SERVICE_ROLE_KEY");
  const rows = await fetch(`${env("SUPABASE_URL")}/rest/v1/items?id=eq.${id}&kind=eq.article&select=url`, { headers: { apikey: k, authorization: `Bearer ${k}` } }).then((r) => r.json());
  const url = rows?.[0]?.url;
  if (!url) return json({ error: "not found" }, 404);
  const u = new URL(url);
  if (!/^https?:$/.test(u.protocol) || PRIVATE.test(u.hostname)) return json({ error: "blocked" }, 400);
  try {
    const r = await fetch(url, { headers: { "user-agent": "Mozilla/5.0 (compatible; skim-reader/0.1)", accept: "text/html" }, signal: AbortSignal.timeout(10000) });
    if (!r.ok || !(r.headers.get("content-type") ?? "").includes("html")) return json({ blocks: [] }, 200, { "cache-control": "public, max-age=300" });
    const html = (await r.text()).slice(0, 2_000_000);
    return json({ blocks: extract(html, r.url).slice(0, 200) }, 200, { "cache-control": "public, max-age=86400" });
  } catch {
    return json({ blocks: [] });
  }
});
