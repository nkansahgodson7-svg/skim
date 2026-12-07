# Skim: Design

Reference: an interactive HTML mock lives in `mock-frontend/` on the dev laptop (gitignored, not part of the repo). This document is the source of truth; the mock only shows how it feels.

## Principles

- Built on Material 3 foundations: theme, accessibility semantics, system behaviors (back, pull to refresh, font scaling, dark mode). The look is custom: card stack, filter pills and a floating dock are custom composables, not stock M3 components.
- Visual and quick to scan, like a social feed, but honest: always show the source, label AI text, link to the original.
- One emphasized thing per screen. In the Digest it is the first card (yellow). In Videos it is the video.
- No decoration for its own sake. No gradients, glows, glassmorphism or blur, sparkle icons, emoji as icons, mascots or cartoon illustrations. Text over video sits on a solid translucent dark panel, never on a gradient.

## Laws of UX applied

| Law | Decision |
|---|---|
| Jakob's Law | Bottom navigation, system back, pull to refresh, share sheet |
| Hick's Law | Three tabs only (Digest, Videos, Saved). No onboarding quiz |
| Miller's Law | Digest is capped at 12 stories per day |
| Fitts's Law | Primary actions in the thumb zone (dock, video rail), touch targets at least 48dp |
| Doherty Threshold | Show cached content instantly, refresh in the background |
| Von Restorff | The first Digest card is the only yellow card. In Videos, the video is the only bright thing |
| Serial position | Digest is sorted by importance, then recency, so the most important story is first |

## Tokens

### Color

| Token | Light | Dark | Use |
|---|---|---|---|
| background | `#F3F3F0` | `#0B0B0B` | screens |
| on-surface | `#1A1C1B` | `#E0E3E1` | primary text, focus ring |
| on-surface-variant | `#505A56` | `#BFC9C5` | secondary text, meta |
| outline-variant | `#E2E2DD` | `#2A2A2A` | dividers |
| accent | `#FFE500` | `#FFE500` | selected pill, hero card, tag pill, active dock tab, primary button |
| on-accent | `#111111` | `#111111` | text and icons on accent |
| accent-soft | `#FFF3A6` | `#4A4300` | banners, progress track |
| on-accent-soft | `#2E2900` | `#FFF1A0` | text on accent-soft |
| card-dark | `#202020` | `#222222` | cards that have an image, video panel |
| card-light | `#E9E9EC` | `#38393B` | text-only cards, inactive filter pills |
| on-card-light | `#161616` | `#F2F2F2` | text on card-light |
| dock | `#000000` | `#000000` | bottom dock (white icons) |
| skeleton | `#E6E6E1` | `#333333` | loading placeholders |
| error | `#B3261C` | `#F2B8B5` | errors (use sparingly) |

One accent color. Accent is a fill only. Never use it as text or as a thin line on a light background (it fails contrast). Focus rings use on-surface. The dark theme values are hand-picked, not generated; check contrast again when implementing.

Topic cover colors (shown when an image fails to load): Models `#CDE8E6`/`#00696B`, Startups `#DCE3F1`/`#3A4F7A`, Security `#F1E2C8`/`#7A5300`, Gadgets `#EBDDE4`/`#7A3F5C`, Dev `#E1E8D2`/`#4A6020`, Other `#E4E8E6`/`#505A56` (background / icon).

### Type

One sans family. Roboto (Material default) unless we bundle another before M3; decide then. Weights 400, 500, 600, 700. Sizes in sp: screen title 28/34 (700), hero headline 28/34 (700), card headline 20/26 (600), text-only card headline 22/28 (600), video headline 17/22 (600), body and summary 14/20, meta and label 12/16, detail headline 28/34 (700), detail body 16/26. Never fix sizes in dp; text must scale. Headlines stop growing at 1.3x the default size when the system font scale is larger (body text keeps scaling). At a font scale of 1.5 or more, hide the date line under the screen title.

### Shape, spacing, elevation

8dp grid. Cards 28dp radius with 16dp padding, 12dp between cards, 16dp from the screen edge. Media inside cards 20dp. Pills (filters, tags) fully rounded. Dock 32dp radius. Borders and tonal surfaces instead of shadows.

### Icons

Material Symbols only, stroke style, 24dp. Icon-only buttons need a content description. The tag pill's "#" is text, not an icon.

## Navigation

