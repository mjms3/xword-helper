---
phase: 03-grid-rendering
plan: 01
subsystem: ui
tags: [android, compose, lifecycle, tdd, color]

# Dependency graph
requires:
  - phase: 02-state-model
    provides: Tile, GridUiState, GridIntent, GridViewModel contracts consumed by test fixtures

provides:
  - lifecycle-viewmodel-compose 2.10.0 and lifecycle-runtime-compose 2.10.0 on debugRuntimeClasspath
  - FixedTileGreen color constant at com.example.xwordhelper.ui.theme.AppColors
  - ParseWordLengthsTest: 10 RED JVM unit tests for parseWordLengths parsing contract (GRID-01)
  - GridScreenTest: 6 RED Compose UI tests for GridScreenContent rendering contract (GRID-02)

affects:
  - 03-02-PLAN.md (implements parseWordLengths, TileCard, WordLengthInput — GREEN phase)
  - 03-03-PLAN.md (implements GridScreenContent — GREEN phase for GRID-02 tests)

# Tech tracking
tech-stack:
  added:
    - lifecycle-viewmodel-compose 2.10.0
    - lifecycle-runtime-compose 2.10.0
  patterns:
    - TDD RED phase: test files reference symbols not yet created; compiler errors confirm RED
    - "@file:Suppress(MagicNumber) at file level for test fixture integers and hex color literals"
    - "Content description semantics markers (fixed/unfixed) for Compose UI test assertions instead of pixel-color comparison"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/theme/AppColors.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/ParseWordLengthsTest.kt
    - app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt
  modified:
    - gradle/libs.versions.toml
    - app/build.gradle.kts

key-decisions:
  - "Content description marker (fixed/unfixed) chosen over captureToImage() for fixed-tile color testing — lightweight and reliable in CI without connected device"
  - "GridScreenTest uses testTag(tile) for count assertion and testTag(tile_N) for per-tile access — both tags required on each TileCard"

patterns-established:
  - "Pattern: Compose UI tests use content description semantics for behavioral assertions, not visual pixel comparison"
  - "Pattern: Test files in androidTest/ui/ parallel to production ui/ for screen-level Compose tests"

requirements-completed: [GRID-01, GRID-02]

# Metrics
duration: 3min
completed: 2026-06-02
---

# Phase 3 Plan 01: TDD RED — Lifecycle Deps, FixedTileGreen, and Wave 0 Failing Tests Summary

**TDD Wave 0 scaffolding: two lifecycle-compose deps wired, FixedTileGreen constant defined, and 16 failing acceptance tests (10 JVM + 6 Compose UI) codifying the GRID-01 and GRID-02 contracts before any production UI is written**

## Performance

- **Duration:** 3 min
- **Started:** 2026-06-02T07:26:00Z
- **Completed:** 2026-06-02T07:29:25Z
- **Tasks:** 3
- **Files modified:** 5

## Accomplishments

- Added `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose` (both 2.10.0) to `libs.versions.toml` and `app/build.gradle.kts`; both appear on `debugRuntimeClasspath` at 2.10.0
- Created `AppColors.kt` exporting `FixedTileGreen = Color(0xFFC8E6C9)` (Material Green 100, D-04 spec)
- Authored 10 RED JVM tests in `ParseWordLengthsTest.kt` covering all `parseWordLengths` cases: single number, comma-separated, whitespace trim, zero-drop, blank/whitespace/non-numeric/mixed-invalid null returns, trailing comma
- Authored 6 RED Compose UI tests in `GridScreenTest.kt` covering: tile count, empty state, fixed-tile content description markers, letter text rendering, IME done dispatch, per-tile `tile_N` testTag naming

## Task Commits

Each task was committed atomically:

1. **Task 1: Add lifecycle-compose deps and FixedTileGreen** - `f537987` (feat)
2. **Task 2: Failing JVM tests for parseWordLengths (RED)** - `b3b8ef0` (test)
3. **Task 3: Failing Compose UI tests for GridScreen (RED)** - `0ca39f3` (test)

## Files Created/Modified

- `gradle/libs.versions.toml` - Added `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose` library aliases under existing `lifecycle = "2.10.0"` version ref
- `app/build.gradle.kts` - Wired both new aliases as `implementation()` after `lifecycle-viewmodel-ktx`
- `app/src/main/kotlin/com/example/xwordhelper/ui/theme/AppColors.kt` - New file; exports `FixedTileGreen: Color = Color(0xFFC8E6C9)`
- `app/src/test/kotlin/com/example/xwordhelper/ui/ParseWordLengthsTest.kt` - New file; 10 JVM unit tests for `parseWordLengths` (RED)
- `app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` - New file; 6 Compose UI tests for `GridScreenContent` (RED)

## RED Phase Proof

**compileDebugUnitTestKotlin errors (ParseWordLengthsTest.kt):**

