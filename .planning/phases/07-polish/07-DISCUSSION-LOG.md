# Phase 7: Polish - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-08
**Phase:** 07-polish
**Areas discussed:** Dark mode approach, Touch targets + font scaling, Orientation edge cases, Offline verification scope

---

## Dark Mode Approach

| Option | Description | Selected |
|--------|-------------|----------|
| Static light/dark schemes | Define lightColorScheme/darkColorScheme in Kotlin, pick with isSystemInDarkTheme(). Works all Android versions. | |
| Material 3 dynamic color | Android 12+ uses wallpaper-extracted palette; static fallback for older. The "correct" Material You approach. | ✓ |
| Minimal — fix the manifest | Switch manifest theme to DayNight. MaterialTheme inherits system colors automatically. Least code. | |

**User's choice:** Material 3 dynamic color (with static fallback for pre-Android 12)
**Notes:** Dynamic color on API 31+, static lightColorScheme/darkColorScheme fallback below.

---

## FixedTileGreen in Dark Mode

| Option | Description | Selected |
|--------|-------------|----------|
| Darker green for dark mode | Complementary dark-mode variant e.g. Material green-800 (0xFF2E7D32). | ✓ |
| Same color both modes | Keep 0xFFC8E6C9. Will look washed out on dark backgrounds. | |
| Use Material 3 color token | Map to tertiaryContainer — auto-adapts but may not be green. | |

**User's choice:** Darker green for dark mode (separate FixedTileGreenDark constant)
**Notes:** Selected via isSystemInDarkTheme() at composable level, not via Material 3 token (to preserve intentional green meaning).

---

## Touch Targets (APPEAR-03)

| Option | Description | Selected |
|--------|-------------|----------|
| minimumInteractiveComponentSize() | Compose built-in: invisible padding expands touch area to 48dp. Visual tile unchanged. | ✓ |
| Raise TILE_MIN_SIZE to 48dp | Visual + touch = 48dp. But 10-letter word needs 480dp+ — requires scroll or word cap. | |
| Leave as-is | Accept sub-48dp targets for long words. Document as v1 limitation. | |

**User's choice:** minimumInteractiveComponentSize() — touch area expands invisibly, visual stays calculated size
**Notes:** Preserves D-09 (no horizontal scroll). Touch areas may overlap on dense grids — closest tile wins.

---

## Font Scaling (APPEAR-02)

| Option | Description | Selected |
|--------|-------------|----------|
| Proportional to tile size | fontSize = (tileSizeDp * 0.5).sp, clamped to 10sp–22sp. | ✓ |
| Step-based | Switch fixed sizes at known breakpoints (e.g. 20sp > 40dp, 14sp > 28dp). | |
| Keep 20sp, raise TILE_MIN_SIZE | Increase min tile size to fit 20sp. Requires overflow handling for long words. | |

**User's choice:** Proportional to tile size — fontSize computed from tileSizeDp
**Notes:** `TileCard` needs a `fontSize: TextUnit` parameter instead of hardcoded 20.sp.

---

## Orientation Edge Cases (RELY-01)

### Keyboard re-appears after rotation

| Option | Description | Selected |
|--------|-------------|----------|
| Fix it — keyboardRequested flag in ViewModel | Add boolean to GridUiState; only SetWordLengths sets it true. LaunchedEffect keys off this flag. | ✓ |
| Fix it — rememberSaveable key trick | Store "keyboard already shown" in rememberSaveable. Survives rotation; LaunchedEffect sees it as already-true. | |
| Leave it | Minor UX annoyance, not functional bug. | |

**User's choice:** Fix via keyboardRequested flag in GridUiState/GridViewModel

### WordLengthInput text field state

| Option | Description | Selected |
|--------|-------------|----------|
| Fix with rememberSaveable | One-line change. Text field content survives rotation. | ✓ |
| Leave it — grid state is preserved | Grid survives. Text field content after submit doesn't matter. | |

**User's choice:** Fix with rememberSaveable

---

## Offline Verification (RELY-02)

| Option | Description | Selected |
|--------|-------------|----------|
| Manifest assertion test | Unit test parses AndroidManifest.xml, asserts no INTERNET permission. Catches future regressions. | ✓ |
| Manual only — airplane mode on device | Run with airplane mode; document in UAT file. No automated test. | |
| Both — test + manual UAT step | Automated manifest test + human-verify checkpoint. | |

**User's choice:** Manifest assertion test (unit test in src/test/)
**Notes:** No network code exists — already architecturally offline. Test is purely a regression guard.

---

## Claude's Discretion

- Exact static fallback colors for lightColorScheme/darkColorScheme
- Whether XwordHelperTheme lives in ui/theme/Theme.kt or inline in MainActivity
- Font-scaling formula constants (adjust if device testing reveals legibility issues)
- Test method name and XML parsing approach for manifest test

## Deferred Ideas

None — discussion stayed within phase scope.
