-- Skim M2: tables, feed view, RLS. Matches docs/ARCHITECTURE.md.

create table sources (
  id uuid primary key default gen_random_uuid(),
  kind text not null check (kind in ('rss','hn','youtube')),
  name text not null,
  url text not null,
  topic_hint text,
  active boolean not null default true,
  created_at timestamptz not null default now()
);

create table items (
  id uuid primary key default gen_random_uuid(),
  source_id uuid not null references sources(id),
  kind text not null check (kind in ('article','video')),
  url text not null unique,            -- canonical URL
  title text not null,
  excerpt text,
  image_url text,
  duration_seconds int,                -- videos only
  published_at timestamptz not null,
  topic text,                          -- models | startups | security | gadgets | dev | other
  importance smallint,                 -- 1 to 5, from the model
  created_at timestamptz not null default now()
);
create index items_feed_idx on items (published_at desc);
create index items_topic_idx on items (topic, published_at desc);

create table summaries (
  item_id uuid primary key references items(id) on delete cascade,
  summary text not null,
  model text not null,
  created_at timestamptz not null default now()
);

-- Runs with the view owner's rights (default), so anon can read it without any table access.
create view feed as
  select i.id, i.kind, i.url, i.title, i.image_url, i.duration_seconds,
         i.published_at, i.topic, i.importance, s.name as source_name, m.summary
  from items i
  join sources s on s.id = i.source_id
  left join summaries m on m.item_id = i.id;

-- RLS on, no policies: tables are closed to anon/authenticated. service_role bypasses RLS.
alter table sources   enable row level security;
alter table items     enable row level security;
alter table summaries enable row level security;

-- Supabase grants broad default privileges; remove them, then grant read on the view only.
revoke all on sources, items, summaries, feed from anon, authenticated;
grant select on feed to anon;
