---
phase: 07-polish
plan: "02"
subsystem: ui
tags: [material3, theming, dark-mode, daynight, appcompat, compose]

requires:
  - phase: 07-polish-01
    provides: "XwordHelperThemeTest (RED), TileCardFontScaleTest (RED), ManifestPermissionsTest; AppColors.kt with FixedTileGreenDark"

provides:
  - "XwordHelperTheme composable: dynamic color on API 31+, static light/dark fallback below"
  - "Theme.XwordHelper DayNight Activity theme (AppCompat parent)"
  - "MainActivity wrapped in XwordHelperTheme instead of bare MaterialTheme"
  - "TileCard fontSize: TextUnit parameter (default 20.sp) — unblocks TileCardFontScaleTest compile"
  - "APPEAR-01 satisfied: isSystemInDarkTheme() reports real system state via DayNight Activity theme"

affects: [07-polish-03, 07-polish-04]

tech-stack:
  added:
    - "androidx.appcompat:appcompat:1.7.0 — required for Theme.AppCompat.DayNight.NoActionBar XML style (Theme.Material3.DayNight.NoActionBar not available without explicit XML dependency)"
  patterns:
    - "XwordHelperTheme wraps entire Compose tree at MainActivity.setContent — single theme entry point"
    - "Build.VERSION.SDK_INT >= Build.VERSION_CODES.S gate for dynamic color vs static color scheme"
    - "DayNight Activity theme parent required for isSystemInDarkTheme() to report correct value"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/theme/Theme.kt
    - app/src/main/res/values/themes.xml
  modified:
    - app/src/main/AndroidManifest.xml
    - app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/XwordHelperThemeTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/TileCardFontScaleTest.kt
    - app/build.gradle.kts
    - gradle/libs.versions.toml

key-decisions:
  - "AppCompat DayNight fallback: Theme.Material3.DayNight.NoActionBar not available without explicit XML deps; appcompat:1.7.0 added, Theme.AppCompat.DayNight.NoActionBar used instead"
  - "fontSize: TextUnit added to TileCard with default 20.sp to unblock TileCardFontScaleTest compile; plan 03 passes computed value"
  - "XwordHelperThemeTest restructured to toggle dark mode via MutableState in single setContent call — avoids duplicate setContent IllegalStateException in Robolectric"

patterns-established:
  - "Pattern: Toggle Compose theme state in test via mutableStateOf + runOnIdle/waitForIdle instead of calling setContent twice"

requirements-completed: [APPEAR-01]

duration: 5min
completed: 2026-06-09
---

# Phase 7 Plan 02: Dark/Light Mode Theme Summary

**Material 3 DayNight theming wired: XwordHelperTheme with dynamic color (API 31+) / static fallback, AppCompat DayNight Activity theme, MainActivity using XwordHelperTheme**

## Performance

- **Duration:** 5 min
- **Started:** 2026-06-09T05:55:59Z
- **Completed:** 2026-06-09T06:01:00Z
- **Tasks:** 2
- **Files modified:** 9

## Accomplishments

- Created `XwordHelperTheme` composable in `Theme.kt` selecting `dynamicDarkColorScheme`/`dynamicLightColorScheme` on API 31+ and `darkColorScheme()`/`lightColorScheme()` on older devices, driven by `isSystemInDarkTheme()`
- Created `res/values/themes.xml` with `Theme.XwordHelper` extending `Theme.AppCompat.DayNight.NoActionBar` so `isSystemInDarkTheme()` reports the real system state
- Replaced bare `MaterialTheme {}` in `MainActivity` with `XwordHelperTheme {}`, wiring the full Compose tree to the new theme
- Added `fontSize: TextUnit` parameter to `TileCard` (default `20.sp`) to unblock `TileCardFontScaleTest` compilation; plan 03 will wire the computed value

## Task Commits

Each task was committed atomically:

