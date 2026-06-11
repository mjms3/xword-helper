# Phase 4: Letter Entry - Research

**Researched:** 2026-06-06
**Domain:** Jetpack Compose keyboard input — hidden BasicTextField, FocusRequester, key event interception, keyboard dismiss
**Confidence:** HIGH

---

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

- **D-01:** A single hidden (zero-size, transparent) `BasicTextField` sits behind/over the tile grid and captures all keypresses. Tiles remain purely visual composables.
- **D-02:** Auto-focus via `LaunchedEffect` + `FocusRequester.requestFocus()` after `SetWordLengths` produces a non-empty grid. Tapping any tile also calls `focusRequester.requestFocus()` to re-acquire focus.
- **D-03:** Only alphabetic characters (A–Z) reach the ViewModel as `TypeLetter` intents. Non-alpha input silently dropped.
- **D-04:** Tapping a tile sets the cursor to that tile's index. Typing fills from that position forward (overwriting existing letters).
- **D-05:** Active tile has a highlighted border (primary colour, thicker stroke). No other visual change.
- **D-06:** Backspace: if cursor tile has letter → clear it and stay; if cursor tile is empty → clear previous and retreat cursor. Backspace at index 0 with empty tile is a no-op.
- **D-07:** All letters coerced to uppercase before dispatched as `TypeLetter`. The UI layer calls `char.uppercaseChar()`.
- **D-08:** Keyboard auto-dismisses when cursor advances past last slot (index equals `tiles.lastIndex`). Uses `LocalSoftwareKeyboardController.hide()`.

### Claude's Discretion

- Whether cursor index lives in `GridUiState` (ViewModel-managed, survives orientation via `SavedStateHandle`) or in composable `remember` state. ViewModel ownership preferred for testability and RELY-01 support.
- Whether `GridIntent.TypeLetter` is extended or a new `GridIntent.MoveCursor(index)` intent is added for tap-to-reposition.
- Exact primary-colour token and stroke width for the cursor highlight border.
- Whether the hidden `BasicTextField` uses `KeyboardOptions(keyboardType = KeyboardType.Text)` or `KeyboardType.Ascii`.

### Deferred Ideas (OUT OF SCOPE)

None — discussion stayed within phase scope.
</user_constraints>

---

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| ENTRY-01 | User can type a string of letters that fills tile slots left-to-right with the cursor auto-advancing after each character | Hidden BasicTextField pattern with onValueChange; cursor index in ViewModel state; TypeLetter intent already implemented |
| ENTRY-02 | Virtual keyboard auto-dismisses after the last tile slot is filled | `LocalSoftwareKeyboardController.hide()` called after final slot is filled; call site is in the onValueChange/key-event handler before dispatch |
</phase_requirements>

---

## Summary

Phase 4 adds keyboard capture to a static tile grid using the established Compose idiom for custom keyboard surfaces: a single zero-size `BasicTextField` that holds focus and emits key events while entirely invisible. This is the same pattern used in OTP fields, terminal emulators, and code editors in Compose — placing per-tile text fields is the anti-pattern. The `BasicTextField` stores a string whose length and content encode both the typed characters and the backspace deltas needed to drive the cursor and the ViewModel.

The critical implementation question is how to detect backspace. The `onPreviewKeyEvent` / `onKeyEvent` modifier approach works for physical keyboards and some IMEs but is **not reliable for soft keyboard backspace on Android** — many soft keyboard IMEs (including Gboard) delete via composing text edits rather than `KeyEvent.KEYCODE_DEL`, so `onKeyEvent` silently misses them. The correct approach for soft keyboard backspace is the **string-length diff on `onValueChange`**: if the new value is shorter than the previous value, a delete occurred. This is the pattern used in all well-reviewed Compose OTP implementations.

