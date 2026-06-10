# Phase 3: Grid Rendering - Research

**Researched:** 2026-06-01
**Domain:** Jetpack Compose UI — static grid rendering, ViewModel wiring, text input
**Confidence:** HIGH

## Summary

Phase 3 produces the first visible screen: a word-length `OutlinedTextField` at top, followed by a Compose grid that reflects `GridViewModel.uiState`. The state model (Phase 2) is complete and stable — `GridUiState`, `Tile`, and `GridIntent` are all in production code and passing tests. This phase adds no new ViewModel logic; it is purely rendering and wiring.

The key decisions are locked in `03-CONTEXT.md` and the approved `03-UI-SPEC.md`. Research confirms those decisions map cleanly onto standard Compose 1.11.0 (BOM 2026.04.01) APIs. Two dependency gaps exist versus the current `build.gradle.kts`: `lifecycle-viewmodel-compose` (provides `viewModel()`) and `lifecycle-runtime-compose` (provides `collectAsStateWithLifecycle()`). Both are at version 2.10.0 and already use the `lifecycle` version alias already declared in `libs.versions.toml`.

The only architectural judgment left to Claude's discretion is exact tile-size clamping bounds, green color token, padding, and component variant choices — all of which are resolved in the approved UI-SPEC and documented below.

**Primary recommendation:** Follow the UI-SPEC exactly. Add two new lifecycle Compose dependencies. Implement four composables in `ui/` with TDD: write an `androidTest` for each observable behaviour (tile count, fixed-tile colour, IME done dispatch) before writing the composable.

---

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

- **D-01:** Tiles are outlined square cards — a visible border with no background fill (or only a very subtle neutral surface tint). No elevation/shadow. The letter is the focal point; chrome is minimal.
- **D-02:** Corner radius: slightly rounded, 4–8dp. Polished but not bubbly.
- **D-03:** Empty (unfilled) slots look identical to filled tiles except the centre is blank — same border, same size. All slots are always visible.
- **D-04:** Fixed tiles get a light green background fill (keep the outline, add green tint). No lock icon. Matches REQUIREMENTS.md INTERACT-02/03 spec and Phase 2 CONTEXT.md.
- **D-05:** Text field positioned at the top of the screen, above the grid.
- **D-06:** Confirmation via IME Done action / Enter key on the soft keyboard. No separate "Apply" button.
- **D-07:** Invalid input (unparseable, zero-length words, blank) is silently ignored — the previous grid stays unchanged. No error message displayed.
- **D-08:** Tile size scales to fit the screen width: `tileSize = screenWidth / wordLength` (use the longest word in the grid as the divisor so all rows have the same tile size). Clamp to a sensible minimum so tiny words don't become absurdly large. No horizontal scrolling.
- **D-09:** All tiles in a row are always simultaneously visible — this simplifies Phase 5 drag gesture handling significantly.
- **D-10:** No TopAppBar. Screen is word-length field + grid on a plain background — maximum grid space.
- **D-11:** Words are separated by a blank vertical Spacer (16–24dp) between rows. No divider line, no word-number labels.

### Claude's Discretion

- Exact tile size clamping bounds (minimum and maximum dp).
- Whether to use `BoxWithConstraints` or `LocalConfiguration` for screen-width measurement.
- Exact green colour token for fixed tiles (Material green surface variant or a custom colour).
- Padding around the grid and input field.
- Whether the length input uses `OutlinedTextField` or a plain `TextField`.
- Package structure for new composables (e.g. `ui/` subpackage).

**Resolved by approved UI-SPEC (03-UI-SPEC.md):**
- Tile clamp: min 48dp, max 72dp
- Screen width: `BoxWithConstraints`
- Fixed tile green: `Color(0xFFC8E6C9)` (Material Green 100), named constant `FixedTileGreen` in `ui/theme/AppColors.kt`
- Screen padding: 16dp horizontal, 32dp vertical
- Input component: `OutlinedTextField`
- Package: `com.example.xwordhelper.ui`

### Deferred Ideas (OUT OF SCOPE)

None — discussion stayed within phase scope.
</user_constraints>