A floating dock, centered, 16dp above the bottom edge: black pill, three tabs. The selected tab expands into an accent pill with its label (icon and text); the other two show the icon only. Every tab has a content description and is at least 48dp. Content scrolls under the dock; lists leave 92dp of bottom padding.

## Screens

1. **Digest**: header with the title, the date and the story count (for example "Monday 7 December · 12 stories"), and a search button. Under it a row of filter pills (All, Models, Startups, Security, Gadgets, Dev); the selected pill is accent and bold. Then the feed, capped at 12, sorted by importance then recency. Card types:
   - **Hero** (first card only): accent background, larger headline, up to 4 lines of summary.
   - **Image card**: dark, with the image inset below the text.
   - **Text card**: light, no image, larger headline.
   Every card has: a tag pill with the topic (hidden when the topic is "other"), a bookmark button, the headline, an "AI summary" label above the summary (up to 3 lines), and the source and time. After the last card: "That's everything for today. Next update around 18:00."
2. **Story detail**: large image with back and save buttons on dark translucent circles, source, headline, "AI summary" label and text, a note that the summary is AI-written, and a full-width "Read original on <site>" button pinned at the bottom.
3. **Videos**: a full-screen paged feed, one video per page, snapping into place.
   - Fit mode is the default: the 16:9 video sits at full width near the top of the page, black elsewhere. (A Fill mode that crops the sides exists in the mock; we are not using it.)
   - The video nearest the center plays muted and autoplays; only one player exists at a time. A "Muted" badge and a thin progress line show on the playing video.
   - Tapping the video opens the detail with sound and controls. A bookmark, share and "Watch in landscape" button sit in a rail on the right.
   - Landscape: turns the screen to landscape and fills it with the player, sound on, with an exit button. Back also exits.
   - Over the bottom of the page, a solid translucent dark panel holds the tag, headline, "AI summary" and source.
   - A small "Videos" label sits top left.
4. **Saved**: 3-column grid of thumbnails, video items marked with a play icon.
5. **Settings** (later): topics, notifications, theme, and "Autoplay videos: always, Wi-Fi only, never".

## States (required on every screen)

**Loading**
- Cached content exists: show it immediately with a thin progress indicator at the top. No spinner.
- Nothing cached (first launch): skeleton cards shaped like real cards (two dark cards). Show nothing for the first 100 ms, then the skeleton. Static or very subtle shimmer; respect reduced motion.
- Loading more: small inline spinner at the bottom of the list.

**Empty**
- Digest, nothing new yet: "Nothing new yet. Next update around 18:00." + "Refresh".
- Topic has no items: "No Security stories today." + "Show all topics".
- Search has no matches: "No results for "<word>"." + "Clear search".
- Saved: "Nothing saved yet. Tap the bookmark on any story or video to keep it here." + "Go to Digest".
- No illustrations.

**Failed**
- Offline with cache: show cached items under a banner "You're offline. Showing stories from 09:12." Not blocking.
- Offline, nothing cached: "No connection. Check your network, then try again. Saved stories still open offline." + "Try again".
- Server error: "Couldn't load stories. This is on our end." + "Try again", with automatic retry and backoff in the background.
- Video won't play: "This video can't play here." + "Open in YouTube". Also applies in the landscape player.
- Summary missing: no error and no "AI summary" label. Show the card without a summary.

## Motion

- Video autoplay is off when the system asks for reduced motion; the video then shows its thumbnail with a play button.
- Progress line, skeleton pulse and screen transitions are removed under reduced motion.
- The video feed does not snap under reduced motion.

## Copy rules

Say what happened and what to do. Never blame the user. No "Oops" or exclamation marks. Every button starts with a verb. Always call AI text "AI summary".

## Accessibility

- WCAG AA contrast (4.5:1 for text). Do not rely on color alone: the selected pill and tab also change weight and shape.
- 48dp minimum touch targets. TalkBack labels on all icon buttons, on dock tabs and on images that carry meaning.
- Support system font scaling (check at 200%), dark mode and reduced motion.
- The playing video is announced once as "Playing, muted"; moving to the next video does not read the whole page again.

## Open design items

- Final type family (Roboto or a bundled font).
- Autoplay policy: check YouTube's embedded player rules for autoplay in a feed before building it; add the Wi-Fi-only setting.
- Thumbnails: only about a third of stories have an image today, so most Digest cards are text cards. Fetching `og:image` in `ingest` would fix this.
- Video duration is not available from channel RSS, so cards show no duration.