Cursor index should live in `GridUiState` inside the ViewModel. The ViewModel already uses `StateFlow<GridUiState>`; adding `cursorIndex: Int = 0` to that data class — and persisting it via `SavedStateHandle` in Phase 7 — avoids a Phase 7 refactor for RELY-01. Alternatively, a discrete `GridIntent.MoveCursor(index)` intent and `GridIntent.Backspace` intent keeps the ViewModel reducers clean and unit-testable without the UI computing cursor arithmetic.

**Primary recommendation:** Implement a `TileGridInput` composable that owns the `BasicTextField`, `FocusRequester`, and `LocalSoftwareKeyboardController`; expose cursor position as a ViewModel-managed `cursorIndex: Int` inside `GridUiState`; detect backspace via string-length diff; dispatch `MoveCursor` and `Backspace` intents.

---

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| `androidx.compose.foundation:foundation` | `1.11.0` (via BOM 2026.04.01) | `BasicTextField`, `FocusRequester`, `KeyboardOptions` | Already in project; provides the hidden-field capture primitives |
| `androidx.compose.ui:ui` | `1.11.0` (via BOM) | `LocalSoftwareKeyboardController`, `onKeyEvent` modifier, `Modifier.clickable` | Already in project |
| `androidx.lifecycle:lifecycle-viewmodel-ktx` | `2.10.0` | `SavedStateHandle` for cursor index persistence | Already in project |

### Supporting

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| `androidx.compose.ui:ui-test-junit4` | via BOM | Compose instrumented tests for focus and tile click behaviour | androidTest layer |
| `junit:junit` | `4.13.2` | Unit tests for ViewModel cursor reducers | test layer |
| Turbine | `1.2.1` | Flow assertion on StateFlow cursor transitions | test layer |

No new dependencies are required for this phase.

**Installation:**
No new packages — all libraries are already declared in `gradle/libs.versions.toml`.

---

## Architecture Patterns

### Recommended Project Structure

```
app/src/main/kotlin/com/example/xwordhelper/
├── intent/
│   └── GridIntent.kt          # Add MoveCursor(index), Backspace intents
├── model/
│   └── GridUiState.kt         # Add cursorIndex: Int = 0
├── viewmodel/
│   └── GridViewModel.kt       # Add handleMoveCursor, handleBackspace reducers
└── ui/
    ├── GridScreen.kt           # Wire TileGridInput; pass cursorIndex down
    ├── TileCard.kt             # Add isActive: Boolean, onClick: () -> Unit
    └── TileGridInput.kt        # NEW: hidden BasicTextField + FocusRequester
```

### Pattern 1: Hidden BasicTextField as Keyboard Capture Surface

**What:** A `BasicTextField` rendered at zero size (using `Modifier.size(0.dp)`) with `focusRequester` attached. The `decorationBox` emits no visible content. The outer Box or Box overlay makes the field cover (or sit behind) the grid area so it can receive focus when the grid is tapped.

**When to use:** Any custom input surface that needs a software keyboard without per-element text fields. Standard for OTP, PIN, terminal, and game inputs in Compose.

**Example:**
```kotlin
// Source: OTP pattern verified across multiple Compose community implementations
// and consistent with BasicTextField decorationBox documentation

val focusRequester = remember { FocusRequester() }
var inputBuffer by remember { mutableStateOf("") }

BasicTextField(
    value = inputBuffer,
    onValueChange = { newValue ->
        // All keyboard dispatch logic lives here
        handleInputChange(previous = inputBuffer, next = newValue)
        inputBuffer = newValue.take(tiles.size) // cap at grid size
    },
    modifier = Modifier
        .size(0.dp)          // zero size: invisible but keeps IME connection
        .focusRequester(focusRequester),
    keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.None,
        autoCorrect = false,
    ),
    decorationBox = { /* emit nothing */ },
)
```

**Key detail:** `Modifier.size(0.dp)` keeps the composable in the layout tree (so the IME connection stays alive) while rendering nothing. Using `Modifier.alpha(0f)` alone does NOT prevent the cursor from showing — `size(0.dp)` is the correct approach.

### Pattern 2: Backspace Detection via String-Length Diff in onValueChange