---

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| GRID-01 | User can specify one or more word lengths (e.g. "7,3") to configure a multi-word grid | `OutlinedTextField` with `ImeAction.Done` dispatches `GridIntent.SetWordLengths`; parsing logic belongs in composable (split on comma, `toIntOrNull` filter) |
| GRID-02 | Grid renders a row of empty letter tiles for each specified word length, with a visible gap between words | `wordRanges` partitions `tiles` list into one `Row` per word; rows separated by `Spacer(24.dp)`; `BoxWithConstraints` drives tile size calculation |
</phase_requirements>

---

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| `androidx.compose:compose-bom` | `2026.04.01` | Compose version alignment | Already in `libs.versions.toml`; pins all Compose modules at 1.11.0 stable |
| `androidx.compose.material3:material3` | `1.4.0` (via BOM) | `OutlinedTextField`, `MaterialTheme`, color scheme | Already declared; provides all UI components needed |
| `androidx.compose.foundation:foundation` | `1.11.0` (via BOM) | `BoxWithConstraints`, `Box`, `Row`, `Column`, `Spacer`, `Modifier.border` | Already declared; provides all layout primitives |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | `2.10.0` | `viewModel()` composable — obtains `GridViewModel` scoped to Activity | **NOT yet in `build.gradle.kts` — must add** |
| `androidx.lifecycle:lifecycle-runtime-compose` | `2.10.0` | `collectAsStateWithLifecycle()` — lifecycle-aware StateFlow collection | **NOT yet in `build.gradle.kts` — must add** |

### Supporting (already present, no action needed)

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| `androidx.activity:activity-compose` | `1.10.1` | `ComponentActivity.setContent {}` | Already in `build.gradle.kts`; used in `MainActivity` |
| `androidx.lifecycle:lifecycle-viewmodel-ktx` | `2.10.0` | `ViewModel` base class | Already in `build.gradle.kts`; used by `GridViewModel` |
| `androidx.compose.ui:ui-test-junit4` | via BOM | `createComposeRule`, `onNodeWithText`, `onNodeWithTag` | Already in `androidTestImplementation`; Compose UI tests |

### Dependency Additions Required

The `lifecycle` version alias is already `2.10.0` in `libs.versions.toml`. Add two new library entries and two `implementation` lines:

```toml
# gradle/libs.versions.toml — add to [libraries]
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
```

```kotlin
// app/build.gradle.kts — add to dependencies {}
implementation(libs.lifecycle.viewmodel.compose)
implementation(libs.lifecycle.runtime.compose)
```

**Version verification:** Both `androidx.lifecycle:lifecycle-viewmodel-compose` and `androidx.lifecycle:lifecycle-runtime-compose` were verified at `2.10.0` stable against the official Android Developers lifecycle releases page (November 2025). The existing `lifecycle` version alias in `libs.versions.toml` already reads `2.10.0` — no version bump needed.

---

## Architecture Patterns

### Recommended Project Structure

```
app/src/main/kotlin/com/example/xwordhelper/
├── intent/
│   └── GridIntent.kt          # (existing)
├── model/
│   ├── GridUiState.kt         # (existing)
│   └── Tile.kt                # (existing)
├── viewmodel/
│   └── GridViewModel.kt       # (existing)
├── ui/
│   ├── GridScreen.kt          # NEW — screen-level composable
│   ├── TileCard.kt            # NEW — single tile composable
│   ├── WordLengthInput.kt     # NEW — OutlinedTextField wrapper
│   └── theme/
│       └── AppColors.kt       # NEW — FixedTileGreen constant
└── MainActivity.kt            # MODIFY — replace Placeholder() with GridScreen()
```

### Pattern 1: Stateless Composable + ViewModel at Screen Level

The `GridScreen` is the only composable that calls `viewModel()` and `collectAsStateWithLifecycle()`. All child composables (`TileCard`, `WordLengthInput`) receive plain data and lambdas. This enables unit-testable composables and Compose Previews.

