---
phase: 03-grid-rendering
plan: 02
subsystem: ui
tags: [compose, tile-card, word-length-input, parse-word-lengths, tdd, kotlin, jetpack-compose]

# Dependency graph
requires:
  - phase: 03-grid-rendering/03-01
    provides: FixedTileGreen color, Tile model, GridUiState model, Wave 0 androidTest suite (GridScreenTest RED)

provides:
  - parseWordLengths(input: String): List<Int>? — internal pure JVM function for GRID-01 parsing
  - TileCard composable — styled letter tile with testTag/contentDescription for test addressability
  - WordLengthInput composable — OutlinedTextField with ImeAction.Done, raw-text onSubmit callback

affects:
  - 03-03 (GridScreenContent needs TileCard and WordLengthInput as children)
  - Wave 0 androidTest GridScreenTest (TileCard testTags and contentDescriptions satisfy test assertions)

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "File-level private vals/consts use SCREAMING_SNAKE_CASE (ktlint property-naming enforcement)"
    - "TDD green: implement production code to satisfy pre-written test cases"
    - "@file:Suppress(MagicNumber) for dp/sp literal constants per detekt convention (matches Phase 2 pattern)"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/ParseWordLengths.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt
  modified: []

key-decisions:
  - "File-level private const val and private val renamed to SCREAMING_SNAKE_CASE to satisfy ktlint property-naming rule — applies to all future composable files in this package"

patterns-established:
  - "Pattern: TileCard dual testTag approach — outer Box gets testTag(\"tile\") for count assertions; inner Box gets testTag(\"tile_${id}\") for per-tile access"
  - "Pattern: contentDescription semantic on outer Box carries fixed/unfixed marker for UI test assertions without connected device color inspection"
  - "Pattern: WordLengthInput holds internal textValue state; caller handles parsing via parseWordLengths (separation of concerns per D-07)"

requirements-completed: [GRID-01, GRID-02]

# Metrics
duration: 3min
completed: 2026-06-02
---

# Phase 03 Plan 02: TDD GREEN — Leaf Composables and Pure Parsing Logic Summary

**parseWordLengths returns List<Int>? from comma-separated input (10 tests GREEN); TileCard renders fixed/unfixed tiles with dual testTag+contentDescription; WordLengthInput is an OutlinedTextField with ImeAction.Done wired to raw-text onSubmit**

## Performance

- **Duration:** 3 min
- **Started:** 2026-06-02T07:31:35Z
- **Completed:** 2026-06-02T07:34:34Z
- **Tasks:** 3
- **Files modified:** 3 (all created)

## Accomplishments

- All 10 ParseWordLengthsTest @Test methods pass (RED -> GREEN for GRID-01 parsing)
- TileCard composable satisfies D-01 through D-04: 6dp rounded corners, 1.5dp outline border, FixedTileGreen for isFixed=true, Color.Transparent for unfixed, letter or empty string rendering
- WordLengthInput composable satisfies D-05 through D-07: OutlinedTextField with ImeAction.Done, label/placeholder from UI-SPEC copywriting, singleLine, raw-text onSubmit

## ParseWordLengthsTest Result

10/10 tests passing. Test class at `app/src/test/kotlin/com/example/xwordhelper/ui/ParseWordLengthsTest.kt`.

Cases covered:
- Single number, comma-separated, whitespace-trimmed, zero-dropped, blank (null), whitespace-only (null), non-numeric (null), mixed invalid (null), all-zero/negative (null), trailing comma ignored

## Task Commits

Each task was committed atomically:

