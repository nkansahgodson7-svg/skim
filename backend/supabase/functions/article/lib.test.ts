import { extract } from "./lib.ts";
Deno.test("extracts article paragraphs, drops chrome", () => {
  const b = extract(`<nav><p>Menu menu menu menu menu menu menu menu menu menu</p></nav><article><h2>Title &amp; more</h2><p>This is a long enough paragraph with <b>bold</b> &amp; text.</p><p>short</p><script>x</script></article>`);
  if (JSON.stringify(b.map((x) => x.text)) !== JSON.stringify(["Title & more", "This is a long enough paragraph with bold & text."])) throw new Error(JSON.stringify(b));
});

Deno.test("drops toc headings, tail sections and boilerplate", () => {
  const b = extract(`<article><h2>Intro</h2><p>A paragraph that is certainly long enough to count as body.</p><h3>Empty one</h3><h3>Empty two</h3><h3>Real</h3><p>Another long paragraph that is certainly long enough to be kept here.</p><p>Subscribe to our newsletter for more updates!!</p><h2>Related stories</h2><p>Some other story teaser that is certainly long enough to look like text.</p></article>`);
  if (JSON.stringify(b.map((x) => x.text)) !== JSON.stringify(["Intro", "A paragraph that is certainly long enough to count as body.", "Real", "Another long paragraph that is certainly long enough to be kept here."])) throw new Error(JSON.stringify(b));
});
