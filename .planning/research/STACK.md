# Stack Research: v1.1

**Project:** Xword Helper — Smart Input & Word Wrap milestone
**Researched:** 2026-06-10
**Scope:** Only additions or changes needed for smart input parsing, word wrap, and the input tooltip.
**Existing stack not re-researched:** Kotlin 2.3.0, Compose BOM 2026.04.01 (Material3 1.4.0, Foundation 1.11.0), AGP 9.2.0, Room, DataStore, compose-dnd 0.4.0, MVI ViewModel, ktlint + detekt + lefthook.

---

## New Dependencies

**None required.**

All three v1.1 features can be implemented entirely with the existing BOM and Kotlin stdlib. No new `build.gradle` entries are needed.

| Feature | Implementation approach | Library |
|---------|------------------------|---------|
| Smart input parsing | Pure Kotlin `Regex` + `String.split()` in a use-case / parser class | Kotlin stdlib (already on classpath) |
| Word wrap layout | `FlowRow` from `androidx.compose.foundation:foundation-layout` (already in BOM) | Foundation 1.11.0 via BOM |
| Input tooltip | `TooltipBox` + `RichTooltip` from `androidx.compose.material3:material3` (already in BOM) | Material3 1.4.0 via BOM |

---

## Changed Configuration

### @OptIn annotation required for FlowRow

`FlowRow` carries `@ExperimentalLayoutApi` in Foundation 1.11.0. It has not been promoted to stable in any released version through the 1.11.x series. The API is production-quality — it ships in Google samples and is documented in official Android Developers guides — but the opt-in annotation is still required.

Add `@OptIn(ExperimentalLayoutApi::class)` to every composable that uses `FlowRow` directly, or add a module-wide suppression in the Gradle build file:

```kotlin
// app/build.gradle.kts  (existing freeCompilerArgs block)
kotlinOptions {
    freeCompilerArgs += listOf(
        "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi"
    )
}
```

Prefer the per-call-site `@OptIn` over the module-wide suppression — the word-wrap tile row is a small, isolated composable, so the annotation is locally visible and self-documenting.

No other build config changes are required.

---

## What NOT to Add

**A third-party parsing library (ANTLR, kotlinx.serialization, arrow-kt parsers, etc.)** — the input grammar is simple (letters, commas, spaces, digit runs). A single Kotlin `Regex` or a short hand-written state machine handles all documented formats. Pulling in a parser-combinator or grammar library would add a dependency, increase APK size, and far exceed the complexity of the actual problem.

**A third-party tooltip / popover library** — Material3 1.4.0 (already in the BOM) ships `TooltipBox` with `RichTooltip`, which supports optional title text, body text, and an action button, and can be triggered on tap via `tooltipState.show()` in a coroutine. That covers the ⓘ info-icon popover pattern completely. Using `AlertDialog` is also an acceptable alternative if a modal-dismiss pattern is preferred over the anchored popup; both are in the existing stack.

**FlexBox (Foundation 1.11.0-alpha)** — the alpha `FlexBox` composable introduced in 1.11.0-alpha04 is a more powerful superset of `FlowRow`, but it is pre-release and not in the 2026.04.01 BOM. `FlowRow` from the stable BOM is sufficient: word-wrap tiles need wrapping-with-equal-width-children, which is exactly what `FlowRow` + `Modifier.weight(1f)` inside `FlowRowScope` provides.

**LazyGrid or LazyRow for the tile layout** — lazy layouts defer measurement and break drag-ghost offset calculations. The existing architecture already avoids them for the main tile grid; the same reasoning applies to continuation rows produced by word wrap.

---

## Implementation Notes for Roadmap Author

### Smart input parsing (pure Kotlin)

The parser is stateless logic in a plain `class InputParser` (no Android dependencies). It lives in the domain layer and is fully unit-testable on JVM without Robolectric. Supported formats to target:

- Letters only: `"decanters"` → one word, 9 tiles
- Comma/space-separated: `"dec,anter"` or `"dec anter"` → two words, lengths [3, 5]
- Leading lengths: `"4,3decanters"` → two words of 4 and 3, first 7 letters pre-fill
- Trailing lengths: `"decanters4,3"` → same, trailing lengths declare the split
- Mixed case tolerance: `"DECA"` normalised to upper-case

The parser produces a `ParsedInput` value type: `data class ParsedInput(val words: List<WordSpec>)` where `WordSpec` holds `length: Int` and `prefillLetters: List<Char?>`. This feeds directly into the existing `GridIntent.SetWordLengths` and a new intent for pre-fill.

### Word wrap layout

`FlowRow` wraps tiles automatically when they exceed the available width. Each tile is a fixed `dp` width; `FlowRow` breaks the row at the natural tile boundary — no explicit `maxItemsInEachRow` calculation needed if tiles are sized consistently. The word-wrap "continuation row" is visual only: the underlying `Word` data model is unchanged; a word is still a flat `List<TileState>`.

### Input tooltip

```kotlin
val tooltipState = rememberTooltipState()
val scope = rememberCoroutineScope()

TooltipBox(
    positionProvider = TooltipDefaults.rememberRichTooltipPositionProvider(),
    tooltip = {
        RichTooltip(title = { Text("Input formats") }) {
            Text("\"decanters\" — 9 tiles\n\"4,3 decanters\" — two words")
        }
    },
    state = tooltipState,
) {
    IconButton(onClick = { scope.launch { tooltipState.show() } }) {
        Icon(Icons.Outlined.Info, contentDescription = "Input help")
    }
}
```

`TooltipBox` and `RichTooltip` are stable public API in Material3 1.4.0. The `tooltipState.show()` coroutine call enables tap-to-show rather than long-press-only, which is the right UX for an ⓘ icon.

---

## Confidence

| Area | Level | Notes |
|------|-------|-------|
| No new dependencies needed | HIGH | All three features map directly to existing BOM APIs verified against official docs |
| FlowRow `@ExperimentalLayoutApi` requirement | HIGH | Confirmed by official Android Developers package summary and Google Source history — annotation present through Foundation 1.11.x |
| `TooltipBox` / `RichTooltip` stable in Material3 1.4.0 | HIGH | Documented as stable component in official Android Developers tooltip guide; `tooltipState.show()` tap trigger confirmed in official advanced example |
| `FlowRow` fitness for fixed-width tile wrapping | MEDIUM | `FlowRow` is the documented approach for wrapping composables; fitness for equal-width draggable tiles should be verified with a short spike — existing compose-dnd drag ghost uses absolute offset so FlowRow's multi-row layout should not conflict, but this is unverified on device |
| Smart input parsing approach (pure Kotlin) | HIGH | Kotlin stdlib `Regex` is the standard approach; no external parser needed; confirmed by multiple Android Developers examples |

---

## Sources

- [Compose Material 3 release notes — 1.4.0 stable](https://developer.android.com/jetpack/androidx/releases/compose-material3)
- [Tooltip component guide — Android Developers](https://developer.android.com/develop/ui/compose/components/tooltip)
- [Flow layouts in Compose — Android Developers](https://developer.android.com/develop/ui/compose/layouts/flow)
- [Compose Foundation release notes — 1.11.2 stable](https://developer.android.com/jetpack/androidx/releases/compose-foundation)
- [FlowRow API reference — composables.com](https://composables.com/jetpack-compose/androidx.compose.foundation/foundation-layout/composable-functions/FlowRow/api)
- [Tooltips in Compose Material 3 — ProAndroidDev](https://proandroiddev.com/tooltips-in-compose-material-3-14b49cbaf4dd)
- [Kotlin Regex — official API docs](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/-regex/)
