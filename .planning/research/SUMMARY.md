# Research Summary: v1.1 Smart Input & Word Wrap

**Synthesized:** 2026-06-10
**Sources:** STACK.md, FEATURES.md, ARCHITECTURE.md, PITFALLS.md, PROJECT.md

---

## Stack Additions

No new `build.gradle` entries are needed. All three v1.1 features are covered by the existing BOM.

| Feature | API | Status |
|---------|-----|--------|
| Smart input parsing | Kotlin stdlib `Regex` + `String` APIs | No change needed |
| Word wrap | `FlowRow` from `foundation-layout` (already in BOM) | Available but NOT recommended — see Architecture Decisions |
| Input tooltip | `TooltipBox` / `RichTooltip` from `material3` | Available; `TooltipBox` stable in Material3 1.4.0 (BOM 2026.04.01), no `@OptIn` needed |

**`@OptIn` note:** STACK.md flagged `@ExperimentalLayoutApi` for `FlowRow`. However, ARCHITECTURE.md recommends against using `FlowRow` for this use case (see Architecture Decisions). If `FlowRow` is ever used, per-call-site `@OptIn(ExperimentalLayoutApi::class)` is preferred over a module-wide suppression.

**`@ExperimentalMaterial3Api` note:** `TooltipBox` was promoted to stable in Material3 1.4.0. No opt-in required against BOM 2026.04.01.

---

## Feature Table Stakes

### Smart Input Parsing

- Pure letters accepted (`"decanters"` → 9 tiles, single word, pre-filled)
- Comma-separated letter groups accepted (`"cats,dog"` → 4+3 tiles, pre-filled)
- Space-separated letter groups accepted (`"CATS dog"` → treated identically to comma)
- Numeric-only input still works (`"7,3"` → existing behaviour, no regression)
- Letters placed into tiles left-to-right, word-by-word; surplus letters silently discarded
- Input normalised to uppercase at parse time; tiles always display uppercase
- Input field accepts letters, digits, commas, and spaces only; all other characters filtered silently
- Edge cases that must not crash: empty input, all-whitespace, leading/trailing delimiters (strip phantom words), repeated delimiters (collapse), `0` or negative in numeric form (reject with inline error)

### Tile Pre-fill

- Pre-filled tiles are unfixed by default; user can drag immediately
- Pre-fill must not overwrite fixed tiles — skip fixed slots, advance to next open slot
- Pre-fill must respect word boundaries (`wordRanges`); letters for word 2 never spill into word 1's slots
- Pre-fill dismisses keyboard if all slots are filled; leaves keyboard open if tiles remain empty
- Pre-fill uses a single atomic state update (`PrefillTiles` intent), not N sequential `TypeLetter` intents

### Word Wrap

- A word that exceeds screen width renders as multiple visual rows; no horizontal scroll
- Continuation rows are visually tighter than inter-word gaps, making the word boundary obvious
- `wordRanges` in the data model is NOT changed — wrap is purely visual/layout, one `IntRange` per logical word
- Tile indices remain flat and globally unique; drag-and-drop works correctly across wrapped rows
- All tiles within one word (across all continuation rows) are the same size
- Word boundary gaps appear between words, not at wrap points within a word
- `DragAndDropContainer` wraps the entire multi-row `Column`; it is not moved inside the per-word loop

### Input Tooltip

- Tapping the info icon opens a dialog showing supported formats with concrete examples
- Dialog dismisses on tap outside; not auto-dismissed after 1 second (user needs time to read)
- Info icon is positioned as a trailing icon in `OutlinedTextField`, not over the tile grid
- `contentDescription = "Show input format help"` required on the `IconButton` for TalkBack
- Do NOT use `PlainTooltip` — its 200dp max width is too narrow for a multi-format example list

---

## Architecture Decisions

### 1. Parser location: `ui/ParseSmartInput.kt`, not the ViewModel

The existing `parseWordLengths()` lives in `ui/ParseWordLengths.kt` as a pure `internal` function. The new smart parser follows the same pattern. Parsing is UI-layer responsibility: the composable converts raw text to typed data and dispatches typed intents. The ViewModel never sees raw strings. The new parser returns `ParsedInput(wordLengths: List<Int>, initialLetters: List<List<Char?>>)`.