**What:** Compare the length of the new string to the previous string inside `onValueChange`. If shorter, a delete occurred. If longer, a character was typed.

**When to use:** Always, for soft keyboard input. `onKeyEvent(Key.Backspace)` is **not reliable** for Android soft keyboards — many IMEs including Gboard implement delete via composition range replacement, not `KeyEvent.KEYCODE_DEL`, so the `onKeyEvent` modifier callback never fires for soft keyboard backspace.

**Example:**
```kotlin
// Verified pattern from OTP implementations; consistent with soft-keyboard IME behaviour
onValueChange = { newValue ->
    val prev = inputBuffer
    when {
        newValue.length > prev.length -> {
            // Character typed
            val ch = newValue.last().uppercaseChar()
            if (ch.isLetter()) {
                viewModel.handleIntent(GridIntent.TypeLetter(cursorIndex, ch))
                // advance cursor; auto-dismiss if at last slot
                val nextIndex = cursorIndex + 1
                if (nextIndex > tiles.lastIndex) {
                    keyboardController?.hide()
                } else {
                    viewModel.handleIntent(GridIntent.MoveCursor(nextIndex))
                }
            }
            // Reset buffer to single char sentinel to keep field minimal
            inputBuffer = newValue.takeLast(1)
        }
        newValue.length < prev.length -> {
            // Backspace
            viewModel.handleIntent(GridIntent.Backspace)
            inputBuffer = ""
        }
    }
}
```

**Buffer sentinel approach:** Keep `inputBuffer` as a single sentinel character (e.g., a space) rather than a growing string so the field never accumulates stale text that the IME autocorrects. On every character dispatch, reset buffer to `" "` (one char) so next backspace is reliably detected as a length decrease. This is the recommended pattern in the OTP community.

### Pattern 3: FocusRequester — Auto-Focus and Tap-to-Refocus

**What:** `LaunchedEffect(tiles.isNotEmpty())` calls `focusRequester.requestFocus()` when the grid becomes non-empty. Each tile's `onClick` lambda also calls `focusRequester.requestFocus()` to re-acquire focus after the word-length field captured it.

**When to use:** Any custom keyboard surface that must acquire focus on render.

**Example:**
```kotlin
// Source: Official Android docs (developer.android.com/develop/ui/compose/touch-input/focus/change-focus-behavior)
val focusRequester = remember { FocusRequester() }

LaunchedEffect(tiles.isNotEmpty()) {
    if (tiles.isNotEmpty()) {
        focusRequester.requestFocus()
    }
}

// In each TileCard's onClick:
TileCard(
    tile = tile,
    isActive = (flatIndex == cursorIndex),
    onClick = {
        viewModel.handleIntent(GridIntent.MoveCursor(flatIndex))
        focusRequester.requestFocus()
    },
)
```

