---
plan: 03-03
phase: 03-grid-rendering
status: complete
date: 2026-06-06
commits:
  - b1a0e7e  # feat(03-03): replace Placeholder with GridScreen() in MainActivity
  - 713a400  # feat(03-03): implement GridScreen + GridScreenContent composables
  - 390ad9b  # fix(quick-260606-egy): correct tile-size constants and gap-aware formula
  - f56f4a0  # feat(quick-260606-en8): center TileGrid Column horizontally
---

# Plan 03-03 Summary: Wire GridScreen + Replace Placeholder

## Outcome

Phase 3 complete. App renders the full grid screen on a physical device.

## Tasks Completed

**Task 1 — GridScreen + GridScreenContent**
- `GridScreen.kt` created with `GridScreen` (ViewModel-bound) and `GridScreenContent` (stateless)
- `BoxWithConstraints` tile sizing: `(maxWidth - gaps) / longestWord`, clamped to 24dp–56dp
- Word rows separated by 24dp Spacer; tiles separated by 4dp horizontal arrangement
- `parseWordLengths` null-check enforces silent ignore (D-07)
- `compileDebugAndroidTestKotlin` GREEN — all `GridScreenTest` symbols resolve

**Task 2 — Replace Placeholder**
- `MainActivity.kt` updated: `GridScreen()` inside `MaterialTheme {}`; `Placeholder` removed
- `assembleDebug` GREEN

**Task 3 — Human Verification (physical device)**
- Verified on Ulefone phone (2026-06-06)
- SC-1 PASS: `7,3` → 7-tile row + gap + 3-tile row, all same size, no scroll
- SC-3 PASS: reshaping to `5` rebuilds grid immediately with larger tiles
- D-07 PASS: `abc` input silently ignored
- 10-letter stress test: tiles fit after gap-aware formula fix (quick task 260606-egy)
- Tile rows centered on screen (quick task 260606-en8)
- Fixed-tile color branch verified by androidTest (long-press visual check deferred to Phase 6)

## Decisions Made

- Tile sizing formula updated post-verification: `(maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord`, min 24dp, max 56dp
- Tile rows centered via `Column(horizontalAlignment = Alignment.CenterHorizontally)`
- Effective max word length ~11 chars on this device (24dp floor × tile count > screen width); tracked as Phase 7 todo

## File Tree (ui/)

```
app/src/main/kotlin/com/example/xwordhelper/ui/
├── GridScreen.kt         (new — GridScreen + GridScreenContent + TileGrid)
├── ParseWordLengths.kt
├── TileCard.kt
├── WordLengthInput.kt
└── theme/
    └── AppColors.kt
```

## Requirements Closed

- GRID-01: Text input → parseWordLengths → SetWordLengths intent ✓
- GRID-02: Tile rows rendered with correct sizing, spacing, and centering ✓