```kotlin
// ui/GridScreen.kt
@Composable
fun GridScreen(
    viewModel: GridViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    GridScreenContent(
        uiState = uiState,
        onWordLengthsSubmitted = { raw ->
            val parsed = parseWordLengths(raw)
            if (parsed != null) {
                viewModel.handleIntent(GridIntent.SetWordLengths(parsed))
            }
            // null → silent ignore per D-07
        },
    )
}

@Composable
internal fun GridScreenContent(
    uiState: GridUiState,
    onWordLengthsSubmitted: (String) -> Unit,
) {
    // Column(…) with WordLengthInput + BoxWithConstraints grid
}
```

The `GridScreenContent` overload with plain parameters is what tests and `@Preview` call — no ViewModel coupling.

### Pattern 2: BoxWithConstraints for Tile Size Calculation

`BoxWithConstraints` defers composition until layout constraints are known, giving access to `maxWidth` as a `Dp` value. This is the only standard way to get available width inside a composable without passing it from the outside.

```kotlin
// Inside GridScreenContent
BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
    val longestWord = uiState.wordLengths.maxOrNull() ?: 1
    val rawTileSize = maxWidth / longestWord
    val tileSizeDp = rawTileSize.coerceIn(48.dp, 72.dp)

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        uiState.wordRanges.forEachIndexed { index, range ->
            if (index > 0) Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                uiState.tiles.slice(range).forEach { tile ->
                    TileCard(tile = tile, size = tileSizeDp)
                }
            }
        }
    }
}
```

`Dp` implements `Comparable<Dp>`, so Kotlin's standard `coerceIn(min: T, max: T)` extension works directly with `Dp` values.

### Pattern 3: TileCard as a Parameterised Box

```kotlin
// ui/TileCard.kt
@Composable
fun TileCard(
    tile: Tile,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (tile.isFixed) FixedTileGreen else Color.Transparent
    Box(
        modifier = modifier
            .size(size)
            .background(color = backgroundColor, shape = RoundedCornerShape(6.dp))
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(6.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tile.letter?.toString() ?: "",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
```

The `style` is passed as a parameter on `TileCard` with a default value so Phase 7 can inject auto-scaled values without touching internal code.

### Pattern 4: IME Done Handling in WordLengthInput

```kotlin
// ui/WordLengthInput.kt
@Composable
fun WordLengthInput(
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var textValue by remember { mutableStateOf("") }

    OutlinedTextField(
        value = textValue,
        onValueChange = { textValue = it },
        label = { Text("Word lengths (e.g. 7,3)") },
        placeholder = { Text("e.g. 7,3") },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
            onDone = { onSubmit(textValue) },
        ),
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}
```

The `onDone` callback fires the `onSubmit` lambda (which handles the `null` parse silently in the caller), consistent with D-06 and D-07. `LocalFocusManager.clearFocus()` is not needed here because D-07 says invalid input is silent and we do not need to dismiss the keyboard on submit (the user retains focus to edit further). However, if the implementation feels wrong on device, `focusManager.clearFocus()` is the standard escape hatch.

### Pattern 5: Parsing Word Lengths

The parsing logic is a pure function extracted from the composable so it can be unit-tested in `src/test/` without an Android runtime:

```kotlin
// Within GridScreen.kt or a ui/util/ParseWordLengths.kt
internal fun parseWordLengths(input: String): List<Int>? {
    val lengths = input
        .split(",")
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it > 0 }
    return if (lengths.isEmpty()) null else lengths
}
```

Returns `null` on blank/invalid/all-zero input. Caller silently ignores `null` per D-07.

### Anti-Patterns to Avoid

