# Phase 2: State Model - Context

**Gathered:** 2026-05-21
**Status:** Ready for planning

<domain>
## Phase Boundary

Build the complete tile data model, `GridUiState`, and `GridViewModel` with MVI intent reducers in pure Kotlin. No Compose, no UI. All logic fully unit-tested. This is the state contract that Phases 3–6 consume — changing it later is expensive.

</domain>

<decisions>
## Implementation Decisions

### Grid State Structure
- **D-01:** `GridUiState` holds a flat `tiles: List<Tile>` — no nested word grouping.
- **D-02:** `GridUiState` also carries `wordRanges: List<IntRange>` pre-computed from `wordLengths: List<Int>`. The ViewModel keeps these in sync; renderers and reducers use `wordRanges` directly without re-deriving.
- **D-03:** Word N's tiles are `tiles[wordRanges[N]]`. Cross-word swaps are flat index swaps — no sublist splitting.

### Tile Data Model
- **D-04:** `Tile(id: Int, letter: Char?, isFixed: Boolean)`. `letter = null` means empty slot. `isFixed = true` only valid when `letter != null`.
- **D-05:** IDs are assigned sequentially from 0 when a grid is built (`SetWordLengths`). IDs restart from 0 on every grid rebuild — no continuity across resets. IDs give Compose `key {}` and compose-dnd a stable handle for animation in Phase 5.

### Intent Model
- **D-06:** Intents sent via `fun handleIntent(intent: GridIntent)`. State exposed as `val uiState: StateFlow<GridUiState>`. No Channel; state transitions are synchronous in Phase 2.
- **D-07:** `GridIntent` sealed class contains exactly:
  - `SetWordLengths(lengths: List<Int>)` — rebuilds grid, resets all tiles and IDs
  - `TypeLetter(index: Int, char: Char)` — sets `tiles[index].letter = char` (new list)
  - `SwapTiles(fromIndex: Int, toIndex: Int)` — swaps tiles at two flat indices (new list, tile IDs travel with their letter+fixed status)
  - `ToggleFixed(index: Int)` — flips `isFixed` at index; no-op if `tiles[index].letter == null`
- **D-08:** Positions passed as flat indices into `tiles`. No `TileCoord(wordIndex, slotIndex)` — matches the flat list structure.

### Reducer Invariants (to encode as tests)
- **D-09:** Swapping always produces a new `List<Tile>` object (immutability test required by success criteria).
- **D-10:** A fixed tile (`isFixed = true`) cannot be swapped — `SwapTiles` involving a fixed tile is a no-op.
- **D-11:** `ToggleFixed` on an empty slot (`letter == null`) is a no-op.

### Claude's Discretion
- Exact field ordering, `data class` vs manual `equals/hashCode`, and internal helper function names.
- Whether `GridUiState` is a `data class` with `copy()` or a value class — use whichever is idiomatic.
- Test fixture helpers (e.g., `tileListOf()` builder) — design freely.

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — INTERACT-01 (swap semantics: swap not push-shift), INTERACT-02/03 (fix/unfix), RELY-01 (orientation retention — state must survive config change, meaning ViewModel must be retained)

### Architecture
- `.planning/ROADMAP.md` §Phase 2 — Success Criteria (4 items, all must be covered by tests), §Phase 5 note (compose-dnd spike requires stable tile IDs)

### Project
- `.planning/PROJECT.md` — Core value, constraints (offline, no network), out-of-scope items (no persistence, no undo in v1)

No external ADRs or specs — all decisions captured above.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `app/src/test/kotlin/com/example/xwordhelper/ExampleViewModelTest.kt` — Establishes the unit test pattern: JUnit4 `@Test`, MockK, Turbine `flowOf().test {}`, `runTest`. Phase 2 ViewModel tests follow this pattern.
- Test dependencies already wired: JUnit4 4.13.2, MockK 1.14.3, Turbine 1.2.1, kotlinx-coroutines-test 1.10.1 (all in `testImplementation`).

### Established Patterns
- Immutability: success criteria explicitly require new list on swap — use `tiles.toMutableList().also { it[a] = it[b]; it[b] = it[a] }.toList()` or similar.
- `StateFlow`: the example test uses `flowOf` + Turbine — the ViewModel's `uiState: StateFlow<GridUiState>` follows the same testable pattern.
- ktlint + detekt enforced — no `@Suppress`, trailing commas required (`.editorconfig` sets `ktlint_standard_trailing-comma-on-call-site = enabled`).

### Integration Points
- `MainActivity.kt` currently holds a placeholder `Placeholder()` composable. Phase 3 will replace this with the grid; Phase 2 introduces no changes to `MainActivity`.
- `GridViewModel` will live at `app/src/main/kotlin/com/example/xwordhelper/` alongside `MainActivity.kt` (or in a `viewmodel/` subpackage — Claude's discretion).

</code_context>

<specifics>
## Specific Ideas

No specific references or "I want it like X" moments — standard MVI pattern is appropriate.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 02-state-model*
*Context gathered: 2026-05-21*
