// Offline: the shell is cached on install; feed/article API responses are cached as they are fetched (network first, cache when offline).
const V = 'skim-v2';
const SHELL = ['./', 'index.html', 'manifest.webmanifest', 'icon-192.png', 'icon-512.png'];
self.addEventListener('install', e => e.waitUntil(caches.open(V).then(c => c.addAll(SHELL)).then(() => self.skipWaiting())));
self.addEventListener('activate', e => e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k !== V).map(k => caches.delete(k)))).then(() => self.clients.claim())));
self.addEventListener('fetch', e => {
  const r = e.request, u = new URL(r.url);
  if (r.method !== 'GET') return;
  const api = u.hostname.endsWith('.supabase.co');
  const own = u.origin === location.origin;
  if (!api && !own) return; // YouTube embeds, images from publishers: leave to the browser
  e.respondWith(fetch(r).then(res => {
    if (res.ok) { const copy = res.clone(); caches.open(V).then(c => c.put(r, copy)); }
    return res;
  }).catch(() => caches.match(r, { ignoreVary: true }).then(m => m || (r.mode === 'navigate' ? caches.match('index.html') : Response.error()))));
});