1. **Task 1: Create XwordHelperTheme composable (Theme.kt)** - `41960ea` (feat)
2. **Task 2: Add DayNight Activity theme + wire MainActivity** - `bfd6164` (feat)

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/ui/theme/Theme.kt` — NEW: XwordHelperTheme composable with dynamic/static branching
- `app/src/main/res/values/themes.xml` — NEW: Theme.XwordHelper extending AppCompat DayNight
- `app/src/main/AndroidManifest.xml` — Updated android:theme to @style/Theme.XwordHelper
- `app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt` — Replaced MaterialTheme with XwordHelperTheme
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — Added fontSize: TextUnit parameter (default 20.sp)
- `app/src/test/kotlin/com/example/xwordhelper/ui/XwordHelperThemeTest.kt` — Fixed test to use single setContent + mutableStateOf toggle
- `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardFontScaleTest.kt` — Removed incorrect explicit assertExists import
- `app/build.gradle.kts` — Added androidx.appcompat dependency
- `gradle/libs.versions.toml` — Added appcompat version and library alias

## Decisions Made

- **AppCompat DayNight fallback:** `Theme.Material3.DayNight.NoActionBar` XML style is not available without an explicit XML resources dependency. Added `androidx.appcompat:1.7.0` and used `Theme.AppCompat.DayNight.NoActionBar` as the parent style — this is the canonical fallback documented in the plan's action section.
- **`fontSize` parameter on TileCard:** Added with default `20.sp` to maintain backward compatibility with all existing call sites while unblocking `TileCardFontScaleTest` compilation. Plan 03 propagates the computed font size.
- **XwordHelperThemeTest single-setContent pattern:** Restructured to toggle dark mode via `mutableStateOf` + `runOnIdle`/`waitForIdle` within a single `setContent` call, avoiding the `IllegalStateException: has already set content` error when calling `setContent` twice on the same test rule.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Fixed TileCardFontScaleTest compile error blocking XwordHelperThemeTest**
- **Found during:** Task 1 verification
- **Issue:** `TileCardFontScaleTest.kt` referenced `fontSize = 12.sp` parameter on `TileCard` which didn't exist yet; explicit `import androidx.compose.ui.test.assertExists` was also unresolved. Both caused `compileDebugUnitTestKotlin` to fail, preventing XwordHelperThemeTest from running.
- **Fix:** Added `fontSize: TextUnit = 20.sp` parameter to `TileCard`; removed the erroneous explicit `assertExists` import from `TileCardFontScaleTest.kt` (it's an extension function in scope via `createComposeRule` import)
- **Files modified:** `TileCard.kt`, `TileCardFontScaleTest.kt`
- **Verification:** `compileDebugUnitTestKotlin` succeeds; XwordHelperThemeTest passes GREEN
- **Committed in:** `41960ea` (Task 1 commit)

**2. [Rule 3 - Blocking] Fixed XwordHelperThemeTest duplicate setContent IllegalStateException**
- **Found during:** Task 1 verification (after compile fix)
- **Issue:** Test called `setContent` twice in the same test method via `backgroundFor(dark=false)` then `backgroundFor(dark=true)` — Robolectric/Compose test rule throws `IllegalStateException: has already set content` on the second call
- **Fix:** Rewrote test to toggle dark mode via `mutableStateOf<Boolean>` inside a single `setContent` call, using `runOnIdle`/`waitForIdle` to trigger recomposition
- **Files modified:** `XwordHelperThemeTest.kt`
- **Verification:** Test passes GREEN with both light and dark background colors captured and asserted unequal
- **Committed in:** `41960ea` (Task 1 commit)

**3. [Rule 3 - Blocking] Fallback to AppCompat DayNight theme parent**
- **Found during:** Task 2 verification
- **Issue:** `Theme.Material3.DayNight.NoActionBar` XML style not available — AAPT resource link error: `resource style/Theme.Material3.DayNight.NoActionBar not found`
- **Fix:** Added `androidx.appcompat:1.7.0` to dependencies and changed `themes.xml` parent to `Theme.AppCompat.DayNight.NoActionBar`; this fallback path was documented in the plan's action section
- **Files modified:** `themes.xml`, `app/build.gradle.kts`, `gradle/libs.versions.toml`
- **Verification:** `assembleDebug` exits 0; DayNight resource linking succeeds
- **Committed in:** `bfd6164` (Task 2 commit)

---

**Total deviations:** 3 auto-fixed (3 blocking)
**Impact on plan:** All three fixes were necessary to reach the plan's acceptance criteria. No scope creep — the AppCompat fallback was anticipated in the plan, the test fixes resolved plan-01 RED-state bugs that blocked compilation.

## Issues Encountered

- `TileCardFontScaleTest` was created in plan 01 as a compile-blocking RED test (intentional — `fontSize` param didn't exist yet). It blocked plan 02's test run entirely. Fixed by adding `fontSize` param to TileCard early (plan 03 job is to wire computed value, not just accept the parameter).
- `XwordHelperThemeTest` had a double-`setContent` design flaw: Robolectric reuses the same Activity across test method invocations, so calling `setContent` twice throws. Restructured to single-composition toggle pattern.
- `GridScreenOrientationTest.settingWordLengthsRequestsKeyboard` remains RED (pre-existing from plan 01, RELY-01 work deferred to plan 04) — this is expected and does not affect plan 02's acceptance criteria.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- `XwordHelperTheme` is the live theme wrapper for the app; plan 03 (touch targets + font scaling) can call `isSystemInDarkTheme()` inside composables and rely on the DayNight configuration being correct
- `TileCard.fontSize` parameter is wired and defaulted — plan 03 only needs to pass computed values from TileGrid
- No blockers for plan 03 execution

---
*Phase: 07-polish*
*Completed: 2026-06-09*

## Self-Check: PASSED

- FOUND: Theme.kt at app/src/main/kotlin/com/example/xwordhelper/ui/theme/Theme.kt
- FOUND: themes.xml at app/src/main/res/values/themes.xml
- FOUND: SUMMARY.md at .planning/phases/07-polish/07-02-SUMMARY.md
- FOUND: commit 41960ea (Task 1)
- FOUND: commit bfd6164 (Task 2)
