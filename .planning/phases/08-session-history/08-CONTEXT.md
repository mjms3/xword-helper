# Phase 8: Session History - Context

**Gathered:** 2026-06-09
**Status:** Ready for planning

<domain>
## Phase Boundary

Transform the app from a single ephemeral scratch pad into a multi-session persistent workspace. Users can start a new anagram session without losing previous ones, browse and switch between saved sessions, delete sessions they no longer need, and return to a session after closing the app.

This phase does NOT add dictionary lookup, OCR, undo, or clear-unfixed features. It does NOT add a second navigation destination (no Compose Navigation library) — all new UI lives in bottom sheets and dialogs on the existing single screen.

</domain>

<decisions>
## Implementation Decisions

### Top Bar and Navigation Chrome (new in this phase)
- **D-01:** Add a `CenterAlignedTopAppBar` (Material 3) to the existing single screen. The bar has the app name or a simple title centered, a **history icon** (e.g. `Icons.Default.History`) on one end, and a **settings icon** (e.g. `Icons.Default.Settings`) on the other. This adds ~56dp to the screen height.
- **D-02:** No Compose Navigation library is added. All new UI (history, settings) lives in bottom sheets and dialogs overlaid on `GridScreen`. The app remains single-Activity, single-screen.

### History Bottom Sheet
- **D-03:** Tapping the history icon opens a **ModalBottomSheet** listing saved sessions. Each session row shows:
  - **Auto-label** — word lengths + all letters concatenated (e.g. `7,3 · RTFAESL`). Fixed letters are rendered in `FixedTileGreen` (same green used in the grid); unfixed letters in default text color.
  - **Creation timestamp** — shown below the auto-label in a lighter/secondary text style (e.g. `MaterialTheme.typography.bodySmall` + `onSurfaceVariant`). Timestamp = session creation time (identifies which day's crossword).
- **D-04:** The **active session** is visually distinct from other rows — use a filled/tinted chip, checkmark icon, or `surfaceVariant` row background to indicate "you are here."
- **D-05:** Sessions can be **swiped left to delete** from the history sheet. Standard `SwipeToDismiss` pattern (Compose Foundation).
- **D-06:** Tapping a non-active session switches to it (sets it as the current session) and closes the bottom sheet.

### Settings Dialog
- **D-07:** Tapping the settings icon opens a simple **AlertDialog** (no bottom sheet). The dialog has one control: a number picker or slider for the **maximum number of sessions to store** (e.g. range 3–50, default 10). Exceeding the limit drops the oldest session.
- **D-08:** The session-count setting is persisted in **DataStore Preferences** (a single integer key). This is separate from the Room DB — DataStore for single primitive settings, Room for structured list data.

### Session Creation Flow
- **D-09:** Entering new word lengths in `WordLengthInput` **always creates a new session**. The current session is auto-saved to the history list before the new one starts. No confirmation dialog — the transition is seamless and the session remains accessible in history.
- **D-10:** The `WordLengthInput` placeholder text changes from `"e.g. 7,3"` to `"New session (e.g. 7,3)"` to communicate that submitting word lengths starts a fresh session.
- **D-11:** No separate "New Session" button. Word-length submission is the only session creation trigger.

### Persistence Architecture
- **D-12:** Session data (tiles, word lengths, fixed state, creation timestamp) is persisted in a **Room database**. Each session is one Room entity row; tiles are serialized (e.g. JSON column or a child entity).
- **D-13:** A **`SessionRepository` interface** abstracts storage from the ViewModel. `GridViewModel` calls repository methods — it does not touch Room DAOs directly. Tests use a fake/in-memory repository.
- **D-14:** The repository is wired via a **`ViewModelProvider.Factory` in `MainActivity`**. The factory constructs the Room DB, the DAO, the `SessionRepository` implementation, and injects it into `GridViewModel`. No DI framework (Hilt, Koin) is added.
- **D-15:** `GridViewModel` gains a constructor parameter: `SessionRepository`. The existing default no-arg `ViewModel` construction is replaced by the manual factory.

### Claude's Discretion
- Exact Room entity schema (single entity with serialized tiles vs. parent/child entities).
- Whether tiles are stored as a JSON column (simpler) or a separate `TileEntity` table (more normalized).
- Exact SwipeToDismiss implementation details (Compose Foundation API vs. manual gesture).
- Default session count limit value (10 is a reasonable starting point).
- Exact DataStore key name and file name.
- Auto-label format if word lengths are very long (truncation strategy).

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — v1 requirements including "Session save / restore" in Out of Scope (Phase 8 is a deliberate v1+ extension beyond that boundary)
- `.planning/ROADMAP.md` §Phase 8 — goal statement and success criteria for this phase

### Prior Phase Architecture
- `.planning/phases/02-state-model/02-CONTEXT.md` — MVI reducer pattern; all new intents must follow the same `GridIntent` / `reduce()` shape
- `.planning/phases/07-polish/07-CONTEXT.md` — Material 3 theme (XwordHelperTheme), FixedTileGreen/FixedTileGreenDark colors for fixed-letter rendering in history list

### Existing Code (read before modifying)
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — current ViewModel; gains constructor parameter `SessionRepository`
- `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` — current state; may need session-list and active-session fields
- `app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt` — current entry point; gains `ViewModelProvider.Factory` and Room DB initialization
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — current single screen; gains `CenterAlignedTopAppBar`
- `app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt` — placeholder text change (D-10)
- `app/src/main/kotlin/com/example/xwordhelper/ui/theme/AppColors.kt` — `FixedTileGreen` / `FixedTileGreenDark` for history list label rendering

### Project
- `.planning/PROJECT.md` — Core value (fast, tactile), offline constraint (no network), Play Store target

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `FixedTileGreen` / `FixedTileGreenDark` in `AppColors.kt`: can be reused directly for coloring fixed letters in the history session labels
- `XwordHelperTheme` composable: all new composables (bottom sheet, dialog, top bar) inherit the theme automatically
- `GridViewModel.handleIntent()`: new session-management intents (SwitchSession, DeleteSession, LoadSessions) fit the existing reducer dispatch pattern

### Established Patterns
- MVI: all UI interactions dispatch `GridIntent` subclasses; reducer is a pure function → keep this pattern for session intents
- TDD (red-green-refactor): Wave 0 RED tests for new reducers before implementation
- `UnconfinedTestDispatcher` for ViewModel tests (Phase 2 pattern)
- `ViewModelProvider.Factory` is the project's chosen DI mechanism (no Hilt)

### Integration Points
- `MainActivity.kt`: add Room DB construction and `ViewModelProvider.Factory` here
- `GridScreen.kt`: add `CenterAlignedTopAppBar` and wire history/settings icon click handlers
- `GridViewModel`: add `SessionRepository` parameter; new intents for session operations
- `WordLengthInput.kt`: update placeholder text only

</code_context>

<specifics>
## Specific Ideas

- Session auto-label format: `"{wordLengths.joinToString(",")} · {letters}"` where letters concatenate all tiles left-to-right (no spaces between words). Fixed-letter `AnnotatedString` spans with `SpanStyle(color = FixedTileGreen)`.
- Creation timestamp format: relative for recent (e.g. "Today 11:42") falling back to date for older sessions (e.g. "Jun 8"). Use `DateTimeFormatter` or a simple helper.
- Session count enforcement: when a new session is created and `sessions.size >= maxSessions`, drop the oldest non-active session automatically (no prompt).
- Room entity: a `SessionEntity` with `id: Long` (autoGenerate), `wordLengths: String` (comma-separated), `tilesJson: String` (JSON serialization of tile list), `createdAt: Long` (epoch millis).

</specifics>

<deferred>
## Deferred Ideas

- **Max word length cap** (from STATE.md pending todo): 24dp minimum tile size gives ~11 usable slots on a typical device. Options (scrollable row, lower min, two-row wrap) are not part of Phase 8 scope — note for Phase 9 or a quick task.
- **User-editable session names**: mentioned as an option but adds a text input flow into the history sheet; deferred to keep Phase 8 scope clean.
- **"New Session" dedicated button**: rejected — entering word lengths is the only trigger; no button added.

</deferred>

---

*Phase: 08-session-history*
*Context gathered: 2026-06-09*
