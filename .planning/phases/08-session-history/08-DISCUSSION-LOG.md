# Phase 8: Session History - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-09
**Phase:** 08-session-history
**Areas discussed:** Session switching UI, Session identity and display, New session creation flow, Persistence mechanism

---

## Session Switching UI

| Option | Description | Selected |
|--------|-------------|----------|
| Bottom sheet / modal | Bottom sheet opened via top bar history icon | ✓ |
| Dedicated history screen | Second screen via Compose Navigation | |
| Inline chip/tab row | Persistent tabs above/below grid | |
| Swipe between sessions | HorizontalPager navigation | |

**User's choice:** Bottom sheet accessed via a top bar. Also requested a settings button on the top bar with a single setting: "number of history items to store."

### Top Bar follow-up

| Option | Description | Selected |
|--------|-------------|----------|
| Add a minimal CenterAlignedTopAppBar | Standard Material 3 top bar, history + settings icons | ✓ |
| Floating action icons only | Icons over top corners, no app bar | |
| Icons below word-length input | Row of icons below WordLengthInput | |

**User's choice:** CenterAlignedTopAppBar.

### Settings UI follow-up

| Option | Description | Selected |
|--------|-------------|----------|
| Simple dialog | AlertDialog with number picker | ✓ |
| Bottom sheet | Second modal bottom sheet | |
| Full screen | Dedicated settings screen | |

**User's choice:** Simple dialog.

---

## Session Identity and Display

| Option | Description | Selected |
|--------|-------------|----------|
| Auto-label: word lengths + letters | e.g. "7,3 · RTFAESL" | ✓ |
| Timestamp only | Date/time only | |
| User-editable name | User names each session | |
| Sequential number | Session 1, Session 2, etc. | |

**User's choice:** Auto-label with word lengths + letters. Fixed tiles should be colored differently (green, same as grid). Timestamp shown below auto-label in a lighter color. Timestamp = creation time (to identify which day's crossword).

### Active session display

| Option | Description | Selected |
|--------|-------------|----------|
| Highlighted row with checkmark/filled chip | Filled/tinted row to indicate "you are here" | ✓ |
| Not shown — history is only past sessions | Active session excluded from list | |
| First item, marked 'Current' | Always at top, labeled "Current" | |

**User's choice:** Highlighted row with checkmark or filled chip.

### Fixed letter style

| Option | Description | Selected |
|--------|-------------|----------|
| Green text for fixed letters | FixedTileGreen color on fixed letters | ✓ |
| Bold or underlined | Bold/underline instead of color | |
| Square brackets | e.g. RT[F]AE[SL] | |

**User's choice:** Green text.

### Deletion

| Option | Description | Selected |
|--------|-------------|----------|
| Swipe to delete | Swipe left removes session | ✓ |
| Long-press delete | Long-press for delete option | |
| View-only | No deletion, managed by count limit only | |

**User's choice:** Swipe to delete.

---

## New Session Creation Flow

| Option | Description | Selected |
|--------|-------------|----------|
| Always creates a new session | Word-length submission auto-saves current and starts fresh | ✓ |
| Replaces current session (old behavior) | Overwrites without saving | |
| Prompt: save current first? | Dialog before clearing | |

**User's choice:** Always creates a new session. Requested a visual hint to clarify this behavior (placeholder text in the word-length input field).

### Help hint

| Option | Description | Selected |
|--------|-------------|----------|
| Placeholder text | "New session (e.g. 7,3)" in the input | ✓ |
| Caption text below input | Static text below WordLengthInput | |
| One-time tooltip/snackbar | First-use only | |

**User's choice:** Placeholder text.

### New Session button

| Option | Description | Selected |
|--------|-------------|----------|
| Word lengths only — no separate button | Existing input is the trigger | ✓ |
| Add a '+' / New button to the top bar | Dedicated button | |

**User's choice:** Word lengths only.

---

## Persistence Mechanism

| Option | Description | Selected |
|--------|-------------|----------|
| Room database | Structured SQLite, repository pattern | ✓ |
| DataStore (Proto or Preferences) | Typed key-value, coroutine-native | |
| SharedPreferences / JSON file | No new dependencies | |

**User's choice:** Room database.

### Architecture

| Option | Description | Selected |
|--------|-------------|----------|
| Repository pattern | SessionRepository interface, fake for tests | ✓ |
| ViewModel calls storage directly | ViewModel injects DAO | |

**User's choice:** Repository pattern.

### DI / wiring

| Option | Description | Selected |
|--------|-------------|----------|
| ViewModelProvider.Factory in MainActivity | Manual factory, no DI library | ✓ |
| Hilt | Hilt + KSP + @HiltViewModel | |
| Application-scoped singleton | Custom Application class | |

**User's choice:** ViewModelProvider.Factory in MainActivity.

### Settings persistence

| Option | Description | Selected |
|--------|-------------|----------|
| SharedPreferences | One-line read/write, no dependency | |
| DataStore Preferences | Coroutine-native, modern | ✓ |
| Room (settings table) | All in one DB | |

**User's choice:** DataStore Preferences.

---

## Claude's Discretion

- Exact Room entity schema (single entity with serialized tiles vs. child entities)
- Tile serialization approach (JSON column vs. separate TileEntity table)
- SwipeToDismiss implementation details
- Default session count limit value
- DataStore key and file names
- Auto-label truncation strategy for very long word lengths

## Deferred Ideas

- Max word length cap (STATE.md pending todo) — defer to Phase 9 or a quick task
- User-editable session names — out of scope for Phase 8
- Dedicated "New Session" button — rejected in favor of word-length-only trigger
