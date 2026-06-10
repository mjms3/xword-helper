# Phase 3: Grid Rendering - Context

**Gathered:** 2026-05-31
**Status:** Ready for planning

<domain>
## Phase Boundary

Build the first visible screen: a word-length text field at the top and a static tile grid rendered from `GridViewModel` state below it. No gestures in this phase (letter entry is Phase 4, drag is Phase 5, fix/unfix is Phase 6). The grid must be visually complete — correct structure, correct tile appearance, fixed-tile colour — so Phases 4–6 can add interaction on top without touching layout.

</domain>

<decisions>
## Implementation Decisions

### Tile Visual Design
- **D-01:** Tiles are outlined square cards — a visible border with no background fill (or only a very subtle neutral surface tint). No elevation/shadow. The letter is the focal point; chrome is minimal.
- **D-02:** Corner radius: slightly rounded, 4–8dp. Polished but not bubbly.
- **D-03:** Empty (unfilled) slots look identical to filled tiles except the centre is blank — same border, same size. All slots are always visible.
- **D-04:** Fixed tiles get a light green background fill (keep the outline, add green tint). No lock icon. Matches REQUIREMENTS.md INTERACT-02/03 spec and Phase 2 CONTEXT.md.

### Word-Length Input UX
- **D-05:** Text field positioned at the top of the screen, above the grid.
- **D-06:** Confirmation via IME Done action / Enter key on the soft keyboard. No separate "Apply" button.
- **D-07:** Invalid input (unparseable, zero-length words, blank) is silently ignored — the previous grid stays unchanged. No error message displayed.

### Long-Word Scaling
- **D-08:** Tile size scales to fit the screen width: `tileSize = screenWidth / wordLength` (use the longest word in the grid as the divisor so all rows have the same tile size). Clamp to a sensible minimum so tiny words don't become absurdly large. No horizontal scrolling.
- **D-09:** All tiles in a row are always simultaneously visible — this simplifies Phase 5 drag gesture handling significantly.

### Screen Structure
- **D-10:** No TopAppBar. Screen is word-length field + grid on a plain background — maximum grid space.
- **D-11:** Words are separated by a blank vertical Spacer (16–24dp) between rows. No divider line, no word-number labels.

### Claude's Discretion
- Exact tile size clamping bounds (minimum and maximum dp).
- Whether to use `BoxWithConstraints` or `LocalConfiguration` for screen-width measurement.
- Exact green colour token for fixed tiles (Material green surface variant or a custom colour).
- Padding around the grid and input field.
- Whether the length input uses `OutlinedTextField` or a plain `TextField`.
- Package structure for new composables (e.g. `ui/` subpackage).

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — GRID-01 (word-length input), GRID-02 (tile row per word with gap), APPEAR-03 (48dp minimum touch targets — Phase 7 validates, but Phase 3 must not make it impossible)

### Architecture
- `.planning/ROADMAP.md` §Phase 3 — Success Criteria (3 items, all must be achievable after this phase)
- `.planning/phases/02-state-model/02-CONTEXT.md` — State model contract: `Tile`, `GridUiState`, `GridViewModel`, `GridIntent.SetWordLengths`. Downstream composables consume this directly.

### Project
- `.planning/PROJECT.md` — Core value (fast, tactile), constraints (offline, no network), out-of-scope (no persistence, no dictionary)

No external ADRs or specs — requirements fully captured in decisions above.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — ViewModel to wire via `viewModel()` composable; exposes `uiState: StateFlow<GridUiState>`.
- `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` — `tiles: List<Tile>`, `wordRanges: List<IntRange>`, `wordLengths: List<Int>`.
- `app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt` — `Tile(id, letter?, isFixed)`.
- `gradle/libs.versions.toml` — Compose BOM 2026.04.01, `compose-material3`, `compose-ui`, `activity-compose 1.10.1`, `lifecycle-viewmodel-ktx` all already declared.

### Established Patterns
- MVI: composables collect `uiState` via `collectAsStateWithLifecycle()` or `collectAsState()` and send `GridIntent.*` via `viewModel.handleIntent()`.
- ktlint + detekt enforced — trailing commas required, no magic numbers without `@Suppress`.

### Integration Points
- `MainActivity.kt` currently calls `setContent { Placeholder() }` — Phase 3 replaces `Placeholder()` with the grid screen composable.
- `lifecycle-viewmodel-compose` (or `lifecycle-viewmodel-ktx` + `viewModel()`) will be needed to instantiate `GridViewModel` inside a composable — check whether it's already in `libs.versions.toml` or needs adding.

</code_context>

<specifics>
## Specific Ideas

No specific references or "I want it like X" moments — standard Material 3 Compose patterns are appropriate.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 03-grid-rendering*
*Context gathered: 2026-05-31*