Add `ParseSmartInput.kt` as a new file; migrate call sites; then remove `ParseWordLengths.kt`. Do not modify the old parser in place — this keeps the existing 9 `ParseWordLengthsTest` cases as an explicit regression suite during transition.

### 2. Pre-fill plumbing: two separate intents (`SetWordLengths` then `PrefillTiles`)

Do NOT extend `SetWordLengths` to carry letters. `handleSetWordLengths` handles grid structure and async session persistence. Pre-fill is a second, distinct concern dispatched immediately after `SetWordLengths`. Because `SetWordLengths` updates state synchronously (the coroutine only handles persistence), the `PrefillTiles` intent dispatched on the very next line sees the freshly-built empty tile list. No race condition.

`PrefillTiles` must be added to `isTileModifyingIntent()` so pre-filled tiles are auto-saved. After filling, cursor advances to the first empty slot in the same state update.

### 3. Word wrap: manual row chunking, NOT `FlowRow`

`FlowRow` creates a circular dependency: tile size depends on how many tiles fit per row, which depends on tile size. Manual chunking avoids this: `BoxWithConstraints` computes `tileSizeDp` first (from `wordLengths.maxOrNull()`, unchanged from v1.0); then `computeRowChunks(wordLength, tileSizeDp, gap, maxWidth)` derives how many tiles fit per row. Each chunk renders as a plain `Row` inside a `Column` per word.

`computeRowChunks` is a pure function, fully unit-testable on JVM. The tile size formula is unchanged; `coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)` already handles the "word too long" case: when `rawTileSize < TILE_MIN_SIZE`, tiles clamp and the word wraps naturally.

Introduce `CONTINUATION_ROW_SPACING = 4.dp` (tighter than `WORD_ROW_SPACING`) so continuation rows are visually grouped within their word. Slight start-padding on continuation rows reinforces this visual grouping.

### 4. Tooltip approach: `AlertDialog`, not `TooltipBox`

`TooltipBox` with `enableUserInput = true` intercepts long-press events. If ever misplaced near the tile grid, it conflicts with the double-tap fix gesture. An `AlertDialog` is modal, fully contained, cannot conflict with pointer events on tiles, and fits multi-line format examples without width constraints. State (`tooltipVisible`) lives in `WordLengthInput` composable as pure UI state with no ViewModel involvement.

---

## Watch Out For

These five pitfalls cut across multiple phases and affect every plan author.

**1. Pre-fill overwrites fixed tiles (HIGH risk)**
`handleTypeLetter()` writes unconditionally. Any pre-fill path including looped `TypeLetter` dispatches will clobber fixed letters. The `PrefillTiles` reducer must check `tile.isFixed` for every write and skip fixed slots. Write the test asserting this before implementing.

**2. N Room writes for N pre-filled letters (HIGH risk)**
If pre-fill is implemented as N sequential `TypeLetter` intents, `isTileModifyingIntent()` fires `saveCurrentSession()` N times. Use a single `PrefillTiles` intent for one atomic state update and one save.

**3. `wordRanges` must never encode continuation rows (HIGH risk)**
Word wrap must remain a purely visual/layout concern. Storing wrap break-points in `wordRanges` (e.g. splitting `0..14` into `0..9` and `10..14`) breaks `SwapTiles` index arithmetic and session restore. One `IntRange` per logical word, always.

**4. `isTileModifyingIntent()` must be updated for the new intent (HIGH risk)**
Omitting `PrefillTiles` from this predicate means pre-filled tiles are never saved to the session. This is silent — no compile error. Write the test first: assert that `PrefillTiles` triggers `saveCurrentSession()` via mock repository.

**5. detekt `ReturnCount` blocks commits on the new parser (HIGH risk)**
A multi-branch token classifier will exceed detekt's `ReturnCount` limit if written as `if/return` chains. Use a `when` expression and extract token classification into a named `classifyToken(token: String): TokenType` function. Named constants for all magic numbers. Verify with `./gradlew ktlintCheck detekt` before the first commit.

---

## Build Order

Dependencies determine sequencing. The parser is prerequisite for everything; phases 2-4 can proceed in any order after it.

### Phase 1 — Parser foundation (blocks phases 2 and 4)

