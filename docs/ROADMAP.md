# Skim: Roadmap

Work in this order. Each milestone has an exit check; do not start the next until it passes.

## M0: Environment (day 1)

- Install the tools listed in the setup steps (Android Studio, JDK 17, adb, Supabase CLI, Claude Code).
- Create the repo with `android/`, `backend/`, `docs/`; put `CLAUDE.md` in the root.
- Create a Supabase project (cloud) and a Claude Console API key with a monthly spend limit.
- **Exit:** `claude doctor` is clean, the phone shows up in `adb devices`, an empty Compose app installs on the phone.

## M1: Proof of idea script

- A small TypeScript script that fetches 5 to 10 feeds (RSS, Hacker News, YouTube channel RSS), dedupes, and prints items.
- **Exit:** running it twice prints no duplicates; at least one video and one article appear.

## M2: Backend

- Migrations for `sources`, `items`, `summaries`, `feed` view, RLS.
- `ingest` Edge Function: fetch, dedupe, Claude call (summary, topic, importance), store. Cleanup job.
- `pg_cron` schedule.
- **Exit:** the table fills on its own every few hours; `GET /rest/v1/feed` returns items with summaries using the anon key; writes with the anon key are rejected.

## M3: Android skeleton and theme

- Compose project, Material 3 theme from DESIGN.md tokens, bottom navigation with three tabs, Room, Retrofit, `AppContainer`.
- **Exit:** the app launches on the phone with the right theme in light and dark.

## M4: Digest and Story detail

- Feed cards, topic row, story detail, cursor pagination, Room cache, pull to refresh.
- All states: loading skeleton, empty, failed, offline banner.
- **Exit:** works in airplane mode with cached data; every state in DESIGN.md reachable and checked on the phone.

## M5: Videos and Saved

- Videos tab with embedded player and fallback; bookmarks and Saved grid with empty state.
- **Exit:** saved items persist after restart and open offline.

## M6: Polish and accessibility

- TalkBack pass, font scaling at 200 percent, contrast check, reduced motion, error copy review.
- Performance check on the real phone.
- **Exit:** a checklist run from DESIGN.md passes.

## M7: Push (optional for v1)

- Firebase project, FCM topics, push only for importance 5 items.
- **Exit:** a test push arrives and opens the right story.

## M8: Beta

- Release build, app icon, store listing, privacy policy.
- Internal testing first, then wider testing. Check Google Play's current requirements for new developer accounts before planning dates.
- **Exit:** a few real users install it and report back.

## After v1

"Explain simply" (cached per item), trending GitHub section, audio briefing, light personalization.
