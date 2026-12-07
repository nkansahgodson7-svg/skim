# Skim: Design

Visual reference (screens on a canvas): https://claude.ai/artifact/XNCWVq2acHecn7x8Si7VkY

## Principles

- Built on **Material 3**. Use stock Compose Material 3 components. Customize only tokens (color, type, shape).
- Visual and quick to scan, like a social feed, but honest: always show the source, label AI text, link to the original.
- No decoration for its own sake. No gradients, glows, glassmorphism, sparkle icons, emoji as icons, mascots or cartoon illustrations.

## Laws of UX applied

| Law | Decision |
|---|---|
| Jakob's Law | Behave like Android apps people know: bottom navigation, system back, pull to refresh |
| Hick's Law | Three tabs only (Digest, Videos, Saved). No onboarding quiz |
| Miller's Law | Digest is capped per day |
| Fitts's Law | Primary actions in the thumb zone, touch targets at least 48dp |
| Doherty Threshold | Show cached content instantly, refresh in the background |
| Von Restorff | One emphasized thing per screen |
| Serial position | Most important items first |

## Tokens

### Color (light)

| Token | Value | Use |
|---|---|---|
| background / surface | `#FBFBF9` | screens |
| on-surface | `#1A1C1B` | primary text |
| on-surface-variant | `#505A56` | secondary text, meta |
| outline-variant | `#DDE2DF` | dividers, borders |
| primary | `#00696B` | main button, links, selected ring |
| primary-container | `#CDE8E6` | selected nav indicator |
| on-primary-container | `#00201F` | text on primary container |
| skeleton | `#E4E8E6` | loading placeholders |
| error | `#B3261C` | errors (use sparingly) |

Dark theme: generate it with Material Theme Builder from seed `#00696B`, and follow the system setting. One accent color only.

Topic cover colors (placeholder art when an item has no image): Models `#CDE8E6`/`#00696B`, Startups `#DCE3F1`/`#3A4F7A`, Security `#F1E2C8`/`#7A5300`, Gadgets `#EBDDE4`/`#7A3F5C`, Dev `#E1E8D2`/`#4A6020` (background / icon).

### Type

Roboto (Material default). Sizes in sp: title 22/28 (500), card headline 16/22 (500), body 14/20, label and meta 12/16, detail headline 24/32 (500), detail body 16/26. Never fix sizes in dp; text must scale.

### Shape, spacing, elevation

8dp grid. Small radius 12dp for chips and media, full radius for buttons. Borders and tonal surfaces instead of shadows.

### Icons

Material Symbols only, stroke style, 24dp. Icon-only buttons need a content description.

## Screens

1. **Digest**: title row with search, topic row (circular topics; the selected one has an accent ring and heavier label), then a feed of cards. Card = source avatar, name and time; 4:3 image (video cards show a play badge with duration); bookmark and share; "Article" or "Video · 12:04" label; headline; 2-line AI summary.
2. **Story detail**: large image with back and save buttons on a dark translucent circle, source, headline, "AI summary" label and text, full-width "Read original on <site>" button at the bottom, small note that the summary is AI-written.
3. **Videos**: same cards with 16:9 images. Tapping plays in the embedded player. If embedding is blocked: "This video can't play here" with an "Open in YouTube" button.
4. **Saved**: 3-column grid of thumbnails, video items marked with a play icon.
5. **Settings** (later): topics, notifications, theme.

## States (required on every screen)

**Loading**
- Cached content exists: show it immediately with a thin progress indicator at the top. No spinner.
- Nothing cached (first launch): skeleton cards shaped like real cards. Show nothing for the first 100 ms, then the skeleton. Static or very subtle shimmer; respect reduced motion.
- Loading more: small inline spinner at the bottom of the list.

**Empty**
- Digest, nothing new yet: "Nothing new yet. Next update around 14:00." + "Refresh".
- Topic has no items: "No Security stories today." + "Show all topics".
- Saved: "Nothing saved yet. Tap the bookmark on any story or video to keep it here." + "Go to Digest".
- No illustrations.

**Failed**
- Offline with cache: show cached items under a banner "You're offline. Showing stories from 09:12." Not blocking.
- Offline, nothing cached: "No connection. Check your network, then try again. Saved stories still open offline." + "Try again".
- Server error: "Couldn't load stories. This is on our end." + "Try again", with automatic retry and backoff in the background.
- Video won't play: "This video can't play here." + "Open in YouTube".
- Summary missing: no error. Show the card without a summary.

## Copy rules

Say what happened and what to do. Never blame the user. No "Oops" or exclamation marks. Every button starts with a verb. Always call AI text "AI summary".

## Accessibility

- WCAG AA contrast (4.5:1 for text). Do not rely on color alone: selected states also change weight and ring thickness.
- 48dp minimum touch targets. TalkBack labels on all icon buttons and images that carry meaning.
- Support system font scaling, dark mode and reduced motion.
