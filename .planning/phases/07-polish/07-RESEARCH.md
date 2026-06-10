# Phase 07: Polish - Research

**Researched:** 2026-06-08
**Domain:** Jetpack Compose theming, state preservation, accessibility touch targets, font scaling
**Confidence:** HIGH

---

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

**Dark Mode (APPEAR-01)**
- D-01: Use Material 3 dynamic color — `dynamicLightColorScheme` / `dynamicDarkColorScheme` on Android 12+ (API 31+), with static `lightColorScheme` / `darkColorScheme` fallback for older devices. Detected via `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`.
- D-02: Replace manifest `@android:style/Theme.Material.Light.NoActionBar` with a DayNight-capable theme. The Compose wrapper becomes a project-specific `XwordHelperTheme` composable that handles the dynamic/static branching.
- D-03: `FixedTileGreen` adapts for dark mode — a separate `FixedTileGreenDark` color is defined (`Color(0xFF2E7D32)` — Material green-800). Selected via `isSystemInDarkTheme()` at the composable level, NOT via Material 3 color tokens.

**Touch Targets (APPEAR-03)**
- D-04: Use `Modifier.minimumInteractiveComponentSize()` on each tile's clickable `Box`. Expands touch area to 48dp invisibly without changing visual tile size.
- D-05: `TILE_MIN_SIZE` remains at 24dp (visual floor). Visual legibility handled by font scaling (D-07). The 48dp touch area is a separate concern from the visual size.

**Font Scaling (APPEAR-02)**
- D-06: Font size scales proportionally with tile size: `fontSize = (tileSizeDp * 0.5f).sp`, clamped to minimum `10.sp` and maximum `22.sp`.
- D-07: `TileCard` receives `fontSize: TextUnit` as a parameter (not hardcoded). `GridScreen` / `TileGrid` computes `fontSize` from `tileSizeDp` and passes it down.

**Orientation State (RELY-01)**
- D-08: Grid state survives rotation via `GridViewModel` — no changes needed there.
- D-09: Fix keyboard re-appear bug: add `keyboardRequested: Boolean = false` flag to `GridUiState`. `SetWordLengths` reducer sets it `true`; `LaunchedEffect` in `GridScreen` keys off this flag (not `tiles.isNotEmpty()`).
- D-10: `WordLengthInput` text field state changes from `remember` to `rememberSaveable` — one-line fix.

**Offline Verification (RELY-02)**
- D-11: No network code exists. Verification is a unit test that parses `AndroidManifest.xml` and asserts that `android.permission.INTERNET` is not declared. Lives in `src/test/` alongside other unit tests.

### Claude's Discretion