- **Hardcoded hex colours inline in composables:** Use `MaterialTheme.colorScheme.*` tokens throughout, except `FixedTileGreen` which must be a named constant in `AppColors.kt` (not `Color(0xFFC8E6C9)` inline).
- **Calling `viewModel()` inside child composables:** Only `GridScreen` calls `viewModel()`. Children receive state as parameters.
- **Using `LocalConfiguration.current.screenWidthDp` instead of `BoxWithConstraints`:** `LocalConfiguration` gives the full device screen width, not the actual space available to the composable after padding. `BoxWithConstraints` gives the constrained `maxWidth` for the content area.
- **Hardcoding `fontSize` in `Text` composables:** Use `MaterialTheme.typography.*` slots or injectable `TextStyle` parameters. Phase 7 (APPEAR-02) will override font sizes without touching these composables.
- **Horizontal scroll on the grid:** Never add `Modifier.horizontalScroll`. D-09 requires all tiles simultaneously visible; the tile-size formula guarantees this.
- **Magic numbers without `@Suppress`:** ktlint/detekt enforce this. Use named constants (e.g., `val TILE_MIN_SIZE = 48.dp`) or `@Suppress("MagicNumber")` at the composable level per established Phase 2 pattern.

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| ViewModel instance in composable | Custom ViewModel factory/holder | `viewModel()` from `lifecycle-viewmodel-compose` | Handles Activity scope, config changes, back stack |
| Lifecycle-aware Flow collection | Manual `LaunchedEffect` + coroutine + lifecycle checks | `collectAsStateWithLifecycle()` from `lifecycle-runtime-compose` | Automatically pauses collection when app backgrounds |
| Screen-width-aware layout | Pass `screenWidth` as parameter from Activity | `BoxWithConstraints` | Standard Compose mechanism for constraint-aware composition |
| Dp clamping arithmetic | Manual if/else | `Dp.coerceIn(min, max)` (Kotlin std extension on Comparable) | One-liner, no custom logic |

**Key insight:** Both new lifecycle Compose dependencies are thin wrappers — they add only the Compose-specific bridge functions (`viewModel()` and `collectAsStateWithLifecycle()`). Without them, the only alternative is `collectAsState()` (loses lifecycle awareness) and passing ViewModel from Activity (loses composable reusability).

---

## Common Pitfalls

### Pitfall 1: Missing `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose`

**What goes wrong:** `viewModel()` function not found / `collectAsStateWithLifecycle()` not found at compile time, even though `lifecycle-viewmodel-ktx` is present.
**Why it happens:** `lifecycle-viewmodel-ktx` provides the `ViewModel` base class for production code. The Compose-specific bridge functions live in separate artifacts.
**How to avoid:** Add both `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose` at version 2.10.0. Both use the existing `lifecycle` version alias in `libs.versions.toml`.
**Warning signs:** `Unresolved reference: viewModel` or `Unresolved reference: collectAsStateWithLifecycle` in `GridScreen.kt`.

### Pitfall 2: `BoxWithConstraints` defers composition — no intrinsic measurement

**What goes wrong:** Composables inside `BoxWithConstraints` cannot be measured before their constraints are known, so intrinsic width/height queries on the containing `BoxWithConstraints` return 0.
**Why it happens:** `BoxWithConstraints` is backed by `SubcomposeLayout`, which defers child composition until layout. This is a deliberate trade-off for the constraint-awareness it provides.
**How to avoid:** Place `BoxWithConstraints` at the screen/grid level only, not inside items that participate in intrinsic measurement chains. In this phase the grid is the root content below the input field — no intrinsic measurement needed.
**Warning signs:** Grid appears to have zero size when nested inside a `LazyColumn` or `IntrinsicSize.Min` row.

### Pitfall 3: ktlint trailing comma and magic number enforcement

**What goes wrong:** Build fails at pre-commit or CI due to ktlint/detekt violations introduced in new composable files.
**Why it happens:** Phase 1 enforces ktlint with trailing commas and detekt with `MagicNumber` rules.
**How to avoid:** Follow established Phase 2 pattern — add `@Suppress("MagicNumber")` at file or function level for composable files with dp/sp values, use trailing commas on all multi-line argument lists. Run `./gradlew ktlintFormat` before committing.
**Warning signs:** Pre-commit hook blocks commit with ktlint errors; `./gradlew detekt` reports MagicNumber violations on tile dimension values.

### Pitfall 4: Tile size formula uses `Int` division before converting to Dp

