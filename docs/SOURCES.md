# Skim: Video sources

Researched and checked on 2026-12-07 by fetching each channel's public feed
(`https://www.youtube.com/feeds/videos.xml?channel_id=<id>`, no API key). "30 d" is the number of videos in the last 30 days (the feed returns at most 15, so 15 means "at least 15").

Nothing here is in the database yet. Adding a source is a data change (rows in `sources`), done through a new migration after approval.

## Already in the database

| Channel | Channel ID | Topic hint |
|---|---|---|
| Fireship | `UCsBjURrPoezykLs9EqgamOA` | dev |
| Two Minute Papers | `UCbfYPyITQ-7l4upoX8nvctg` | models |

## Recommended to add

| Channel | Channel ID | Topic hint | 30 d | Latest |
|---|---|---|---|---|
| AI Explained | `UCNJ1Ymd5yFuUPtn21xtRbbw` | models | 3 | 2026-12-07 |
| Matthew Berman | `UCawZsQWqfGSbCI5yjkdVkTA` | models | 15+ | 2026-12-06 |
| Wes Roth | `UCqcbQf6yw5KzRoDDcZ_wBSw` | models | 14 | 2026-12-05 |
| Google DeepMind | `UCP7jMXSY2xbc3KCAE0MHQ-A` | models | 8 | 2026-12-04 |
| OpenAI | `UCXZCJLdBC09xxGZ6gcdrc6A` | models | 15+ | 2026-12-04 |
| Anthropic | `UCrDwWp7EBBv4NwvScIpBDOA` | models | 2 | 2026-11-19 |
| Machine Learning Street Talk | `UCMLtBahI5DMrt0NPvDSoIRQ` | models | 15+ | 2026-12-07 |
| Dwarkesh Patel | `UCXl4i9dYBrFOabk0xGmbkRA` | models | 15+ | 2026-12-06 |
| Computerphile | `UC9-y-6csu5WGm29I7JiwpnA` | dev | 9 | 2026-12-06 |
| Marques Brownlee | `UCBJycsmduvYEL83R_U4JriQ` | gadgets | 7 | 2026-12-06 |
| The Verge | `UCddiUEpeqJcYeBxX1IVBKvQ` | gadgets | 15+ | 2026-12-07 |
| TechLinked | `UCeeFfhMcJa1kjtfZAGskOCA` | gadgets | 15+ | 2026-12-05 |
| Y Combinator | `UCcefcZRL2oaA_uBNeo5UOWg` | startups | 15+ | 2026-12-07 |
| ColdFusion | `UC4QZ_LsYcvcq7qOsOhpAX4A` | startups | 6 | 2026-11-30 |
| NetworkChuck | `UC9x0AN7BWHpCDHSm9NiJFJQ` | security | 15+ | 2026-12-05 |
| John Hammond | `UCVeW9qkBjo3zosnqUbG7CFw` | security | 15+ | 2026-12-06 |
| The PrimeTime | `UCUyeluBRhGPCW4rPe_UvBZQ` | dev | 12 | 2026-12-04 |

Starter set if 17 is too many: AI Explained, Matthew Berman, Google DeepMind, Machine Learning Street Talk, Marques Brownlee, The Verge, Y Combinator, NetworkChuck, John Hammond, The PrimeTime.

## Optional

| Channel | Channel ID | Note |
|---|---|---|
| Linus Tech Tips | `UCXuqSBlHAE6Xw-yeJA0Tunw` | 15+ a month; mostly hardware, may crowd out the rest |
| CNET | `UCOmcA3f_RrH6b9NmcNa4tdg` | 15+ a month; broad consumer tech, many are short clips |
| Lex Fridman | `UCSHZKyawb77ixDdsGog4iWA` | 3 a month; very long interviews |
| 3Blue1Brown | `UCYO_jab_esuFRV4b17AJtAw` | 4 a month; math explainers, only some are AI |
| LiveOverflow | `UClcE-kVhqyiHCcjYwcpfj9w` | 1 a month; security, low volume |

## Checked and left out

| Channel | Why |
|---|---|
| Yannic Kilcher | last video 2026-03-06 |
| Andrej Karpathy | last video 2025-02-27 |
| ByCloud, TheAIGRID | the feed returned no entries when checked; try again before adding |
| Theo (`t3dotgg`) | the handle lookup returned an unrelated channel; find the right ID by hand |

## Other feed types (tested)

- **Shorts only:** replace the leading `UC` of a channel ID with `UUSH` and use the playlist feed, `https://www.youtube.com/feeds/videos.xml?playlist_id=UUSH<rest of the id>`. Tested on Fireship: returns 15 entries titled "Short videos". Vertical video would look better in a Fill-style player than in Fit.
- **Long videos only:** the same with `UULF`. Tested on Fireship: returns 15 entries titled "Videos". Use it if Shorts show up in the main feed and are unwanted.
- **Vimeo:** RSS per channel exists, but there is little AI or tech news on it. Not recommended.
- **YouTube Data API:** only if we want search or video duration. Needs a key and has a daily quota. Not needed for v1.

## Notes for ingestion

- Channel RSS has no video duration, so cards show no duration.
- Each run reads at most 10 items per source and inserts at most 40 new items, so adding many channels means the first runs fill in over several hours.
- Volume: 17 channels is roughly 200 new videos a month, which fits the cost estimate in `ARCHITECTURE.md`.
- Before building autoplay in the app, check YouTube's embedded player policies.