1. **Task 1: Implement parseWordLengths pure function** - `c1d6eed` (feat)
2. **Task 2: Implement TileCard composable** - `5d1df82` (feat)
3. **Task 3: Implement WordLengthInput composable** - `e1cf11d` (feat)

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/ui/ParseWordLengths.kt` — internal fun parseWordLengths: split on comma, mapNotNull trim/toIntOrNull, filter positive, ifEmpty null
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — @Composable with size: Dp, outer Box testTag("tile") + semantics contentDescription "fixed"/"unfixed", inner Box testTag("tile_${id}"), FixedTileGreen/Transparent background, 6dp corners, 1.5dp border
- `app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt` — @Composable OutlinedTextField with local textValue state, ImeAction.Done, onDone -> onSubmit(textValue), testTag("word_length_input")

## Decisions Made

- File-level private const val / private val renamed to SCREAMING_SNAKE_CASE to satisfy ktlint property-naming rule. The plan used PascalCase (`TileCornerRadius`, `InputLabel`, etc.) but ktlint enforces screaming snake case for compile-time constants and top-level vals. Applied to both TileCard.kt and WordLengthInput.kt.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Renamed file-level private constants to SCREAMING_SNAKE_CASE (Task 2)**
- **Found during:** Task 2 (TileCard composable implementation)
- **Issue:** Plan prescribed PascalCase names (`TileCornerRadius`, `TileBorderWidth`, `FixedTileMarker`, `UnfixedTileMarker`) but ktlint property-naming rule requires SCREAMING_SNAKE_CASE for vals that cannot change
- **Fix:** Renamed to `TILE_CORNER_RADIUS`, `TILE_BORDER_WIDTH`, `FIXED_TILE_MARKER`, `UNFIXED_TILE_MARKER` in TileCard.kt
- **Files modified:** app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
- **Verification:** `./gradlew ktlintFormat` passed without violations; `ktlintCheck detekt compileDebugKotlin` all green
- **Committed in:** 5d1df82 (Task 2 commit)

**2. [Rule 1 - Bug] Renamed file-level private constants to SCREAMING_SNAKE_CASE (Task 3)**
- **Found during:** Task 3 (WordLengthInput composable implementation)
- **Issue:** Plan prescribed PascalCase names (`InputLabel`, `InputPlaceholder`, `InputTestTag`) — same ktlint rule as Task 2
- **Fix:** Renamed to `INPUT_LABEL`, `INPUT_PLACEHOLDER`, `INPUT_TEST_TAG`
- **Files modified:** app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt
- **Verification:** `./gradlew ktlintFormat` passed without violations; `ktlintCheck detekt compileDebugKotlin` all green
- **Committed in:** e1cf11d (Task 3 commit)

---

**Total deviations:** 2 auto-fixed (both Rule 1 - same ktlint naming rule, different files)
**Impact on plan:** Naming-only changes; functional contracts identical to plan specification. No scope creep.

## Issues Encountered

None — all tasks completed without blocking issues. The ktlint naming violations were caught early during ktlintFormat runs and resolved inline before committing.

## androidTest State

`compileDebugAndroidTestKotlin` still fails ONLY on:
```
Unresolved reference 'GridScreenContent'
```
(7 occurrences across GridScreenTest.kt at lines 28, 44, 61, 84, 102, 104, 120)

This confirms GridScreenTest is still RED — Plan 03 (GridScreenContent composable) is the remaining work to turn it GREEN.

## Test Contract Plan 03 Must Satisfy

Plan 03 must create `GridScreenContent` that:
- Renders `WordLengthInput` at top of screen (testTag "word_length_input" findable)
- Renders rows of `TileCard` items from `wordRanges` (testTag "tile" count = total tiles)
- Per-tile access via testTag "tile_${id}" (e.g., "tile_0", "tile_1")
- Fixed tiles have contentDescription "fixed"; unfixed have "unfixed"
- Tile with letter='A' renders `onNodeWithText("A")`
- IME Done on word_length_input calls onSubmit with raw text
- 24dp Spacer between word rows
- Accepts `GridUiState` and `onEvent(GridEvent)` as parameters

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 02 complete: leaf composables and parsing logic ready for composition
- Plan 03 (GridScreenContent) can immediately consume TileCard and WordLengthInput
- All linting and compilation checks green
- Blocker: minimum tile size on small-screen device (360dp, 10+ letters) has not been validated on hardware — noted in STATE.md blockers

---
*Phase: 03-grid-rendering*
*Completed: 2026-06-02*