**What goes wrong:** `maxWidth / longestWord` where `maxWidth` is `Dp` and `longestWord` is `Int`. Kotlin does not auto-promote `Dp / Int` — the `Dp` class provides an operator `div(other: Int): Dp` that works correctly. If the developer writes `maxWidth.value / longestWord` and then converts back, they use `Float` division, which is correct but roundabout.
**How to avoid:** Use `maxWidth / longestWord` directly — `Dp.div(Int)` is defined in `androidx.compose.ui.unit.Dp`. No manual `.value` extraction needed.
**Warning signs:** Tile sizes appear correct in some orientations but wrong after rotation (Float precision); or compile error "None of the following candidates is applicable" if wrong operator is used.

### Pitfall 5: `collectAsState()` vs `collectAsStateWithLifecycle()` — wrong import

**What goes wrong:** Developer uses `collectAsState()` (from `kotlinx.coroutines.flow`) instead of `collectAsStateWithLifecycle()` (from `lifecycle-runtime-compose`). Both compile and work — but `collectAsState()` continues collecting in background, draining battery.
**Why it happens:** `collectAsState()` is available without any additional dependencies; it is the easier path.
**How to avoid:** Always import `collectAsStateWithLifecycle` from `androidx.lifecycle.compose`. This is the project pattern established in CONTEXT.md.
**Warning signs:** No compile error; only noticeable as battery/resource issue on device.

### Pitfall 6: WordLengthInput local state vs. ViewModel state

**What goes wrong:** The text field value drifts from ViewModel state when the grid rebuilds (e.g., on orientation change — Phase 7, but Phase 3 must not preclude it).
**Why it happens:** `WordLengthInput` uses `remember { mutableStateOf("") }` local state. This is intentional — the field is uncontrolled from the ViewModel perspective (ViewModel only holds the parsed grid, not the raw input string). On configuration change, `remember` state is lost.
**How to avoid:** This is acceptable in Phase 3 (orientation retention is Phase 7). The field re-initialises to empty on rotation, which is consistent with the ephemeral scratch-pad product model. Do not add the raw input string to `GridUiState` in Phase 3 — that is deferred complexity.
**Warning signs:** This is not a bug in Phase 3; document it as a known Phase 7 concern.

---

## Code Examples

Verified patterns from official sources:

### `viewModel()` composable

```kotlin
// Source: androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GridScreen(viewModel: GridViewModel = viewModel()) {
    // viewModel() scopes the instance to the enclosing Activity by default
}
```

### `collectAsStateWithLifecycle()`

```kotlin
// Source: androidx.lifecycle:lifecycle-runtime-compose:2.10.0
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun GridScreen(viewModel: GridViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
}
```

### `BoxWithConstraints` tile sizing

```kotlin
// Source: androidx.compose.foundation:foundation (BOM 2026.04.01)
import androidx.compose.foundation.layout.BoxWithConstraints

BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
    val longestWord = uiState.wordLengths.maxOrNull() ?: 1
    val tileSizeDp = (maxWidth / longestWord).coerceIn(48.dp, 72.dp)
    // maxWidth is Dp; Dp.div(Int) returns Dp; coerceIn works via Comparable extension
}
```

### `OutlinedTextField` with `ImeAction.Done`

```kotlin
// Source: androidx.compose.material3:material3 (BOM 2026.04.01)
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

OutlinedTextField(
    value = text,
    onValueChange = { text = it },
    label = { Text("Word lengths (e.g. 7,3)") },
    keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Done,
    ),
    keyboardActions = KeyboardActions(onDone = { onSubmit(text) }),
    singleLine = true,
    modifier = Modifier.fillMaxWidth(),
)
```

### `TileCard` — Box with border and conditional fill

```kotlin
// Source: androidx.compose.foundation:foundation + material3 (BOM 2026.04.01)
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape

Box(
    modifier = Modifier
        .size(tileSizeDp)
        .background(
            color = if (tile.isFixed) FixedTileGreen else Color.Transparent,
            shape = RoundedCornerShape(6.dp),
        )
        .border(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(6.dp),
        ),
    contentAlignment = Alignment.Center,
) {
    Text(
        text = tile.letter?.toString() ?: "",
        style = letterTextStyle, // injected parameter, not hardcoded
    )
}
```

### Compose UI test pattern (androidTest)

