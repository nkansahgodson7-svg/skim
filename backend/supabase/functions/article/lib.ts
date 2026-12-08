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

export type Block = { t: "p" | "h"; text: string };

export function extract(html: string): Block[] {
  let h = html.replace(/<(script|style|noscript|nav|header|footer|aside|form|svg|figure|iframe)\b[\s\S]*?<\/\1>/gi, " ").replace(/<!--[\s\S]*?-->/g, " ");
  const body = h.match(/<article\b[\s\S]*?<\/article>/i) ?? h.match(/<main\b[\s\S]*?<\/main>/i);
  h = body ? body[0] : h;
  const out: Block[] = [];
  for (const m of h.matchAll(/<(p|h2|h3)\b[^>]*>([\s\S]*?)<\/\1>/gi)) {
    const text = decode(m[2].replace(/<[^>]+>/g, "")).replace(/\s+/g, " ").trim();
    const t = m[1].toLowerCase() === "p" ? "p" : "h";
    if (t === "p" ? text.length >= 40 : text.length >= 3) out.push({ t, text });
  }
  return clean(out);
}

// Everything from one of these headings on is page furniture, not article.
const TAIL = /^(related|more (stories|from|articles|news)|read (more|next)|you (might|may) (also )?(like|enjoy)|comments?|leave a (reply|comment)|share( this)?|newsletter|subscribe|sign up|trending|recommended|popular|latest|references?|citations?|bibtex|acknowledg|about the author|advertisement|further reading|up next)\b/i;
const NOISE = /(subscribe|sign up for|newsletter|all rights reserved|©|cookie|follow us|share this|click here|advertisement|privacy policy|terms of (use|service)|^image:|^photo:|^credit:)/i;

export function clean(blocks: Block[]): Block[] {
  const cut = blocks.findIndex((b) => b.t === "h" && TAIL.test(b.text));
  let kept = (cut >= 0 ? blocks.slice(0, cut) : blocks).filter((b) => b.t === "h" || !(b.text.length < 160 && NOISE.test(b.text)));
  // A heading only stays if a paragraph follows it directly (drops tables of contents and empty sections).
  kept = kept.filter((b, i) => b.t === "p" || kept[i + 1]?.t === "p");
  return kept.filter((b, i) => i === 0 || b.text !== kept[i - 1].text);
}
