-- Allowlist of sources the ingest function may fetch (same set as backend/scripts/fetch.ts).
insert into sources (kind, name, url, topic_hint) values
  ('hn',      'Hacker News',       'https://hacker-news.firebaseio.com/v0/topstories.json', null),
  ('rss',     'TechCrunch AI',     'https://techcrunch.com/category/artificial-intelligence/feed/', 'models'),
  ('rss',     'The Verge',         'https://www.theverge.com/rss/index.xml', 'gadgets'),
  ('rss',     'Ars Technica',      'https://feeds.arstechnica.com/arstechnica/index', null),
  ('rss',     'Simon Willison',    'https://simonwillison.net/atom/everything/', 'dev'),
  ('youtube', 'Fireship',          'https://www.youtube.com/feeds/videos.xml?channel_id=UCsBjURrPoezykLs9EqgamOA', 'dev'),
  ('youtube', 'Two Minute Papers', 'https://www.youtube.com/feeds/videos.xml?channel_id=UCbfYPyITQ-7l4upoX8nvctg', 'models');
