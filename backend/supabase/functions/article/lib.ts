// Dependency-free article text extractor. shortcut: regex-based, so odd markup may give partial text; swap for Readability if quality matters.
const ENT: Record<string, string> = { amp: "&", lt: "<", gt: ">", quot: '"', apos: "'", nbsp: " ", rsquo: "’", lsquo: "‘", rdquo: "”", ldquo: "“", mdash: "—", ndash: "–", hellip: "…" };
export const decode = (s: string) =>
  s.replace(/&(#x?[0-9a-f]+|[a-z]+);/gi, (m, e: string) => {
    if (e[0] === "#") {
      const n = e[1].toLowerCase() === "x" ? parseInt(e.slice(2), 16) : parseInt(e.slice(1), 10);
      return n > 0 && n < 0x110000 ? String.fromCodePoint(n) : m;
    }
    return ENT[e.toLowerCase()] ?? m;
  });

export type Block = { t: "p" | "h" | "img"; text: string; src?: string };

export function extract(html: string, base = "https://example.com/"): Block[] {
  let h = html.replace(/<(script|style|noscript|nav|header|footer|aside|form|svg|iframe)\b[\s\S]*?<\/\1>/gi, " ").replace(/<!--[\s\S]*?-->/g, " ");
  const body = h.match(/<article\b[\s\S]*?<\/article>/i) ?? h.match(/<main\b[\s\S]*?<\/main>/i);
  h = body ? body[0] : h;
  const out: Block[] = [];
  const seen = new Set<string>();
  for (const m of h.matchAll(/<(p|h2|h3)\b[^>]*>([\s\S]*?)<\/\1>|<img\b[^>]*>/gi)) {
    if (m[1] === undefined) { // an <img>
      const src = imgSrc(m[0], base);
      if (src && !seen.has(src)) { seen.add(src); out.push({ t: "img", src, text: decode(m[0].match(/\balt\s*=\s*["']([^"']*)["']/i)?.[1] ?? "") }); }
      continue;
    }
    const text = decode(m[2].replace(/<[^>]+>/g, "")).replace(/\s+/g, " ").trim();
    const t = m[1].toLowerCase() === "p" ? "p" : "h";
    if (t === "p" ? text.length >= 40 : text.length >= 3) out.push({ t, text });
  }
  return clean(out);
}

const SKIP_IMG = /(avatar|logo|icon|sprite|pixel|tracking|badge|emoji|gravatar|spacer|1x1|(^|[/_.-])ads?[/_.-])/i;
function imgSrc(tag: string, base: string): string | null {
  const w = Number(tag.match(/\bwidth\s*=\s*["']?(\d+)/i)?.[1] ?? 999);
  const h = Number(tag.match(/\bheight\s*=\s*["']?(\d+)/i)?.[1] ?? 999);
  if (w < 200 || h < 120) return null;
  let raw = tag.match(/\b(?:data-src|data-lazy-src|data-original)\s*=\s*["']([^"']+)["']/i)?.[1] ?? tag.match(/\bsrc\s*=\s*["']([^"']+)["']/i)?.[1];
  if (!raw) { // srcset: take the last (largest) candidate
    const set = tag.match(/\bsrcset\s*=\s*["']([^"']+)["']/i)?.[1];
    raw = set?.split(",").pop()?.trim().split(/\s+/)[0];
  }
  if (!raw || raw.startsWith("data:")) return null;
  try {
    const u = new URL(decode(raw), base);
    return u.protocol === "https:" && !/\.svg(\?|$)/i.test(u.pathname) && !SKIP_IMG.test(u.href) ? u.href : null;
  } catch { return null; }
}

// Everything from one of these headings on is page furniture, not article.
const TAIL = /^(related|more (stories|from|articles|news)|read (more|next)|you (might|may) (also )?(like|enjoy)|comments?|leave a (reply|comment)|share( this)?|newsletter|subscribe|sign up|trending|recommended|popular|latest|references?|citations?|bibtex|acknowledg|about the author|advertisement|further reading|up next)\b/i;
const NOISE = /(subscribe|sign up for|newsletter|all rights reserved|©|cookie|follow us|share this|click here|advertisement|privacy policy|terms of (use|service)|^image:|^photo:|^credit:)/i;

export function clean(blocks: Block[]): Block[] {
  const cut = blocks.findIndex((b) => b.t === "h" && TAIL.test(b.text));
  let kept = (cut >= 0 ? blocks.slice(0, cut) : blocks).filter((b) => b.t !== "p" || !(b.text.length < 160 && NOISE.test(b.text)));
  // A heading only stays if a paragraph follows it directly (drops tables of contents and empty sections).
  kept = kept.filter((b, i) => b.t !== "h" || kept[i + 1]?.t === "p" || (kept[i + 1]?.t === "img" && kept[i + 2]?.t === "p"));
  return kept.filter((b, i) => i === 0 || b.t === "img" || b.text !== kept[i - 1].text);
}
