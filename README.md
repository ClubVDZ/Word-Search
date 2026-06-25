# Word Search — Large Print

A free, ad-supported, **accessibility-first** word search game for older adults
(Android). Built to the v1 build spec. The differentiator is not large print
(competitors already do that) — it's **respectful, opt-in ad UX** in a category
whose senior-targeted apps are routinely one-starred for loud, unskippable ads.
This is the clean one.

> Big-letter word search you can actually relax with — no loud pop-up ads, no
> coin traps, no timer stress.

---

## What's implemented (MVP)

| Spec area | Status |
|---|---|
| Core puzzle screen — runtime grid generation, **swipe + tap** selection, found-word highlight | ✅ |
| Text-size control (Large / Larger / Largest) + true **light & dark** themes | ✅ |
| Save / resume on quit, full **offline** play | ✅ |
| 6 themes × 20 puzzles (120 puzzles) | ✅ |
| Rewarded-video hints (Find a word / First letter / Solve a word) + 1 free hint/puzzle | ✅ |
| Opt-in pack unlocks via rewarded video + gentle progression | ✅ |
| Difficulty by grid + word length, never a clock; changeable anywhere | ✅ |
| AdMob with consent (UMP), **muted by default**, interstitials off in v1 | ✅ |
| Clean store listing copy (`STORE_LISTING.md`) | ✅ |

## Tech

- **Kotlin + Jetpack Compose** (Material 3). Native keeps the app small/fast on
  the cheaper devices this audience often uses; no heavy game engine.
- **Runtime grid generation** with a deterministic seed per `puzzleId + difficulty`,
  so a resumed puzzle regenerates identically and we store only word lists.
- **DataStore** for settings + progress. No account, no login.
- **AdMob (play-services-ads)** + **UMP** consent. Audio muted by default;
  rewarded video is the only ad users ever see, and only when they tap a hint.
- Only `INTERNET` / `ACCESS_NETWORK_STATE` permissions (ads only) — nothing else.

## Project layout

```
app/src/main/
├── assets/packs/            6 theme JSONs + manifest.json (word pools only)
├── java/com/clubvdz/wordsearch/
│   ├── data/                models, content repo, DataStore prefs
│   ├── game/                GridGenerator (seeded placement + fill)
│   ├── ads/                 AdManager (rewarded/interstitial), AdUnits
│   ├── ui/
│   │   ├── theme/           colours, scaled typography, light/dark
│   │   ├── components/      WordSearchGrid (canvas), banner, big buttons
│   │   ├── screens/         splash, home, themes, puzzle, complete, settings
│   │   ├── navigation/      NavHost + routes
│   │   └── AppViewModel.kt  game/session state
│   ├── MainActivity.kt
│   └── WordSearchApp.kt
└── res/                     launcher icons, splash theme, strings
```

## Building

Open in **Android Studio** (Koala / 2024.1+) and run the `app` configuration, or:

```bash
./gradlew assembleDebug      # debug APK, always uses AdMob TEST ad units
./gradlew testDebugUnitTest  # grid-generator unit tests
```

Requires the Android SDK (compileSdk 34) and access to Google's Maven repo.

## Before you publish (monetisation checklist)

1. **AdMob account** — create your app + ad units, then replace the placeholder
   ids in `app/build.gradle.kts` (`admobAppId`) and `ads/AdUnits.kt` (`Live`).
   Debug builds keep test ids automatically.
2. Keep **Tier-1 geos** (US/UK/AU/CA) in focus — eCPM and the large-print/English
   positioning are the monetisation lever (plan for ~$0.02–0.05 ARPDAU).
3. Consider an optional **"Remove ads" IAP** later (tip jar — never gate content).
4. Paste the listing copy from `STORE_LISTING.md`; screenshot large text + both
   themes with captions like "Adjustable large print" and "Ads only when you want
   a hint."

## Design guardrails (the moat — do not break)

- No mid-puzzle interstitials, ever. No auto-playing audio ads.
- Rewarded video is opt-in and user-initiated only; return to the exact puzzle
  state afterward, no surprise second ad.
- No coin economy, no streak shaming, no countdown timer, no medical claims.
- Adding content is just dropping a JSON file in `assets/packs/` + the manifest.

## Adding a theme pack

Create `app/src/main/assets/packs/<id>.json`:

```json
{
  "pack": "Birds",
  "id": "birds",
  "emoji": "🐦",
  "puzzles": [
    { "id": "birds-001", "words": ["ROBIN", "SPARROW", "FINCH", "..."] }
  ]
}
```

Give each puzzle ~14 words (mostly ≤7 letters so they fit the 7×7 Very Easy
grid), then list the file in `manifest.json`. No code or art changes needed.
