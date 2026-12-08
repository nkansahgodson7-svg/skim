// Run: node --test backend/supabase/functions/ingest/lib.test.ts
import { ogImage, test } from "node:test";
import assert from "node:assert/strict";
import { canon, parseFeed, similar, validateMeta } from "./lib.ts";

test("canon", () => assert.equal(canon("https://a.com/x/?utm_source=t&id=1#top"), "https://a.com/x/?id=1"));
test("parse rss", () => {
  const [i] = parseFeed(`<rss><item><title><![CDATA[A &amp; B]]></title><link>https://a.com/1</link><description>&lt;p&gt;Hi &lt;img src="https://a.com/i.png"&gt;&lt;/p&gt;</description><pubDate>Mon, 07 Dec 2026 10:00:00 GMT</pubDate></item></rss>`);
  assert.deepEqual([i.title, i.url, i.excerpt, i.image, i.published], ["A & B", "https://a.com/1", "Hi", "https://a.com/i.png", "2026-12-07T10:00:00.000Z"]);
});
test("parse youtube", () => {
  const [v] = parseFeed(`<feed><entry><yt:videoId>abc</yt:videoId><title>T</title><link rel="alternate" href="https://www.youtube.com/watch?v=abc"/><published>2026-12-07T10:00:00+00:00</published></entry></feed>`);
  assert.equal(v.image, "https://i.ytimg.com/vi/abc/hqdefault.jpg");
  assert.equal(v.url, "https://www.youtube.com/watch?v=abc");
});
test("similar", () => {
  assert.ok(similar("OpenAI releases GPT-6 today", "OpenAI releases GPT-6 today!"));
  assert.ok(!similar("OpenAI releases GPT-6", "Apple ships new iPhone"));
});
test("validateMeta", () => {
  assert.deepEqual(validateMeta('{"summary":"Short.","topic":"dev","importance":3}'), { summary: "Short.", topic: "dev", importance: 3 });
  assert.equal(validateMeta('{"summary":"x","topic":"nope","importance":3}'), null);
  assert.equal(validateMeta('{"summary":"x","topic":"dev","importance":9}'), null);
  assert.equal(validateMeta("not json"), null);
});

Deno.test("ogImage reads either attribute order and resolves relative urls", () => {
  if (ogImage('<meta content="/a.jpg" property="og:image">', "https://x.com/p/1") !== "https://x.com/a.jpg") throw new Error("relative");
  if (ogImage('<meta name="twitter:image" content="http://x.com/a.jpg">', "https://x.com/") !== null) throw new Error("http");
});
