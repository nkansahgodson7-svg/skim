# Skim: Product Requirements

## One line

Catch up on AI and tech in five minutes: a visual feed of the day's stories and videos, each with a short AI summary.

## Problem

People who care about AI and tech follow many sites, channels and feeds. Catching up means scrolling several places, skipping duplicates, and opening links just to learn a story isn't relevant. Existing news apps are general, text-heavy or crowded.

## Who it is for

- Students, developers and curious non-experts who want to stay current without spending an hour.
- Mobile-first users on Android, often on slow or metered connections.

## Goals (v1)

1. A user can see everything important from today in about five minutes.
2. Stories and videos feel visual and quick to scan, like a social feed, while staying honest about sources.
3. The app works offline with the last loaded feed.
4. Running costs stay near zero at a few hundred users.

## Non-goals (v1)

- User accounts, comments, likes or any social features.
- Personalized ranking. Topic filters only.
- Publishing full article text. We summarize and link out.
- iOS, web, tablet layouts.
- Downloading or re-hosting videos. Playback uses the official embedded player.

## Features

### v1 (must have)

| Feature | Notes |
|---|---|
| Digest feed | Image cards for articles and videos, newest and most important first, capped per day |
| Topic row | All, Models, Startups, Security, Gadgets, Dev. Filters the feed |
| AI summary | 1 to 2 sentences per item, labeled "AI summary" |
| Story detail | Large image, source, summary, "Read original" button, bookmark |
| Videos tab | New uploads from a curated channel list (`docs/SOURCES.md`). Full-screen paged feed, muted autoplay as you scroll, tap for sound, landscape option, embedded playback |
| Saved | Bookmarks stored on the phone, shown as a grid, available offline |
| Offline | Last feed is cached and shown with a clear offline note |
| States | Loading, empty and failed states on every screen (see DESIGN.md) |

### Later

- Push alerts for big news only (Firebase Cloud Messaging).
- "Explain simply" button, generated once per item and cached.
- Trending GitHub repos section.
- Audio briefing.
- Light personalization from opened topics.

## Content rules

- Source list is curated by us. Each source has a name, URL, kind (RSS, Hacker News, YouTube) and a topic hint.
- Always show the source name and link to the original.
- Summaries are short and written in our own words. No long quotes.
- Videos play only through the official embedded player. If embedding is blocked, offer "Open in YouTube".

## Success measures

- Time to first content after opening: under 1 second from cache, under 3 seconds cold.
- Duplicate stories visible in one day's feed: close to zero.
- AI cost per month: under a few dollars at launch scale.
- Qualitative: a tester can say what happened in AI today after five minutes.

## Risks and open questions

| Risk | Plan |
|---|---|
| News apps are crowded | Stay narrow (AI and tech only), visual, fast, with video. Differentiate on curation quality |
| Source terms of use | Use public RSS and APIs, summarize and link out, no full text |
| Bad or wrong AI summaries | Keep summaries short and based on title and excerpt, always link the original, allow reporting an item later |
| YouTube embed limits | Fallback button to open in YouTube |
| Free-tier limits (Supabase pauses, quotas) | Check limits before launch, keep ingestion light |
| Play Store requirements for new developer accounts | Check current testing requirements before planning the launch date |

Open: final source list, channel list, topic taxonomy, app icon and logo.