- Exact static fallback colors for `lightColorScheme` and `darkColorScheme` (seed color should be the app's default tile border/outline — a neutral blue-gray is appropriate).
- Whether `XwordHelperTheme` lives in `ui/theme/Theme.kt` (standard location) or inline in `MainActivity`.
- Exact font-scaling formula constants if 0.5× turns out to produce illegible letters at device testing time.
- Test method name and exact XML parsing approach for the manifest test.

### Deferred Ideas (OUT OF SCOPE)

None — discussion stayed within phase scope.
</user_constraints>

---

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| RELY-01 | Tile state (positions, fixed/unfixed, letters) retained across device orientation changes | D-09 (LaunchedEffect key fix) + D-10 (rememberSaveable) + ViewModel already survives rotation |
| RELY-02 | App functions entirely offline with no network requests or permissions beyond basic Android defaults | D-11 (manifest unit test); no network code currently exists |
| APPEAR-01 | App follows system dark/light mode theme automatically (Material 3 DayNight) | D-01/D-02/D-03: dynamicColorScheme on API 31+, DayNight manifest theme, XwordHelperTheme composable |
| APPEAR-02 | Tile font size auto-scales for legibility on long words / small screens | D-06/D-07: proportional fontSize computed in TileGrid, passed to TileCard |
| APPEAR-03 | All tile touch targets meet 48dp minimum (Material Design accessibility spec) | D-04: `Modifier.minimumInteractiveComponentSize()` on clickable Box inside TileCard |
</phase_requirements>

---

## Summary

Phase 7 is a polish-and-harden phase with five tightly scoped requirements, no new features, and no new libraries required. All five requirements have clear, pre-decided implementation paths documented in CONTEXT.md. The engineering effort is primarily additive changes to existing files.

The biggest implementation risk is the dark-mode wiring: the manifest theme must be changed from `@android:style/Theme.Material.Light.NoActionBar` to a DayNight-capable theme, which must coordinate with the new `XwordHelperTheme` composable wrapping `MaterialTheme`. Getting this wrong causes the activity to ignore system dark-mode state. The pattern is well-established and the Android developer documentation provides the canonical idiom.

The keyboard re-appear bug (RELY-01) is subtle: the current `LaunchedEffect(uiState.tiles.isNotEmpty())` key becomes `true` on the very first grid creation and stays `true` on every subsequent recomposition including rotation. Changing the key to a one-shot `keyboardRequested` flag in `GridUiState` is the correct fix; the flag is set by `SetWordLengths` and never reset, so effects that already fired do not re-fire.

**Primary recommendation:** Implement in three logical waves: (1) dark mode theme wiring, (2) touch target + font scaling, (3) orientation keyboard-fix + manifest test. Each wave is independently verifiable.

---

## Standard Stack

### Core (all already in project)

| Library | Version | Purpose | Why |
|---------|---------|---------|-----|
| `androidx.compose:compose-bom` | `2026.04.01` (pinned) | Compose version alignment | BOM already in project; all Compose modules auto-resolved |
| `androidx.compose.material3:material3` | `1.4.0` via BOM | `MaterialTheme`, `lightColorScheme`, `darkColorScheme`, `dynamicLightColorScheme`, `dynamicDarkColorScheme`, `isSystemInDarkTheme()`, `minimumInteractiveComponentSize()` | Already in project |
| `androidx.compose.foundation:foundation` | `1.11.0` via BOM | Layout, gesture primitives | Already in project |
| Robolectric | `4.16.1` (pinned) | JVM unit tests including Compose + manifest XML parsing | Already in project; `@Config(sdk = [34])` pattern established |

### No new dependencies required

All Phase 7 capabilities are provided by libraries already present in `libs.versions.toml`. No additions to `build.gradle.kts` are needed.

---

## Architecture Patterns

### Recommended File Structure

```
app/src/main/
├── kotlin/com/example/xwordhelper/
│   ├── MainActivity.kt                   # Replace MaterialTheme{} with XwordHelperTheme{}
│   ├── model/
│   │   └── GridUiState.kt                # Add keyboardRequested: Boolean = false
│   ├── ui/
│   │   ├── GridScreen.kt                 # Fix LaunchedEffect key; compute fontSize; pass down
│   │   ├── TileCard.kt                   # Add fontSize: TextUnit param; add minimumInteractiveComponentSize
│   │   ├── WordLengthInput.kt            # remember → rememberSaveable
│   │   └── theme/
│   │       ├── AppColors.kt              # Add FixedTileGreenDark
│   │       └── Theme.kt                  # NEW: XwordHelperTheme composable
│   └── viewmodel/
│       └── GridViewModel.kt              # handleSetWordLengths sets keyboardRequested = true
app/src/test/
└── kotlin/com/example/xwordhelper/
    ├── manifest/
    │   └── ManifestPermissionsTest.kt    # NEW: assert no INTERNET permission
    └── ui/
        ├── TileCardFontScaleTest.kt      # NEW: verify fontSize param wired and clamped
        └── GridScreenOrientationTest.kt  # NEW: verify LaunchedEffect key behaviour
```

### Pattern 1: Material 3 DayNight Theme Composable

**What:** An `XwordHelperTheme` composable that selects color scheme based on API level and system dark mode, then delegates to `MaterialTheme`.

**When to use:** Wraps the entire app at the `setContent` call-site in `MainActivity`.

```kotlin
// Source: Official Material Design 3 in Compose documentation
// https://developer.android.com/develop/ui/compose/designsystems/material3

@Composable
fun XwordHelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme(/* seed colors at Claude's discretion */)
        else -> lightColorScheme(/* seed colors at Claude's discretion */)
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
```

**Manifest change (required):** `@android:style/Theme.Material.Light.NoActionBar` → `Theme.AppCompat.DayNight.NoActionBar` (or `Theme.Material3.DayNight.NoActionBar` if appcompat is available). Without this change, `isSystemInDarkTheme()` always returns `false` on most devices because the Activity itself does not have DayNight uiMode flags applied. This is the most common dark-mode pitfall.

### Pattern 2: `Modifier.minimumInteractiveComponentSize()`

**What:** Reserves at least 48×48dp of touch area around the clickable element without changing the visual size.

**When to use:** Applied to the innermost clickable `Box` in `TileCard` — the `Box` that already carries the `.clickable(onClick = onClick)` and `.doubleTapDetector()` modifiers.

```kotlin
// Source: https://developer.android.com/develop/ui/compose/accessibility/api-defaults
Box(
    modifier = Modifier
        .minimumInteractiveComponentSize()   // ← add before size
        .size(size)
        .testTag("tile_${tile.id}")
        .clickable(onClick = onClick)
        .doubleTapDetector(onDoubleTap),
    contentAlignment = Alignment.Center,
) { /* ... */ }
```

**Import:** `import androidx.compose.material3.minimumInteractiveComponentSize`

**Touch area overlap:** On a dense 10-tile row, touch areas from adjacent tiles will overlap by up to 12dp per gap. Android standard behaviour applies: the closest component's touch area wins. No additional handling required.

### Pattern 3: Font Size Propagation

**What:** `TileGrid` computes `fontSize: TextUnit` from the already-available `tileSizeDp`, then passes it through `DraggableTile` to both the live and ghost `TileCard`.

```kotlin
// In TileGrid, inside BoxWithConstraints:
val tileSizeDp = rawTileSize.coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)
val fontSize = (tileSizeDp.value * 0.5f).coerceIn(10f, 22f).sp
```

**TileCard signature change:**
```kotlin
@Composable
fun TileCard(
    tile: Tile,
    size: Dp,
    fontSize: TextUnit,          // ← new param, replaces hardcoded 20.sp
    modifier: Modifier = Modifier,
    // ... rest unchanged
)
```

**Ghost tile:** `DraggableTile.draggableContent` also calls `TileCard(tile = tile, size = tileSizeDp, fontSize = fontSize)` — `fontSize` must be passed here too, otherwise the ghost renders at a different size.

### Pattern 4: LaunchedEffect Key for One-Shot Keyboard Show

**What:** Replace the boolean-valued key `uiState.tiles.isNotEmpty()` with a stable one-shot flag `uiState.keyboardRequested`.

**Problem with current code:** `LaunchedEffect(uiState.tiles.isNotEmpty())` — the key is `true` after the first word lengths are set. On rotation, the composition is recreated, Compose sees the key as "new" (it wasn't in the previous composition), so the effect fires and shows the keyboard even though the user didn't request it.

**Fix:** The flag `keyboardRequested` is set to `true` by the `SetWordLengths` reducer and never toggled back. On rotation, `GridViewModel` survives (ViewModel survives config changes), `keyboardRequested` is still `true`, but since the key value hasn't _changed_ from the perspective of this recomposition (it starts `true` and remains `true`), the `LaunchedEffect` does not re-execute.

Wait — there is a subtle distinction here. On rotation the Activity is destroyed and recreated, which means the entire composition is rebuilt. A `LaunchedEffect` with a stable key will run once when it first enters composition, regardless of whether the key "changed". This means the keyboard would still show on rotation.

**Correct approach:** The effect needs a key that is only `true` on first grid creation, not on recomposition after rotation. Options:

1. **Use `Unit` as key + `tiles.isEmpty()` guard inside** — fires once per Activity lifecycle, keyboard only shows if tiles exist. Problem: still fires on rotation.

2. **Use `keyboardRequested` as key + reset it after effect fires** — requires dispatching a `ClearKeyboardRequested` intent from within the effect. This is the cleanest approach: the ViewModel sets `keyboardRequested = true`; the LaunchedEffect consumes it and dispatches `ClearKeyboardRequested` which resets it to `false`. On rotation, `GridViewModel` survives with `keyboardRequested = false`, so the effect does not show the keyboard.

3. **`rememberSaveable { mutableStateOf(false) }` local trigger** — composable-local flag set true when SetWordLengths fires (observed via `LaunchedEffect(uiState.wordLengths)`). This is simpler but harder to test.

**Confidence note:** Approach 2 (two-way flag with `ClearKeyboardRequested` intent) is HIGH confidence correct. The CONTEXT.md description of D-09 describes approach 2 in essence ("the effect won't re-run because the key hasn't changed"). Because `GridViewModel` survives rotation, `keyboardRequested` remains `false` after being cleared, so the effect key is `false` on the first recomposition post-rotation — no re-fire.

### Pattern 5: Manifest Permission Unit Test

**What:** A JVM unit test that parses `AndroidManifest.xml` at the path used during the debug build and asserts `android.permission.INTERNET` is not declared.

**Approach using Robolectric (already in project):**

```kotlin
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ManifestPermissionsTest {
    @Test
    fun appDoesNotDeclareInternetPermission() {
        val pm = RuntimeEnvironment.getApplication().packageManager
        val packageInfo = pm.getPackageInfo(
            "com.example.xwordhelper",
            PackageManager.GET_PERMISSIONS,
        )
        val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
        assertFalse(
            "INTERNET permission must not be declared",
            permissions.contains("android.permission.INTERNET"),
        )
    }
}
```

**Alternative (plain XML parsing — no Robolectric dependency):**

```kotlin
class ManifestPermissionsTest {
    @Test
    fun androidManifestDoesNotDeclareInternetPermission() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val content = manifestFile.readText()
        assertFalse(
            "INTERNET permission must not be declared in AndroidManifest.xml",
            content.contains("android.permission.INTERNET"),
        )
    }
}
```

The plain-XML approach is simpler, requires no Robolectric context, and is harder to break via indirect transitive merges (which the PackageManager approach catches). **Recommendation:** Use the Robolectric-based PackageManager approach because Robolectric already merges manifest libraries into the final merged manifest — catching cases where a transitive dependency might accidentally add the permission. This aligns with Phase 2's established pattern of using `@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])`.

### Anti-Patterns to Avoid

- **Hardcoding dark color values in Material 3 color tokens:** `MaterialTheme.colorScheme.onSurface` already adapts for dark mode automatically. Only `FixedTileGreen` requires manual dark-mode branching because it uses a semantic colour not expressible as a Material 3 token.
- **Applying `minimumInteractiveComponentSize()` to the outer tile `Box`:** The outer `Box` renders the border and background. Expanding it would change the visual tile size and break the grid layout. Apply only to the inner clickable `Box`.
- **Setting `fontSize` as a `sp` literal based on tile density:** Pixel-density-independent font scaling requires working in `Dp` → `.sp` conversion, not in raw `sp` values.
- **Using `remember` for `WordLengthInput` text state:** `remember` does not survive configuration changes. `rememberSaveable` is required — it serialises the `String` value into `Bundle` automatically (primitive types don't need a custom `Saver`).

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| 48dp minimum touch area | Custom padding / larger visible tile | `Modifier.minimumInteractiveComponentSize()` | Handles accessibility size correctly, won't affect visual layout |
| Dark/light color scheme branching | `if (isDark)` scattered across composables | Single `XwordHelperTheme` + Material token colors | Centralized; Material 3 tokens adapt automatically once the scheme is wired |
| String state across rotation | Custom `Bundle` save/restore | `rememberSaveable { mutableStateOf("") }` | Built-in serialisation for primitive types; no extra code needed |
| Manifest permission detection | File-level string search | Robolectric `PackageManager.getPackageInfo(GET_PERMISSIONS)` | Catches transitive manifest merges; pattern already in use in the project |

---

## Common Pitfalls

### Pitfall 1: Manifest Theme Not DayNight-Capable

**What goes wrong:** `isSystemInDarkTheme()` returns `false` regardless of system setting — app is always light.

**Why it happens:** On Android, `isSystemInDarkTheme()` reads `Configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK`. This flag is only set correctly if the Activity's theme descends from a DayNight theme. With `@android:style/Theme.Material.Light.NoActionBar`, the uiMode night flag is never set.

**How to avoid:** Change the manifest `android:theme` attribute to `Theme.AppCompat.DayNight.NoActionBar` (requires `appcompat` dependency, not currently in project) or `@style/Theme.Material3.DayNight.NoActionBar` if using Material 3 XML resources. The minimal safe option is `android:theme="@style/Theme.Material3.DayNight.NoActionBar"` but this requires a `res/values/themes.xml` defining the style.

**Simplest correct approach:** Add `res/values/themes.xml` with a single theme that extends `@style/Theme.Material3.DayNight.NoActionBar` and reference it from the manifest. The `activity-compose` dependency already pulls in Material3 XML resources.

**Warning signs:** App renders with white background in system dark mode; `isSystemInDarkTheme()` test returns `false`.

### Pitfall 2: LaunchedEffect Keyboard Re-Shows on Rotation

**What goes wrong:** After rotating the device, the virtual keyboard pops up unexpectedly even though the user was not entering word lengths.

**Why it happens:** On rotation, the Activity is recreated and the composition is rebuilt. `LaunchedEffect` runs its block whenever the key first enters composition OR the key value changes. Any truthy, stable key will cause the effect to run once on every rotation.

**How to avoid:** Use the `keyboardRequested` flag pattern (D-09): set `true` by the `SetWordLengths` reducer, reset to `false` by a `ClearKeyboardRequested` intent dispatched from within the `LaunchedEffect` body after calling `show()`. On rotation, the flag is `false` (persisted in ViewModel), so the LaunchedEffect fires but its guard condition `if (uiState.keyboardRequested)` is not satisfied.

**Warning signs:** Keyboard appears during rotation smoke test; orientation test fails.

### Pitfall 3: `minimumInteractiveComponentSize()` Must Precede `size()` in Modifier Chain

**What goes wrong:** Touch target expansion has no effect.

**Why it happens:** `minimumInteractiveComponentSize()` works by providing a minimum constraint to the layout. If a `.size(x)` modifier comes first and x < 48dp, the size modifier has already collapsed the available space and the minimum interactive size modifier cannot expand it.

**How to avoid:** Place `minimumInteractiveComponentSize()` before any `.size()` call in the modifier chain.

**Warning signs:** Layout inspector shows touch area ≤ 24dp on a small tile at 360dp screen width.

### Pitfall 4: Ghost TileCard Missing `fontSize` Parameter

**What goes wrong:** The drag ghost renders with a different font size than the live tile — visually jarring.

**Why it happens:** `DraggableTile.draggableContent` creates a ghost `TileCard`. If `fontSize` is added to `TileCard`'s signature but the ghost call site is not updated, it uses the default value (or fails to compile).

**How to avoid:** The compiler will catch this if `fontSize` has no default value. Intentionally do not provide a default for `fontSize` in `TileCard` — make it required — so the ghost call site fails at compile time if forgotten.

### Pitfall 5: `detekt` ReturnCount Violation in Reduce Function

**What goes wrong:** Adding `ClearKeyboardRequested` to the `GridIntent` sealed class and `when` branch in `GridViewModel.reduce()` may push the function past the detekt threshold.

**Why it happens:** Each `is GridIntent.X ->` arm counts as a branch; detekt's `ReturnCount` and `WhenBranchesExpression` rules can trigger on large `when` blocks.

**How to avoid:** The `reduce()` function uses `when` as an expression (single return), not multiple `return` statements — this pattern does not trigger `ReturnCount`. Adding a new `when` arm for `ClearKeyboardRequested` should be safe. The same `@Suppress("MagicNumber")` file-level annotation pattern already established is sufficient.

---

## Code Examples

### XwordHelperTheme.kt (canonical pattern)

```kotlin
// Source: https://developer.android.com/develop/ui/compose/designsystems/material3
@Composable
fun XwordHelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
```

### FixedTileGreen dark-mode branching in TileCard.kt

```kotlin
// Source: CONTEXT.md D-03 / CLAUDE.md AppColors pattern
val backgroundColor = when {
    isDragging -> Color.Transparent
    tile.isFixed -> if (isSystemInDarkTheme()) FixedTileGreenDark else FixedTileGreen
    else -> Color.Transparent
}
```

### Font size computation in TileGrid

```kotlin
// Source: CONTEXT.md D-06, D-07
val tileSizeDp = rawTileSize.coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)
val fontSize = (tileSizeDp.value * 0.5f).coerceIn(10f, 22f).sp
```

### rememberSaveable for WordLengthInput

```kotlin
// Before (does not survive rotation):
var textValue by remember { mutableStateOf("") }

// After (survives rotation — String is a primitive Saver type):
var textValue by rememberSaveable { mutableStateOf("") }
```

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `remember` for all composable state | `rememberSaveable` for state that must survive config changes | Compose 1.0 stable (2021) | String, Int, Boolean auto-saved via Bundle |
| Manual touch target padding | `Modifier.minimumInteractiveComponentSize()` | Material 3 Compose 1.0 (2022) | Invisible layout expansion, no visual change |
| Hardcoded dark colors per composable | Single theme composable with `isSystemInDarkTheme()` | Material Design 3 (2022) | Centralised; Material tokens adapt automatically |
| Dynamic color guard via ContextCompat | `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S` | API 31 (Android 12, 2021) | Standard SDK_INT guard; no library wrapping needed |

**Deprecated/outdated:**
- `@android:style/Theme.Material.Light.NoActionBar` in manifest: Does not support DayNight. Replace with a style that extends a DayNight-capable parent.
- Hardcoded `20.sp` in `TileCard.kt` line 112: Replace with the computed `fontSize: TextUnit` parameter.

---

## Open Questions

1. **Whether `Theme.Material3.DayNight.NoActionBar` XML parent is available without an explicit XML dependency**
   - What we know: `activity-compose` and `compose-material3` are implementation dependencies. Neither guarantees a ready-made `Theme.Material3.DayNight.NoActionBar` XML style in `res`.
   - What's unclear: Whether a minimal `res/values/themes.xml` with `<style name="AppTheme" parent="Theme.Material3.DayNight.NoActionBar"/>` works without adding `material` or `appcompat` XML artifacts as explicit dependencies.
   - Recommendation: If `Theme.Material3.DayNight.NoActionBar` is not available, fall back to `Theme.AppCompat.DayNight.NoActionBar` by adding `implementation("androidx.appcompat:appcompat:1.7.0")` to `build.gradle.kts`. The planner should include a wave-0 probe task: attempt to compile with `Theme.Material3.DayNight.NoActionBar`; if it fails, switch to AppCompat.

2. **`ClearKeyboardRequested` intent vs. guard inside LaunchedEffect**
   - What we know: D-09 in CONTEXT.md specifies adding `keyboardRequested: Boolean = false` and keying `LaunchedEffect` off it.
   - What's unclear: CONTEXT.md says "rotation re-compositions see `keyboardRequested = true` but the effect won't re-run because the key hasn't changed" — this is only true if the ViewModel clears the flag before rotation, which requires an explicit `ClearKeyboardRequested` dispatch. If the flag stays `true`, the LaunchedEffect will re-run on rotation (it fires once when first entering composition).
   - Recommendation: The planner should spec both the `keyboardRequested` flag addition AND a `ClearKeyboardRequested` intent that sets it back to `false`. The `LaunchedEffect` body: `if (uiState.keyboardRequested) { show(); dispatch(ClearKeyboardRequested) }`.

---

## Environment Availability

Step 2.6: SKIPPED — Phase 7 is purely code/config changes within the existing Kotlin + Compose + Gradle project. No new external tools, services, or CLIs are required.

Current test suite runs successfully (`./gradlew app:testDebugUnitTest` — BUILD SUCCESSFUL, 28 tasks up-to-date as of 2026-06-08).

---

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit 4.13.2 + Robolectric 4.16.1 + Compose Test |
| Config file | `app/build.gradle.kts` — `testOptions { unitTests { isIncludeAndroidResources = true } }` |
| Quick run command | `./gradlew app:testDebugUnitTest` |
| Full suite command | `./gradlew app:testDebugUnitTest app:ktlintCheck app:detekt` |

### Phase Requirements → Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| RELY-01 | Keyboard does not reappear on rotation (keyboardRequested flag cleared) | unit (Robolectric) | `./gradlew app:testDebugUnitTest --tests "*.GridScreenOrientationTest"` | ❌ Wave 0 |
| RELY-01 | wordLengths input text preserved across rotation | unit (Robolectric) | `./gradlew app:testDebugUnitTest --tests "*.WordLengthInputSaveableTest"` | ❌ Wave 0 |
| RELY-02 | Manifest does not declare INTERNET permission | unit (Robolectric) | `./gradlew app:testDebugUnitTest --tests "*.ManifestPermissionsTest"` | ❌ Wave 0 |
| APPEAR-01 | `XwordHelperTheme` selects dark scheme when `darkTheme=true` | unit (Robolectric) | `./gradlew app:testDebugUnitTest --tests "*.XwordHelperThemeTest"` | ❌ Wave 0 |
| APPEAR-02 | `TileCard` renders with supplied `fontSize`, not hardcoded 20sp | unit (Robolectric) | `./gradlew app:testDebugUnitTest --tests "*.TileCardFontScaleTest"` | ❌ Wave 0 |
| APPEAR-03 | Tile clickable Box has touch area ≥ 48dp when tile visual size is 24dp | manual-only | N/A — layout inspector / device verification | — |

**Note on APPEAR-03 automation:** `minimumInteractiveComponentSize()` affects layout bounds, not semantics. Testing it programmatically requires `LayoutCoordinates` or `SemanticsLayoutNode` introspection, which is complex and fragile. Manual verification with the Layout Inspector is the standard practice.

### Sampling Rate

- **Per task commit:** `./gradlew app:testDebugUnitTest`
- **Per wave merge:** `./gradlew app:testDebugUnitTest app:ktlintCheck app:detekt`
- **Phase gate:** Full suite green before `/gsd:verify-work`

### Wave 0 Gaps

- [ ] `app/src/test/kotlin/com/example/xwordhelper/manifest/ManifestPermissionsTest.kt` — covers RELY-02
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenOrientationTest.kt` — covers RELY-01 (keyboard flag)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardFontScaleTest.kt` — covers APPEAR-02
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/XwordHelperThemeTest.kt` — covers APPEAR-01 (dark theme branching)

No new test framework installation needed — Robolectric and Compose Test are already in `testImplementation`.

---

## Project Constraints (from CLAUDE.md)

| Directive | Category | Impact on Phase 7 |
|-----------|----------|--------------------|
| Write code TDD: red-green-refactor | Process | Wave 0 creates failing tests for RELY-02, APPEAR-01, APPEAR-02 before implementation |
| Never commit directly to main; use feature branch | Branching | Phase executes on `feature/phase-1-project-setup` (current) or a new `gsd/phase-07-polish` branch |
| Use descriptive names over comments | Naming | `keyboardRequested`, `FixedTileGreenDark`, `XwordHelperTheme` — already descriptive per decisions |
| ktlint + detekt enforced pre-commit | Linting | All new files must pass `ktlintCheck` and `detekt` before commit; `@Suppress("MagicNumber")` file-level as needed |
| No external dependencies in v1 | Architecture | Confirmed: Phase 7 adds zero new dependencies |
| GSD workflow entry points for file changes | Process | All implementation must occur within `gsd:execute-phase` workflow |

---

## Sources

### Primary (HIGH confidence)
- `07-CONTEXT.md` — All implementation decisions (D-01 through D-11) locked by user discussion
- [Material Design 3 in Compose — Android Developers](https://developer.android.com/develop/ui/compose/designsystems/material3) — dynamic color scheme, `isSystemInDarkTheme()`, `MaterialTheme` composable pattern
- [API defaults — Compose Accessibility — Android Developers](https://developer.android.com/develop/ui/compose/accessibility/api-defaults) — `minimumInteractiveComponentSize()` documentation
- [Side-effects in Compose — Android Developers](https://developer.android.com/develop/ui/compose/side-effects) — `LaunchedEffect` key semantics

### Secondary (MEDIUM confidence)
- [remember vs rememberSaveable — RevenueCat Engineering](https://www.revenuecat.com/blog/engineering/remember-vs-remembersaveable/) — confirmed: `rememberSaveable` survives configuration changes; `String` primitives require no custom `Saver`
- [Dynamic themes with Compose and Material 3 — siddroid.com](https://siddroid.com/post/compose/dynamic-themes-with-compose-and-material-3/) — dynamic/static branching pattern verified against official docs
- [Dark Mode Android Material 3: Complete Guide — designdroid.in](https://designdroid.in/adark-mode-android-material-3-2026/) — `Theme.Material3.DayNight.NoActionBar` as preferred parent style

### Tertiary (LOW confidence — flag for validation)
- Robolectric `PackageManager.GET_PERMISSIONS` manifest test pattern — derived from Robolectric docs and issue tracker; not verified against an official code sample. Validate in Wave 0 task.

---

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH — all libraries already in project, versions pinned
- Architecture patterns: HIGH — canonical Android/Compose patterns, verified against official docs
- Pitfalls: HIGH — each pitfall verified against official documentation or project history
- Open Questions: LOW — two implementation-detail ambiguities noted; both have safe fallback paths

**Research date:** 2026-06-08
**Valid until:** 2026-07-08 (stable Compose BOM; 30-day validity)