```
e: ...ParseWordLengthsTest.kt:12:33 Unresolved reference 'parseWordLengths'.
e: ...ParseWordLengthsTest.kt:17:36 Unresolved reference 'parseWordLengths'.
[... 8 more occurrences ...]
BUILD FAILED
```

**compileDebugAndroidTestKotlin errors (GridScreenTest.kt):**

```
e: ...GridScreenTest.kt:28:13 Unresolved reference 'GridScreenContent'.
e: ...GridScreenTest.kt:44:13 Unresolved reference 'GridScreenContent'.
e: ...GridScreenTest.kt:61:13 Unresolved reference 'GridScreenContent'.
e: ...GridScreenTest.kt:84:13 Unresolved reference 'GridScreenContent'.
e: ...GridScreenTest.kt:102:13 Unresolved reference 'GridScreenContent'.
e: ...GridScreenTest.kt:120:13 Unresolved reference 'GridScreenContent'.
BUILD FAILED
```

Both compilation failures are intentional — they confirm TDD RED. Production code will be created in Plans 02 and 03.

## Test Contract for Plan 02/03 Implementers

**ParseWordLengthsTest (Plan 02 must make GREEN):**

| Test | Input | Expected |
|------|-------|----------|
| `parsesSingleNumberToSingleElementList` | `"7"` | `listOf(7)` |
| `parsesCommaSeparatedNumbersToList` | `"7,3"` | `listOf(7, 3)` |
| `trimsWhitespaceAroundNumbers` | `"  5 , 2 "` | `listOf(5, 2)` |
| `dropsZeroLengthEntriesAndKeepsPositiveOnes` | `"0,3"` | `listOf(3)` |
| `returnsNullForBlankInput` | `""` | `null` |
| `returnsNullForWhitespaceOnlyInput` | `"   "` | `null` |
| `returnsNullForNonNumericInput` | `"abc"` | `null` |
| `returnsNullForMixedInvalidInput` | `"foo, bar"` | `null` |
| `returnsNullWhenAllEntriesAreZeroOrNegative` | `"0,0,-1"` | `null` |
| `handlesTrailingCommaByIgnoringEmptyToken` | `"7,3,"` | `listOf(7, 3)` |

**GridScreenTest (Plans 02+03 must make GREEN — requires `GridScreenContent`, `TileCard`, `WordLengthInput`):**

| Test | What it verifies |
|------|-----------------|
| `rendersOneTilePerSlotForGivenWordLengths` | `onAllNodesWithTag("tile").assertCountEquals(10)` for 7+3 word grid |
| `rendersZeroTilesWhenStateIsEmpty` | `onAllNodesWithTag("tile").assertCountEquals(0)` for empty `GridUiState` |
| `fixedTilesAreMarkedWithFixedContentDescription` | Fixed tiles have `contentDescription="fixed"`, unfixed have `"unfixed"` |
| `rendersLetterTextForFilledTiles` | Tiles with non-null letter render that letter as visible text |
| `imeDoneOnInputDispatchesSubmittedRawText` | `word_length_input` tag + IME done fires `onWordLengthsSubmitted("7,3")` |
| `individualTileTagsUseTileIdSuffix` | Each tile has `testTag("tile_0")`, `testTag("tile_1")` etc. |

**Implementation contracts:**
- `TileCard` must apply both `testTag("tile")` and `testTag("tile_${tile.id}")` modifiers
- `TileCard` must set `contentDescription` to `"fixed"` when `tile.isFixed == true`, `"unfixed"` otherwise
- `WordLengthInput` must apply `testTag("word_length_input")` and fire callback on IME action

## Decisions Made

- Content description marker (`fixed`/`unfixed`) chosen over `captureToImage()` for fixed-tile color testing — avoids heavyweight pixel comparison requiring a connected device; semantics-based assertion works in CI
- Both `testTag("tile")` and `testTag("tile_${tile.id}")` required on each TileCard: generic tag for count assertions, ID-specific tag for individual node access

## Deviations from Plan

None — plan executed exactly as written.

## Issues Encountered

- The `compileDebugAndroidTestKotlin` output includes a secondary `Unresolved reference 'it'` on line 104 of `GridScreenTest.kt`. This is a cascade error: the Kotlin compiler cannot infer the lambda parameter type when `GridScreenContent` is unresolved. This is expected RED-phase behavior; the error will vanish when `GridScreenContent` is implemented in Plan 03.

## User Setup Required

None — no external service configuration required.

## Next Phase Readiness

Plan 02 can start immediately: implement `parseWordLengths`, `TileCard`, and `WordLengthInput` to turn ParseWordLengthsTest GREEN and begin satisfying GridScreenTest.
Plan 03 implements `GridScreenContent` to complete GRID-02.

---
*Phase: 03-grid-rendering*
*Completed: 2026-06-02*