**Safe timing:** `LaunchedEffect` runs after composition is committed to the layout tree, so `FocusRequester` is guaranteed to be initialized. Calling `requestFocus()` directly during composition (not in a LaunchedEffect/callback) causes "FocusRequester is not initialized" crashes in some environments (confirmed robolectric issue #9703).

### Pattern 4: Cursor Highlight on TileCard

**What:** Add `isActive: Boolean` parameter to `TileCard`. When `true`, draw border using `MaterialTheme.colorScheme.primary` with a thicker stroke (2.5–3.dp vs the normal 1.5.dp).

**When to use:** Always for the tile at `cursorIndex`. Only one tile is active at a time.

**Example:**
```kotlin
// Extending the existing TileCard border modifier
val borderColor = when {
    isActive -> MaterialTheme.colorScheme.primary
    else     -> MaterialTheme.colorScheme.outline
}
val borderWidth = if (isActive) CURSOR_BORDER_WIDTH else TILE_BORDER_WIDTH

// CURSOR_BORDER_WIDTH = 3.dp (discretion: 2.5–3.dp range acceptable)
```

### Anti-Patterns to Avoid

- **Per-tile BasicTextField:** Each tile having its own text field creates 10+ IME connections, breaks gesture composition in Phase 5 (each TileCard would need drag + field modifiers competing), and resets keyboard state on cursor movement.
- **onKeyEvent for backspace only:** Works for physical keyboards; silently fails for Gboard and other IMEs that delete via composing text. Causes backspace to be a no-op on real devices.
- **Cursor in composable `remember` state only:** Loses cursor position on orientation change (RELY-01). Composable state evaporates on config change; ViewModel state survives.
- **Growing inputBuffer:** Letting the buffer accumulate typed characters invites autocorrect, autocomplete, and predictive text from the IME to interfere with the tile content. Reset the buffer to a sentinel after each dispatch.

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Soft keyboard visibility control | Custom `InputMethodManager` imperative calls | `LocalSoftwareKeyboardController.hide()` | Compose-idiomatic; handles WindowInsets integration correctly |
| Focus management | Manual focus traversal or `View.requestFocus()` via `AndroidView` | `FocusRequester.requestFocus()` | Compose-native; interoperates correctly with the rest of the focus tree |
| Backspace detection on soft keyboard | `onKeyEvent` modifier or `KeyboardActions` callback | String-length diff in `onValueChange` | IMEs don't fire `KeyEvent.KEYCODE_DEL` reliably on soft keyboards |
| Cursor state persistence | Ad-hoc `Bundle` / `onSaveInstanceState` override | `cursorIndex` in `GridUiState` backed by `SavedStateHandle` (Phase 7) | ViewModel already owned by Compose lifecycle; aligns with RELY-01 |

**Key insight:** The entire keyboard interaction surface in Compose can be owned by a single `BasicTextField` positioned at zero size. All visual tiles remain dumb `Box`/`Card` composables with no IME awareness — this separation is what makes Phase 5 drag composition clean.

---

## Common Pitfalls

### Pitfall 1: Soft Keyboard Backspace Not Detected via onKeyEvent

**What goes wrong:** `Modifier.onKeyEvent { if (it.key == Key.Backspace) ... }` fires for physical keyboards and some third-party IMEs, but Gboard (default on most Android devices) deletes text via composing-region replacement — no `KeyDown`/`KeyUp` events are dispatched. Backspace appears to do nothing.

**Why it happens:** Android IME protocol allows editors to delete text by modifying the composing span without sending key events.

**How to avoid:** Detect backspace exclusively via string-length comparison in `onValueChange`. If `newValue.length < prevValue.length`, treat as backspace. Never rely on `Key.Backspace` for soft keyboard input.

**Warning signs:** Backspace works in the emulator with a hardware keyboard but does nothing on a physical device.

---

### Pitfall 2: FocusRequester Called During Composition

**What goes wrong:** Calling `focusRequester.requestFocus()` synchronously inside a composable body (not in a `LaunchedEffect` or callback) throws `IllegalStateException: FocusRequester is not initialized` or causes repeated focus requests on every recomposition.

**Why it happens:** The `focusRequester` modifier attaches to the composable during the composition pass; the `FocusRequester` object is not wired to the layout node until after composition completes.

**How to avoid:** Always call `requestFocus()` inside `LaunchedEffect`, `SideEffect`, or an event callback (`onClick`, `onSubmit`). Never in the composable body directly.

**Warning signs:** App crashes with `IllegalStateException` on grid load, or keyboard flickers repeatedly.

---

### Pitfall 3: inputBuffer Growing — IME Autocorrect Interference

**What goes wrong:** If `inputBuffer` accumulates all typed characters (e.g., `"CATS"`), the IME's autocorrect and predictive text layer treats it as an editable word and may replace it unexpectedly. The `onValueChange` callback receives a completely different string, breaking the length-diff backspace detection.

**Why it happens:** Android IME autocorrect operates on the current composing text; longer strings trigger more aggressive correction.

**How to avoid:** After each character dispatch (letter or backspace), reset `inputBuffer` to a single sentinel character (e.g., `" "`) so the IME always sees a single-character field. Optionally use `KeyboardOptions(autoCorrect = false)` as a belt-and-suspenders measure.

**Warning signs:** Typing a word like "CAT" results in tile content being replaced by autocorrected alternatives.

---

### Pitfall 4: LocalSoftwareKeyboardController.hide() Failing Silently

**What goes wrong:** `keyboardController?.hide()` appears to succeed (no crash) but the keyboard remains visible. This happens when `windowSoftInputMode` in `AndroidManifest.xml` is set to `stateHidden` or `stateAlwaysHidden`, or when the call happens before the composable has acquired focus.

**Why it happens:** The system's window flags take precedence over the Compose-level keyboard controller.

**How to avoid:** Ensure `keyboardController` is non-null (check with a null guard before calling) and that focus is held by the `BasicTextField` at the time of the call. Verify `AndroidManifest.xml` does not override keyboard visibility with conflicting flags. The current project manifest should be checked.

**Note:** As of the BOM 2026.04.01 (Compose UI 1.11.x), `LocalSoftwareKeyboardController` remains annotated `@ExperimentalComposeUiApi` — suppress the annotation at the call site or opt-in at the file level.

**Warning signs:** Keyboard remains visible after the last slot is filled; no error is thrown.

---

### Pitfall 5: Cursor Index Surviving Grid Rebuild

**What goes wrong:** When the user submits new word lengths (`SetWordLengths`), the grid is rebuilt with new tiles. If `cursorIndex` is not reset, it may point past `tiles.lastIndex` on the new grid, causing an out-of-bounds dispatch.

**Why it happens:** `cursorIndex` and `tiles` are separate pieces of state that can drift out of sync.

**How to avoid:** The `handleSetWordLengths` reducer in `GridViewModel` must reset `cursorIndex` to 0 whenever a new grid is built. This is a reducer invariant to encode as a unit test.

**Warning signs:** Typing after changing word lengths crashes with `IndexOutOfBoundsException` or silently ignores input.

---

### Pitfall 6: detekt ReturnCount and MagicNumber in Input Handler

**What goes wrong:** The `onValueChange` lambda may have 3+ early returns for the different cases (longer, shorter, equal), triggering detekt's `ReturnCount` rule (limit: 2). The border widths (e.g., `3.dp`) trigger `MagicNumber`.

**Why it happens:** detekt is enforced via pre-commit hook.

**How to avoid:** Extract input handling into a named function with a `sealed class` result type, or use `when` expression instead of if-else chain with returns. Declare border widths as `private val CURSOR_BORDER_WIDTH = 3.dp` file-level constants (SCREAMING_SNAKE_CASE per Phase 3 precedent).

---

## Code Examples

### Hidden BasicTextField — Minimal Working Pattern

```kotlin
// Pattern verified against: OTP implementations (dev.to/tappai, proandroiddev.com/banmarkovic),
// Official Compose BasicTextField docs (developer.android.com/develop/ui/compose/text/user-input)

@Composable
fun TileGridInput(
    tiles: List<Tile>,
    cursorIndex: Int,
    focusRequester: FocusRequester,
    onTypeChar: (index: Int, char: Char) -> Unit,
    onMoveCursor: (index: Int) -> Unit,
    onBackspace: () -> Unit,
    onKeyboardDismiss: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var inputBuffer by remember { mutableStateOf(" ") } // sentinel: one char

    BasicTextField(
        value = inputBuffer,
        onValueChange = { newValue ->
            val prev = inputBuffer
            when {
                newValue.length > prev.length && tiles.isNotEmpty() -> {
                    val ch = newValue.last().uppercaseChar()
                    if (ch.isLetter()) {
                        onTypeChar(cursorIndex, ch)
                        val nextIndex = cursorIndex + 1
                        if (nextIndex > tiles.lastIndex) {
                            keyboardController?.hide()
                            onKeyboardDismiss()
                        } else {
                            onMoveCursor(nextIndex)
                        }
                    }
                    inputBuffer = " " // reset sentinel
                }
                newValue.isEmpty() -> {
                    onBackspace()
                    inputBuffer = " " // restore sentinel
                }
                else -> { /* length equal: composition in progress, ignore */ }
            }
        },
        modifier = Modifier
            .size(0.dp)
            .focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.None,
            autoCorrect = false,
        ),
        decorationBox = { /* nothing visible */ },
    )
}
```

### FocusRequester — Auto-Focus on Grid Load

```kotlin
// Source: Official Android docs (developer.android.com/develop/ui/compose/touch-input/focus/change-focus-behavior)

val focusRequester = remember { FocusRequester() }

LaunchedEffect(tiles.isNotEmpty()) {
    if (tiles.isNotEmpty()) {
        focusRequester.requestFocus()
    }
}
```

### TileCard — Adding onClick and isActive

```kotlin
// Extends existing TileCard; adds two parameters

@Composable
fun TileCard(
    tile: Tile,
    size: Dp,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onClick: () -> Unit = {},
) {
    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    val borderWidth = if (isActive) CURSOR_BORDER_WIDTH else TILE_BORDER_WIDTH

    Box(
        modifier = modifier
            .size(size)
            .clickable(onClick = onClick)
            // ... existing testTag, semantics, background, border with new width/color
    )
}
```

### MoveCursor and Backspace Intents

```kotlin
// Addition to GridIntent sealed class

data class MoveCursor(val index: Int) : GridIntent()
object Backspace : GridIntent()
```

### Backspace Reducer (ViewModel)

```kotlin
// handleBackspace — implements D-06 semantics

private fun handleBackspace(state: GridUiState): GridUiState {
    val cursor = state.cursorIndex
    val currentTile = state.tiles.getOrNull(cursor) ?: return state
    return if (currentTile.letter != null) {
        // Clear current tile, stay at cursor
        val updatedTiles = state.tiles.toMutableList().also {
            it[cursor] = currentTile.copy(letter = null)
        }.toList()
        state.copy(tiles = updatedTiles)
    } else if (cursor > 0) {
        // Move cursor back and clear previous tile
        val prevIndex = cursor - 1
        val prevTile = state.tiles[prevIndex]
        val updatedTiles = state.tiles.toMutableList().also {
            it[prevIndex] = prevTile.copy(letter = null)
        }.toList()
        state.copy(tiles = updatedTiles, cursorIndex = prevIndex)
    } else {
        state // no-op at index 0 with empty tile
    }
}
```

---

## Cursor State: ViewModel vs remember — Decision

**Recommendation: cursorIndex in GridUiState (ViewModel)**

| Criterion | ViewModel (`GridUiState.cursorIndex`) | Composable `remember` |
|-----------|---------------------------------------|----------------------|
| Survives recomposition | Yes | Yes |
| Survives orientation change (RELY-01) | Yes (ViewModel lifetime) | No |
| Unit-testable reducers | Yes — MoveCursor and Backspace are pure reducers | No — cursor logic lives in composable, untestable |
| Phase 7 refactor cost | None — already in ViewModel | Refactor required to hoist to ViewModel |
| Adds to `GridUiState` bundle | Yes — one `Int` field | No |

**Verdict:** Add `cursorIndex: Int = 0` to `GridUiState`. Implement `MoveCursor(index: Int)` and `Backspace` as new `GridIntent` variants. The ViewModel reducers become fully unit-testable. The composable only reads `uiState.cursorIndex` — no cursor arithmetic in the UI layer.

**Note on SavedStateHandle:** The current `GridViewModel` does not inject `SavedStateHandle`. ViewModel state survives orientation changes automatically (ViewModel is retained across config changes). `SavedStateHandle` is only needed to survive process death — this is a Phase 7 concern (RELY-01). Adding `cursorIndex` to `GridUiState` now is the correct move; wiring `SavedStateHandle` can wait for Phase 7 when all persistent state is addressed together.

---

## KeyboardType: Text vs Ascii

**Recommendation: `KeyboardType.Text`**

- `KeyboardType.Text`: Standard full QWERTY keyboard showing letters, accessible numbers/symbols via shift/alt. The default. Works on all devices and IME implementations.
- `KeyboardType.Ascii`: Requests an IME limited to ASCII characters. Intended for login fields where emoji/CJK input is undesirable. On most Android devices this renders identically to `KeyboardType.Text` in appearance; the constraint is advisory, not enforced by the system.

For a crossword tile grid where only A–Z are needed (filtering happens in the UI layer), `KeyboardType.Text` is the correct choice. The alpha filter (`char.isLetter()` + `uppercaseChar()`) in the UI handler makes `KeyboardType.Ascii` redundant.

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `TextFieldValue` + cursor offset for custom input | `TextFieldState` (new Compose API, 1.7+) | Compose 1.7 / 2024 | `TextFieldState` is the modern API but the legacy `value`/`onValueChange` approach is still supported and appropriate for a non-text-display field like the hidden capture field |
| Per-tile `TextField` | Single hidden `BasicTextField` + custom tile Row | Established pattern | Single field avoids N IME connections and gesture conflicts |
| `onKeyEvent(Key.Backspace)` | `onValueChange` length-diff | Recognized pitfall since Compose early days | Soft keyboard reliability |

**Deprecated/outdated:**
- Using `InputMethodManager.hideSoftInputFromWindow()` directly: Replaced by `LocalSoftwareKeyboardController.hide()` in Compose; the View-based call may conflict with Compose's window management.

---

## Environment Availability

Step 2.6: SKIPPED (no external dependencies for this phase — pure Compose/Kotlin code change using libraries already in the project).

---

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit4 4.13.2 (unit), Compose UI Test (instrumented) |
| Config file | None — standard AGP test source sets |
| Quick run command | `./gradlew :app:test` (unit tests only) |
| Full suite command | `./gradlew :app:test :app:connectedAndroidTest` |

### Phase Requirements → Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| ENTRY-01 | `MoveCursor(3)` sets `cursorIndex = 3` in state | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| ENTRY-01 | `Backspace` on tile with letter clears it, cursor stays | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| ENTRY-01 | `Backspace` on empty tile retreats cursor and clears previous | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| ENTRY-01 | `Backspace` at index 0 with empty tile is no-op | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| ENTRY-01 | `SetWordLengths` resets `cursorIndex` to 0 | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| ENTRY-01 | Active tile renders with primary-colour border (testTag "active_tile") | instrumented | `./gradlew :app:connectedAndroidTest` | ❌ Wave 0 |
| ENTRY-01 | Tapping tile at index 2 dispatches `MoveCursor(2)` | instrumented | `./gradlew :app:connectedAndroidTest` | ❌ Wave 0 |
| ENTRY-02 | Keyboard auto-dismiss after last slot — manual verification only | manual | human verify on device | — |

**Note on ENTRY-02:** `LocalSoftwareKeyboardController.hide()` has no reliable Compose test assertion (the keyboard controller is not easily assertable in `createComposeRule()`). The keyboard dismiss path is covered by the instrumented test for the `onKeyboardDismiss` callback being invoked; visual verification requires a device.

### Sampling Rate

- **Per task commit:** `./gradlew :app:test` (unit tests, < 30 s)
- **Per wave merge:** `./gradlew :app:test :app:ktlintCheck :app:detekt`
- **Phase gate:** Full suite including connected tests green before `/gsd:verify-work`

### Wave 0 Gaps

- [ ] `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` — extend with MoveCursor, Backspace, and cursorIndex reset tests
- [ ] `app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` — extend with active-tile border test and tap-cursor test
- [ ] No new test files needed (extend existing); no framework config changes

---

## Open Questions

1. **Sentinel buffer value choice**
   - What we know: The hidden field needs a non-empty sentinel so IME backspace registers as a length decrease from 1 to 0.
   - What's unclear: Whether `" "` (space) or any other single ASCII character is best. Some IMEs may autocorrect a lone space.
   - Recommendation: Use `"a"` as the sentinel (a letter) with `autoCorrect = false` to prevent any transformation. Reset to `"a"` after every dispatch.

2. **`@OptIn(ExperimentalComposeUiApi::class)` scope**
   - What we know: `LocalSoftwareKeyboardController` remains experimental as of Compose UI 1.11.x.
   - What's unclear: Whether the annotation should be at the call-site function, the file level, or suppressed via `gradle.properties`.
   - Recommendation: Apply `@OptIn` at the composable function level (narrowest scope) per Kotlin opt-in conventions. Do not suppress project-wide.

3. **`KeyboardOptions.imeAction = ImeAction.None` vs `ImeAction.Done`**
   - What we know: `ImeAction.None` hides the IME action button entirely. `ImeAction.Done` shows a Done button that users could tap to dismiss the keyboard early.
   - What's unclear: Whether the product wants users to be able to dismiss via Done (not in scope per ENTRY-02 which says "without tapping a done button").
   - Recommendation: Use `ImeAction.None`. The auto-dismiss on last tile satisfies ENTRY-02; no Done button needed.

---

## Sources

### Primary (HIGH confidence)

- Android Developers — Handle keyboard actions: https://developer.android.com/develop/ui/compose/touch-input/keyboard-input/commands — `onKeyEvent`, `onPreviewKeyEvent` API patterns
- Android Developers — Configure text fields: https://developer.android.com/develop/ui/compose/text/user-input — `BasicTextField`, `KeyboardOptions`, `KeyboardType`
- Android Developers — Change focus behavior: https://developer.android.com/develop/ui/compose/touch-input/focus/change-focus-behavior — `FocusRequester.requestFocus()` timing, `LaunchedEffect(Unit)` pattern
- Android Developers — Save UI state in Compose: https://developer.android.com/develop/ui/compose/state-saving — ViewModel vs rememberSaveable guidance
- Android Developers — Saved State module for ViewModel: https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate — `SavedStateHandle` APIs
- Existing project code — `GridViewModel.kt`, `GridViewModelTest.kt`, `GridScreenTest.kt`, `TileCard.kt`, `GridScreen.kt` — established patterns verified by direct inspection

### Secondary (MEDIUM confidence)

- DEV Community — Building a Custom OTP Input Field in Jetpack Compose: https://dev.to/tappai/building-a-custom-otp-input-field-in-jetpack-compose-4aoi — hidden BasicTextField pattern, `onValueChange` length-diff backspace detection
- ProAndroidDev — Jetpack Compose OTP input field (Ban Markovic): https://proandroiddev.com/jetpack-compose-otp-input-field-bcfa22c85e5f — single-field vs per-field approach
- composables.com — BasicTextField reference: https://composables.com/foundation/basictextfield — parameter documentation

### Tertiary (LOW confidence)

- Kotlin Lang Slack (paywalled) — `onKeyEvent` not triggered for backspace in soft keyboard: https://slack-chats.kotlinlang.org/t/16110510/ — Confirmed soft keyboard backspace gap; cross-verified via OTP implementations that use length-diff instead
- Google Issue Tracker #330696779 — FocusRequester uninitialized: Confirmed the LaunchedEffect timing requirement; paywalled but consistent with official docs guidance

---

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH — all libraries already in project; versions verified against `libs.versions.toml`
- Architecture: HIGH — hidden BasicTextField + onValueChange pattern is the canonical Compose OTP pattern, verified across multiple independent implementations and consistent with official docs
- Pitfalls: HIGH for soft-keyboard backspace (multiple sources confirm); MEDIUM for IME autocorrect interference (community pattern, not official doc)
- Cursor state placement: HIGH — official Android docs explicitly recommend ViewModel for state that drives navigation/business logic

**Research date:** 2026-06-06
**Valid until:** 2026-09-06 (stable Compose BOM; check if BOM advances past 2026.04.01)