```kotlin
// Source: androidx.compose.ui:ui-test-junit4 (BOM 2026.04.01)
@get:Rule val composeTestRule = createComposeRule()

@Test
fun tilesRenderedForWordLengths() {
    composeTestRule.setContent {
        GridScreenContent(
            uiState = GridUiState(
                tiles = listOf(Tile(0, null, false), Tile(1, null, false), Tile(2, null, false)),
                wordRanges = listOf(0..2),
                wordLengths = listOf(3),
            ),
            onWordLengthsSubmitted = {},
        )
    }
    // 3 tiles rendered — test by testTag or by content description count
    composeTestRule.onAllNodesWithTag("tile").assertCountEquals(3)
}
```

---

## Environment Availability

Step 2.6: SKIPPED — Phase 3 is Compose UI code and Gradle dependency changes only. No external tools, services, CLIs, runtimes, databases, or external APIs are required beyond what the Phase 1 project setup already verified.

---

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit 4 + Compose UI Test (`createComposeRule`) |
| Config file | None — Gradle wires `androidTestImplementation(libs.compose.ui.test.junit4)` directly |
| Quick unit run | `./gradlew test` (JVM tests — covers `parseWordLengths` pure function) |
| Compose UI test run | `./gradlew connectedAndroidTest` (requires emulator/device) |

### Phase Requirements → Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| GRID-01 | Typing "7,3" and IME Done dispatches `SetWordLengths([7,3])` to ViewModel | Unit (pure fn) + Compose UI | `./gradlew test` / `connectedAndroidTest` | Wave 0 needed |
| GRID-01 | Invalid input (blank, letters only) is silently ignored | Unit (pure fn `parseWordLengths`) | `./gradlew test` | Wave 0 needed |
| GRID-02 | Grid renders correct tile count per word from `GridUiState` | Compose UI (androidTest) | `./gradlew connectedAndroidTest` | Wave 0 needed |
| GRID-02 | Fixed tile has `FixedTileGreen` background; unfixed has transparent background | Compose UI (androidTest) | `./gradlew connectedAndroidTest` | Wave 0 needed |
| GRID-02 | Word rows are separated by a visible spacer | Compose UI (androidTest) | `./gradlew connectedAndroidTest` | Wave 0 needed |

### Sampling Rate

- **Per task commit:** `./gradlew test` (unit tests — fast, no device needed)
- **Per wave merge:** `./gradlew connectedAndroidTest` (Compose UI tests — requires emulator)
- **Phase gate:** Both suites green before `/gsd:verify-work`

### Wave 0 Gaps

- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/ParseWordLengthsTest.kt` — unit tests for `parseWordLengths()` pure function covering: "7,3" → [7,3], "  5 , 2 " → [5,2], "" → null, "abc" → null, "0,3" → [3] (zeroes dropped), "7" → [7]
- [ ] `app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` — Compose UI tests covering: tile count matches `wordLengths`, fixed-tile background color, unfixed-tile transparency, Spacer between word rows, IME Done triggers state update
- [ ] Ensure `Modifier.testTag("tile")` is applied to each `TileCard` (or use content description) so `onAllNodesWithTag("tile").assertCountEquals(N)` works in androidTest

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `collectAsState()` for StateFlow in Compose | `collectAsStateWithLifecycle()` | Lifecycle 2.6+ (stable in 2.8+) | Pauses collection in background — battery saving |
| Separate `ComposeView` in XML layout | `setContent {}` in `ComponentActivity` | Compose 1.0 GA (2021) | Pure Compose activity; no XML |
| Manual ViewModel factory in composable | `viewModel()` from `lifecycle-viewmodel-compose` | Lifecycle 2.5+ | One-liner ViewModel scoping |
| `LocalConfiguration.current.screenWidthDp` | `BoxWithConstraints.maxWidth` | Compose Foundation GA | Correctly accounts for padding/margins; reactive to layout changes |

---

## Open Questions

1. **Tile testTag strategy for Compose UI tests**
   - What we know: `onAllNodesWithTag("tile")` requires `Modifier.testTag("tile")` on each `TileCard`; test tags are production code additions
   - What's unclear: Whether to add `testTag` in production code or use content description semantics instead
   - Recommendation: Add `Modifier.testTag("tile_${tile.id}")` to each `TileCard` as a standard practice (Phase 1 established detekt/ktlint but no policy on test tags). A single `testTag` in production code is low overhead and avoids brittle text-matching. Suppress any detekt rule about production test-only code if it fires.

2. **`connectedAndroidTest` availability**
   - What we know: Phase 1 noted `connectedAndroidTest` deferred to human-verify due to no attached device/emulator. The Compose UI tests are in `androidTest` and require a runtime.
   - What's unclear: Whether an emulator will be available during Phase 3 execution or whether UI tests will again be deferred to human-verify
   - Recommendation: Write the tests regardless. Mark `connectedAndroidTest` as human-verify in the plan if no emulator is available; the test code itself is the deliverable.

---

## Project Constraints (from CLAUDE.md)

Directives the planner must verify all tasks comply with:

| Directive | Source | Implication for Phase 3 |
|-----------|--------|------------------------|
| TDD: write failing test before implementation | Global CLAUDE.md | Each composable and `parseWordLengths` must have a test written (RED) before the implementation (GREEN). Wave 0 plan must create test stubs first. |
| Naming over comments | Global CLAUDE.md | Composable and variable names must be self-explanatory. No comment blocks explaining what a group of composable calls does — extract a well-named composable instead. |
| Feature branch before work | Global CLAUDE.md | Work on `feature/phase-3-grid-rendering` (or equivalent GSD branch). Currently on `feature/phase-1-project-setup` — planner should note branch creation step. |
| GSD workflow enforcement | Project CLAUDE.md | All file changes via GSD execute-phase. Do not make direct edits outside a GSD workflow. |
| ktlint + detekt enforced | Project CLAUDE.md (code_context) | Trailing commas required; `@Suppress("MagicNumber")` for dp/sp literals; run `./gradlew ktlintFormat` before commits. |
| MVI pattern: composables collect state via `collectAsStateWithLifecycle()`, send `GridIntent.*` via `viewModel.handleIntent()` | Project CLAUDE.md (code_context) | `GridScreen` is the only composable that touches the ViewModel; children receive state and lambdas. |

---

## Sources

### Primary (HIGH confidence)

- Android Developers lifecycle releases page — verified `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose` both at 2.10.0 stable (November 2025)
- Android Developers Compose testing docs (`developer.android.com/develop/ui/compose/testing`) — `createComposeRule`, `onNodeWithText`, `onNodeWithTag`, `assertIsDisplayed`
- `03-UI-SPEC.md` (approved 2026-05-31) — all component specs, spacing tokens, typography, color, and layout contract
- `03-CONTEXT.md` — all locked decisions (D-01 through D-11) and Claude's discretion items

### Secondary (MEDIUM confidence)

- WebSearch + official docs cross-verification: `collectAsStateWithLifecycle()` requires `lifecycle-runtime-compose`; `viewModel()` requires `lifecycle-viewmodel-compose` (separate from `lifecycle-viewmodel-ktx`)
- `BoxWithConstraints` SubcomposeLayout internals — confirmed it defers composition; confirmed `maxWidth` is `Dp` and `Dp.div(Int)` works directly

### Tertiary (LOW confidence)

- `Dp.coerceIn(min, max)` — confirmed `Dp` implements `Comparable<Dp>` so Kotlin stdlib `coerceIn` applies; official Dp API page was only partially loaded but Kotlin stdlib reference confirms the extension

---

## Metadata

**Confidence breakdown:**

- Standard stack: HIGH — all libraries verified against official Android Developers release pages
- Architecture: HIGH — direct extrapolation from approved UI-SPEC and existing Phase 2 MVI patterns
- Pitfalls: HIGH — dependency gaps (Pitfall 1) verified by checking `build.gradle.kts`; others from direct experience with Compose patterns and ktlint rules already active in this project

**Research date:** 2026-06-01
**Valid until:** 2026-07-01 (Compose BOM stable, lifecycle stable; unlikely to change in 30 days)
