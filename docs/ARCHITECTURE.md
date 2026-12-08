# Skim: Architecture

## Overview

A scheduled backend collects, cleans and summarizes items once for everyone. The app only reads a ready-made feed.

```
Sources (RSS, Hacker News API, YouTube channel RSS)
        |
  Edge Function "ingest"  <-- pg_cron every 1 to 2 hours
        |  fetch -> dedupe -> classify + summarize (Claude Haiku) -> store
        v
   Postgres (Supabase)  -- read-only REST (RLS) -->  Android app (Room cache)
        |
        +-- FCM push for high-importance items (later)
```

## Backend (Supabase)

### Data model

```sql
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

-- public, read-only view for the app
create view feed as
  select i.id, i.kind, i.url, i.title, i.image_url, i.duration_seconds,
         i.published_at, i.topic, i.importance, s.name as source_name, m.summary
  from items i
  join sources s on s.id = i.source_id
  left join summaries m on m.item_id = i.id;
```

Row-level security is on for every table. The anon role gets `select` on `feed` only. No write policies exist; the Edge Function uses the service-role key, which bypasses RLS.

### Ingestion function (`backend/supabase/functions/ingest`)

1. Load active sources.
2. Fetch each source: RSS feeds, `https://hacker-news.firebaseio.com/v0/topstories.json` plus item lookups, and YouTube channel feeds at `https://www.youtube.com/feeds/videos.xml?channel_id=<id>` (no API key needed).
3. Normalize: canonical URL (strip `utm_*`, fragments, trailing slash), pick an image (`og:image` or the feed's media thumbnail; YouTube thumbnail for videos).
4. Dedupe: skip URLs already stored (unique constraint). Second pass: skip items whose normalized title is very similar to one stored in the last 48 hours.
5. For each new item, one Claude call with title and excerpt. Ask for JSON only: `{ "summary": "<=30 words", "topic": "<enum>", "importance": 1-5 }`. Validate the JSON; on failure store the item without a summary (the app shows it without one).
6. Insert items and summaries. The function is idempotent.
7. Cleanup: delete items older than 30 days to stay inside free database limits.

Model: `claude-haiku-5-5`. Use plain API calls in v1 (cost is tiny; simpler than the Batch API). Estimated cost is well under $1 per month at about 150 items a day (see pricing in Anthropic's docs; recheck before launch).

Secrets (`supabase secrets set --remote`): `ANTHROPIC_API_KEY`, `INGEST_SECRET`. The service-role key is injected by Supabase into Edge Functions.

The function is deployed with `verify_jwt = false` and rejects any request without a matching `x-cron-secret` header. The cron job reads the function URL and that secret from Vault (`ingest_url`, `ingest_secret`), created once in the SQL editor with `vault.create_secret`.

Each run inserts at most 40 new items and also retries up to 20 stored items that have no summary. Thinking is disabled on the model call: with it on, the reply was cut off at `max_tokens`.

Video sources: any YouTube channel is one row in `sources` (kind `youtube`). The researched channel list, plus Shorts-only (`UUSH`) and long-form-only (`UULF`) playlist feeds, is in `docs/SOURCES.md`.

Images: taken from the feed when present; otherwise each run fetches the article page and reads `og:image` (up to 25 items per run, newest first). `items.image_url = ''` means "checked, none found" so it is not retried; clients must treat an empty string like null. The `article` function (public, `verify_jwt = false`) returns the readable text and inline images of a stored article for the in-app reader; it only fetches URLs already in `items`.

Scheduling: `pg_cron` plus `pg_net` calls the function URL every 2 hours (`0 */2 * * *`, UTC).

### Security

- Article and video text is untrusted. The model call has no tools and the prompt tells it to treat the text only as data to summarize.
- Never log full secrets or full prompts containing them.
- Sources are an allowlist stored in the database. Only fetch from sources listed there.

### Public API

PostgREST on the `feed` view, read-only:

```
GET /rest/v1/feed?select=*&order=published_at.desc&limit=20
GET /rest/v1/feed?topic=eq.models&order=published_at.desc&limit=20
GET /rest/v1/feed?kind=eq.video&order=published_at.desc&limit=20
GET /rest/v1/feed?published_at=lt.<cursor>&order=published_at.desc&limit=20   # next page
```

Header: `apikey: <publishable key>` (`sb_publishable_...`). Send it in `apikey` only: it is not a JWT, so do not also send it as `Authorization: Bearer`.

## Android app (`android/`)

- Single activity, Jetpack Compose, Navigation Compose.
- Layers: `ui/` (screens and ViewModels) -> `data/` (repository) -> `data/local` (Room) and `data/remote` (Retrofit).
- Room is the source of truth. Opening the app shows cached items immediately, then refreshes in the background. The ViewModel exposes one `StateFlow<UiState>` per screen with explicit states: `Loading`, `Content`, `Empty`, `Error`, plus an `isOffline` flag when showing cached content.
- Tables: `feed_item` (cache), `saved_item` (bookmarks, stored locally; no accounts in v1).
- Images: Coil. Videos: `android-youtube-player` embedded player. The Videos tab is a vertical pager (one video per page); the page nearest the center plays muted, only one player is alive at a time, and a landscape button switches to a full-screen landscape player. Autoplay is off under reduced motion. Check YouTube's embed policies for autoplay and add an autoplay setting (always, Wi-Fi only, never) before release.
- Refresh: on app open and on pull to refresh. Cursor pagination by `published_at`.
- Config: Supabase URL and publishable key (the successor to the anon key) in `BuildConfig`. These are public by design; RLS protects the data.
- Minimum SDK: pick at project creation (suggest 26). Target SDK: latest stable.

Suggested package layout:

```
com.<yourname>.skim
  AppContainer.kt
  data/remote/   FeedApi.kt, dto/
  data/local/    SkimDatabase.kt, FeedItemDao.kt, SavedItemDao.kt
  data/          FeedRepository.kt, SavedRepository.kt
  ui/theme/      Color.kt, Type.kt, Theme.kt
  ui/digest/     DigestScreen.kt, DigestViewModel.kt
  ui/story/      StoryScreen.kt
  ui/videos/     VideosScreen.kt
  ui/saved/      SavedScreen.kt
  ui/components/ FeedCard.kt, TopicRow.kt, EmptyState.kt, ErrorState.kt, SkeletonCard.kt
```

## Push notifications (later)

Firebase Cloud Messaging. Users subscribe to FCM topics (one per news topic). After ingestion, any new item with importance 5 triggers one push to its topic. Requires a Firebase project and `google-services.json` (keep out of git if it contains anything you consider private).

## Cost and limits to recheck before launch

- Claude API: small model, one call per new item, summarized once for all users.
- Supabase free tier: database size, Edge Function limits, and project pausing after inactivity.
- YouTube channel RSS: no key; the Data API is optional and has a daily quota.
- Firebase Cloud Messaging: free.

## Local development

No local Docker/Supabase stack (8 GB RAM laptop). Develop against a cloud Supabase project. Test ingestion with `supabase functions serve` only if memory allows, otherwise deploy and invoke. Test the app on a real phone via `adb`.
