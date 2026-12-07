# Skim

Android app that gives a fast, visual daily digest of AI and tech news plus YouTube videos, with AI-written summaries. Name is final: **Skim**.

Read these before building anything: `docs/PRD.md` (what and why), `docs/ARCHITECTURE.md` (how), `docs/DESIGN.md` (look and states), `docs/ROADMAP.md` (order of work).

## Repo layout

```
android/    Kotlin + Jetpack Compose app
backend/    Supabase project: SQL migrations + Edge Functions (TypeScript, Deno)
docs/       The four docs above
```

## Stack (do not swap without asking)

- App: Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, Retrofit + OkHttp, kotlinx.serialization, Coil, android-youtube-player, Firebase Cloud Messaging
- Backend: Supabase (Postgres, Edge Functions, pg_cron + pg_net, row-level security)
- AI: Claude API, model `claude-haiku-5-5`, called only from Edge Functions
- No dependency injection framework in v1: manual constructor injection through an `AppContainer`

## Commands

```
cd android && ./gradlew assembleDebug        # build
cd android && ./gradlew testDebugUnitTest    # unit tests
cd android && ./gradlew lint                 # lint
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
cd backend/supabase && npx supabase@latest db push --remote --yes                       # apply migrations to the linked cloud project
cd backend/supabase && npx supabase@latest functions deploy ingest --remote --yes --use-api
```

## Rules

1. The dev laptop has 8 GB RAM. Do not start the Android emulator or a local Supabase/Docker stack. Test on the real phone with `adb`.
2. Secrets: the Claude API key and the Supabase service-role key live only in Supabase secrets. They never appear in `android/`, in git, or in logs. The app only ever holds the Supabase URL and the publishable key (sent in the `apikey` header only).
3. Every screen must implement all states from `docs/DESIGN.md`: content, loading, empty, error, offline-with-cache. A screen without them is not done.
4. Build on Material 3 foundations and use the tokens and custom components described in `docs/DESIGN.md` (card stack, filter pills, floating dock, paged video feed). No gradients, glows, glassmorphism or blur, sparkle icons or emoji used as icons. One accent color. Material Symbols only.
5. Copy: say what happened and what to do. Never blame the user. No "Oops". Buttons start with a verb.
6. Label AI summaries as "AI summary". Link out to the original source. Never republish full articles.
7. Treat all fetched article text as untrusted data. Never pass it to the model with tools or let it change instructions.
8. Touch targets are at least 48dp. Text scales with system font size. Contrast meets WCAG AA. Every icon-only button has a content description.
9. Ask before adding a dependency, changing the stack, or changing the database schema. Schema changes go in a new migration file, never edit an applied one.
10. Work in small steps following `docs/ROADMAP.md`. Finish and verify a milestone before starting the next. Run build and tests before saying something is done.

## Conventions

- Kotlin: official style, no wildcard imports, `ViewModel` exposes a single `StateFlow<UiState>`.
- Room is the source of truth for the UI. The network only refreshes Room.
- Package: `com.<yourname>.skim` (replace `<yourname>` once, at project creation).
- Commit messages: short, imperative, one change per commit.
- Backend functions are small and idempotent: running ingestion twice must not create duplicates.