Create `ui/ParseSmartInput.kt` with `ParsedInput` data class and `parseSmartInput()` function. Cover all supported formats, edge cases, and the 9 existing `ParseWordLengthsTest` regression cases in `ui/ParseSmartInputTest.kt`. No ViewModel or composable changes yet.

Rationale: Pure JVM unit tests give the fastest feedback on the most combinatorially complex piece. Nothing else can be correctly wired until parsing is verified.

### Phase 2 — Pre-fill plumbing (unblocked after Phase 1)

Add `GridIntent.PrefillTiles`, `handlePrefillTiles` reducer, add intent to `isTileModifyingIntent()`, update `GridScreen.onWordLengthsSubmitted` to dispatch both intents. Unit tests: fixed-tile guard, word-boundary assertions, cursor placement after fill.

Rationale: Self-contained ViewModel change with no layout work. Can be built independently of Phase 3.

### Phase 3 — Word wrap layout (independent of Phase 2)

Create pure `computeRowChunks()` function with unit tests. Modify `TileGrid` in `GridScreen.kt`: replace single `Row` per word with a `Column` of chunked `Row`s. Add `CONTINUATION_ROW_SPACING` constant. Manual device test required: 15-letter word wraps correctly; drag-and-drop works across all rows; `DragAndDropContainer` still wraps the entire `Column`.

Rationale: Layout-only change; does not touch the ViewModel or parser. Builds on existing `BoxWithConstraints` + `tileSizeDp` pattern without changing the formula.

### Phase 4 — Tooltip (unblocked after Phase 1)

Add trailing `IconButton` to `OutlinedTextField` in `WordLengthInput.kt`. Add `FormatGuideDialog` (inline or extracted). Update placeholder text to hint at new smart input formats. `contentDescription` on the icon button is required; verify with TalkBack.

Rationale: Pure UI addition, no ViewModel dependency. Low risk, low effort. Depends on Phase 1 only to know what formats to list in the dialog.

---

## Confidence Assessment

| Area | Confidence | Notes |
|------|------------|-------|
| No new dependencies required | HIGH | All features map to existing BOM APIs; verified against official docs |
| Parser location and return type | HIGH | Direct codebase inspection; consistent with established `ui/Parse*.kt` pattern |
| `PrefillTiles` as separate intent (no race condition) | HIGH | `handleSetWordLengths` source read; state update synchronous, persistence async |
| Manual row chunking over FlowRow | HIGH | Circular tile-size dependency confirmed analytically; compose-dnd ghost is layout-agnostic |
| compose-dnd 0.4.0 drag ghost across wrapped rows | MEDIUM | Inferred from library architecture; unverified on device with multi-row layout — smoke-test required in Phase 3 |
| `AlertDialog` for tooltip | HIGH | Stable API; avoids gesture conflicts; fits multi-line content |
| Edge case coverage in parser | MEDIUM-HIGH | Comprehensive decision table in FEATURES.md; unusual combinations extrapolated from adjacent tools |

**Gaps to address before planning:**
- Maximum word length limit for parser guard: decide the cap (26 suggested) before Phase 1
- `_` wildcard syntax for blank tile pre-fill: present in ARCHITECTURE.md but absent from FEATURES.md table stakes — confirm inclusion or exclusion before Phase 1 test writing
- `TooltipBox` vs `AlertDialog` final call: both defensible; resolve in Phase 4 plan before implementation

---

## Sources (aggregated)

- Compose Material 3 release notes — 1.4.0 stable: https://developer.android.com/jetpack/androidx/releases/compose-material3
- Flow layouts in Compose (FlowRow): https://developer.android.com/develop/ui/compose/layouts/flow
- Tooltip component guide: https://developer.android.com/develop/ui/compose/components/tooltip
- Compose Foundation release notes — 1.11.x: https://developer.android.com/jetpack/androidx/releases/compose-foundation
- compose-dnd GitHub: https://github.com/MohamedRejeb/compose-dnd
- ProAndroidDev — Tooltips in Compose Material 3: https://proandroiddev.com/tooltips-in-compose-material-3-14b49cbaf4dd
- Codebase direct inspection: `GridIntent.kt`, `GridViewModel.kt`, `GridScreen.kt`, `ParseWordLengths.kt`, `TileCard.kt`, `TileGridInput.kt`, `GridUiState.kt`, `libs.versions.toml`, `detekt.yml`
