# Phase 2: State Model - Research

**Researched:** 2026-05-21
**Domain:** Kotlin MVI ViewModel, StateFlow, immutable data modelling, JUnit4 parameterized unit tests
**Confidence:** HIGH

---

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

- **D-01:** `GridUiState` holds a flat `tiles: List<Tile>` — no nested word grouping.
- **D-02:** `GridUiState` also carries `wordRanges: List<IntRange>` pre-computed from `wordLengths: List<Int>`. The ViewModel keeps these in sync; renderers and reducers use `wordRanges` directly without re-deriving.
- **D-03:** Word N's tiles are `tiles[wordRanges[N]]`. Cross-word swaps are flat index swaps — no sublist splitting.
- **D-04:** `Tile(id: Int, letter: Char?, isFixed: Boolean)`. `letter = null` means empty slot. `isFixed = true` only valid when `letter != null`.
- **D-05:** IDs are assigned sequentially from 0 when a grid is built (`SetWordLengths`). IDs restart from 0 on every grid rebuild — no continuity across resets.
- **D-06:** Intents sent via `fun handleIntent(intent: GridIntent)`. State exposed as `val uiState: StateFlow<GridUiState>`. No Channel; state transitions are synchronous in Phase 2.
- **D-07:** `GridIntent` sealed class contains exactly: `SetWordLengths`, `TypeLetter`, `SwapTiles`, `ToggleFixed`.
- **D-08:** Positions passed as flat indices into `tiles`. No `TileCoord(wordIndex, slotIndex)`.
- **D-09:** Swapping always produces a new `List<Tile>` object (immutability test required).
- **D-10:** A fixed tile (`isFixed = true`) cannot be swapped — `SwapTiles` involving a fixed tile is a no-op.
- **D-11:** `ToggleFixed` on an empty slot (`letter == null`) is a no-op.

### Claude's Discretion

- Exact field ordering, `data class` vs manual `equals/hashCode`, and internal helper function names.
- Whether `GridUiState` is a `data class` with `copy()` or a value class — use whichever is idiomatic.
- Test fixture helpers (e.g., `tileListOf()` builder) — design freely.

### Deferred Ideas (OUT OF SCOPE)

None — discussion stayed within phase scope.
</user_constraints>

---

## Summary

Phase 2 is a pure-Kotlin, no-UI phase: write `Tile`, `GridUiState`, `GridIntent`, and `GridViewModel` with `StateFlow`-backed MVI, then unit-test every reducer at the JVM layer. No Compose, no Android instrumentation. All decisions are locked in CONTEXT.md; research confirms the idiomatic patterns and fills in the testing infrastructure details.

The primary challenge is making `@RunWith(Parameterized::class)` and `runTest` coexist cleanly — they are compatible with a small `MainDispatcherRule` JUnit Rule and a companion object `@Parameterized.Parameters` provider. The second challenge is understanding which `androidx.lifecycle` dependency is actually needed: `lifecycle-viewmodel-ktx:2.10.0` covers `ViewModel` + `viewModelScope`. The existing test stack (JUnit4, MockK, Turbine 1.2.1, kotlinx-coroutines-test 1.10.1) covers everything; no new `testImplementation` dependencies are required.

**Primary recommendation:** Use `data class` for both `Tile` and `GridUiState` — `copy()` makes reducers idiomatic, and structural equality in tests is free. Add `lifecycle-viewmodel-ktx:2.10.0` to `implementation` in `app/build.gradle.kts` (and to `libs.versions.toml`). Add a `MainDispatcherRule` JUnit Rule to replace `Dispatchers.Main` in all ViewModel unit tests.

---

## Project Constraints (from CLAUDE.md)

| Directive | Constraint |
|-----------|-----------|
| TDD — red-green-refactor | Write failing test before each implementation class/function |
| Naming over comments | No comments to explain logic; use descriptive names |
| GSD Workflow Enforcement | All file changes go through GSD; no direct edits outside a GSD command |
| ktlint enforced | Trailing commas required on call and declaration sites; max line length 120 |
| detekt enforced | `MagicNumber` active — any raw integer literals in tests must be named constants or suppressed via `@Suppress("MagicNumber")` on the test class |
| No `@Suppress` in production code | `@Suppress` prohibition is implied by the "no comments" / clean-code ethos; use named constants in production code to avoid magic numbers |

---

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| `androidx.lifecycle:lifecycle-viewmodel-ktx` | `2.10.0` (stable, Nov 2025) | `ViewModel` base class + `viewModelScope` | Standard Android ViewModel; `viewModelScope` is the coroutine scope that survives config changes; `-ktx` is now empty shell but still the canonical artifact name |
| `kotlinx.coroutines.core` | transitive via coroutines-test `1.10.1` | `StateFlow`, `MutableStateFlow` | `StateFlow` is the idiomatic Compose-compatible observable state holder |
| Kotlin stdlib | `2.3.0` (via Kotlin plugin) | `data class`, `sealed class`, `List`, `IntRange` | Language |

### Testing (already in `testImplementation`)

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| JUnit4 | `4.13.2` | Test runner, assertions, Rules, `@RunWith(Parameterized::class)` | All unit tests |
| kotlinx-coroutines-test | `1.10.1` | `runTest`, `UnconfinedTestDispatcher`, `Dispatchers.setMain` | Any test touching `StateFlow` or `viewModelScope` |
| Turbine | `1.2.1` | `flow.test { awaitItem() }` for emission-sequence assertions | Prefer for multi-emission sequences; optional for single-state checks (`.value` + `assertEquals` is fine for simple assertions) |
| MockK | `1.14.3` | Mocks/stubs | Not needed for Phase 2 (no dependencies to mock); available if needed |

### New Dependency to Add

```toml
# libs.versions.toml
[versions]
lifecycle = "2.10.0"

[libraries]
lifecycle-viewmodel-ktx = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-ktx", version.ref = "lifecycle" }
```

```kotlin
// app/build.gradle.kts
implementation(libs.lifecycle.viewmodel.ktx)
```

**Version verification:** `lifecycle-viewmodel-ktx` 2.10.0 confirmed stable (released November 19, 2025) via Android Developers release notes.

---

## Architecture Patterns

### Recommended File Structure

```
app/src/main/kotlin/com/example/xwordhelper/
├── model/
│   ├── Tile.kt                  # data class Tile(id, letter, isFixed)
│   └── GridUiState.kt           # data class GridUiState(tiles, wordRanges, wordLengths)
├── intent/
│   └── GridIntent.kt            # sealed class GridIntent
└── viewmodel/
    └── GridViewModel.kt         # ViewModel + handleIntent + uiState StateFlow

app/src/test/kotlin/com/example/xwordhelper/
├── util/
│   └── MainDispatcherRule.kt    # JUnit Rule to set/reset Dispatchers.Main
├── model/
│   └── GridUiStateTest.kt       # wordRanges derivation — parameterised
└── viewmodel/
    └── GridViewModelTest.kt     # reducer behaviour tests
```

Alternatively, flatten into the root package if the team prefers minimal nesting — Claude's discretion.

### Pattern 1: data class State with copy()

**What:** Both `Tile` and `GridUiState` are `data class`. Reducers produce new instances via `copy()` or list reconstruction rather than mutation.

**When to use:** Always — Compose recomposition, `StateFlow` distinctUntilChanged, and test equality all depend on structural equality.

```kotlin
// Source: Kotlin docs + Android MVI guides (HIGH confidence)
data class Tile(
    val id: Int,
    val letter: Char?,
    val isFixed: Boolean,
)

data class GridUiState(
    val tiles: List<Tile> = emptyList(),
    val wordRanges: List<IntRange> = emptyList(),
    val wordLengths: List<Int> = emptyList(),
)
```

### Pattern 2: Sealed Class Intent

**What:** `GridIntent` as a sealed class ensures the `when` in `handleIntent` is exhaustive without an `else` branch.

```kotlin
// Source: standard Kotlin sealed class pattern (HIGH confidence)
sealed class GridIntent {
    data class SetWordLengths(val lengths: List<Int>) : GridIntent()
    data class TypeLetter(val index: Int, val char: Char) : GridIntent()
    data class SwapTiles(val fromIndex: Int, val toIndex: Int) : GridIntent()
    data class ToggleFixed(val index: Int) : GridIntent()
}
```

### Pattern 3: MVI ViewModel with StateFlow

**What:** `GridViewModel` extends `ViewModel`. Exposes `val uiState: StateFlow<GridUiState>` backed by a `MutableStateFlow`. `handleIntent` is a synchronous function (no Channel — per D-06) that calls a private reducer.

```kotlin
// Source: Android Developers coroutine testing docs (HIGH confidence)
class GridViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GridUiState())
    val uiState: StateFlow<GridUiState> = _uiState.asStateFlow()

    fun handleIntent(intent: GridIntent) {
        _uiState.value = reduce(_uiState.value, intent)
    }

    private fun reduce(state: GridUiState, intent: GridIntent): GridUiState =
        when (intent) {
            is GridIntent.SetWordLengths -> handleSetWordLengths(state, intent.lengths)
            is GridIntent.TypeLetter -> handleTypeLetter(state, intent.index, intent.char)
            is GridIntent.SwapTiles -> handleSwapTiles(state, intent.fromIndex, intent.toIndex)
            is GridIntent.ToggleFixed -> handleToggleFixed(state, intent.index)
        }
    // ... private reducer helpers
}
```

### Pattern 4: Immutable List Swap (D-09 invariant)

**What:** Swap produces a new `List<Tile>` — never mutates in place.

```kotlin
// Source: Kotlin stdlib idiom (HIGH confidence)
private fun List<Tile>.swapped(a: Int, b: Int): List<Tile> =
    toMutableList().also { it[a] = it[b]; it[b] = it[a] }.toList()
```

### Pattern 5: wordRanges Derivation

**What:** Given `wordLengths: List<Int>`, compute `wordRanges: List<IntRange>` as running cumulative sums.

```kotlin
// Source: Kotlin stdlib fold (HIGH confidence)
private fun computeWordRanges(lengths: List<Int>): List<IntRange> {
    var offset = 0
    return lengths.map { length ->
        (offset until offset + length).also { offset += length }
    }
}
```

### Pattern 6: MainDispatcherRule (test infrastructure)

**What:** Required because `viewModelScope` is hardcoded to `Dispatchers.Main`, which does not exist on the JVM test runner. The rule swaps it for a `TestDispatcher` before each test and resets it after.

```kotlin
// Source: Android Developers testing docs (HIGH confidence)
// app/src/test/kotlin/com/example/xwordhelper/util/MainDispatcherRule.kt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

### Pattern 7: Parameterized JUnit4 Tests for wordRanges

**What:** `@RunWith(Parameterized::class)` with a `companion object` that provides `@JvmStatic @Parameterized.Parameters` data. Used for the word-boundary parameterized tests required by Success Criterion 3.

**Constraint:** `@RunWith(Parameterized::class)` and `@RunWith(AndroidJUnit4::class)` cannot be combined. This is fine here — `wordRanges` derivation is pure Kotlin with no Android dependencies.

```kotlin
// Source: JUnit4 Parameterized + Kotlin gist (HIGH confidence)
@RunWith(Parameterized::class)
class WordRangesTest(
    private val inputLengths: List<Int>,
    private val expectedRanges: List<IntRange>,
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "lengths={0}")
        fun data(): Collection<Array<Any>> = listOf(
            arrayOf(listOf(3), listOf(0 until 3)),
            arrayOf(listOf(7, 3), listOf(0 until 7, 7 until 10)),
            arrayOf(listOf(5, 5, 5), listOf(0 until 5, 5 until 10, 10 until 15)),
            arrayOf(emptyList<Int>(), emptyList<IntRange>()),
        )
    }

    @Test
    fun derivesWordRangesCorrectly() {
        // call the function under test and assert expectedRanges
    }
}
```

### Pattern 8: StateFlow Testing with Turbine

**What:** For multi-step intent sequences, use Turbine's `test {}` block. For single-value assertions after a synchronous `handleIntent` call, accessing `.value` directly (with `UnconfinedTestDispatcher`) is sufficient.

```kotlin
// Source: Turbine README + Android Developers flow testing docs (HIGH confidence)
@get:Rule val mainDispatcherRule = MainDispatcherRule()

@Test
fun swapTilesEmitsNewListObject() = runTest {
    viewModel.uiState.test {
        val initial = awaitItem()         // initial emission from StateFlow
        viewModel.handleIntent(GridIntent.SwapTiles(0, 1))
        val afterSwap = awaitItem()
        assertNotSame(initial.tiles, afterSwap.tiles)
        cancel()
    }
}
```

### Anti-Patterns to Avoid

- **Mutating `tiles` in place:** Never `tiles[i] = x` on the existing list. Always reconstruct.
- **`Channel` for synchronous reducers:** D-06 explicitly forbids it; `StateFlow` direct assignment is correct for Phase 2.
- **`ToggleFixed` allowing toggle on null-letter tile:** Must guard with `if (tiles[index].letter == null) return state` before toggling.
- **`SwapTiles` moving fixed tiles:** Must guard with `if (tiles[fromIndex].isFixed || tiles[toIndex].isFixed) return state`.
- **Using `@Suppress` to skip detekt violations in production code:** Name constants instead (e.g., `val TILE_ID_START = 0`).

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Coroutine test dispatcher management | Manual `Dispatchers.setMain()` in every test | `MainDispatcherRule` JUnit Rule | Rule guarantees reset even on test failure; avoids leaking dispatcher state between tests |
| Flow emission assertion | Manual `collect { }` + flags | Turbine `test { awaitItem() }` | Turbine handles cancellation, timeouts, and unconsumed-event assertions automatically |
| Parameterized test data | Custom test base classes | `@RunWith(Parameterized::class)` + companion object | JUnit4 built-in; no extra dependency |

**Key insight:** The hardest part of this phase is not the data model (that's straightforward Kotlin) — it's the coroutine test infrastructure. The `MainDispatcherRule` pattern is the single most critical piece of boilerplate to get right. Without it, `viewModelScope.launch` in a ViewModel will throw `Module with the Main dispatcher had failed to initialize` on JVM.

---

## Common Pitfalls

### Pitfall 1: Missing Main Dispatcher in JVM Tests

**What goes wrong:** `IllegalStateException: Module with the Main dispatcher had failed to initialize` when constructing a `ViewModel` that uses `viewModelScope`.

**Why it happens:** `viewModelScope` is bound to `Dispatchers.Main`, which requires the Android looper. On JVM test runners the looper doesn't exist.

**How to avoid:** Use `MainDispatcherRule` (Pattern 6 above) or call `Dispatchers.setMain(UnconfinedTestDispatcher())` in `@Before` and `Dispatchers.resetMain()` in `@After`.

**Warning signs:** Test passes in isolation but fails in suite; stack trace mentions `kotlinx.coroutines.android.AndroidDispatcherFactory`.

### Pitfall 2: StateFlow Conflation Swallowing Emissions

**What goes wrong:** Calling `handleIntent` twice rapidly inside `runTest` and finding that Turbine only sees one emission.

**Why it happens:** `StateFlow` conflates identical values AND can conflate distinct values if the collector hasn't had a chance to collect the first emission before the second is set.

**How to avoid:** With `UnconfinedTestDispatcher`, coroutines run eagerly; distinct state emissions will each be observed. If using `StandardTestDispatcher`, call `advanceUntilIdle()` between intent calls. Prefer `UnconfinedTestDispatcher` for Phase 2's synchronous reducers.

**Warning signs:** `awaitItem()` times out; test sees fewer items than expected.

### Pitfall 3: Parameterized + `runTest` Interaction

**What goes wrong:** `@RunWith(Parameterized::class)` tests that use `runTest` internally work fine, but developers sometimes try to use both `@RunWith(Parameterized::class)` and `@RunWith(AndroidJUnit4::class)` on the same class.

**Why it happens:** Each test class can only have one `@RunWith` annotation.

**How to avoid:** For `wordRanges` derivation, there is no Android dependency, so `@RunWith(Parameterized::class)` alone is sufficient. `runTest` works inside parameterized tests without a special runner.

**Warning signs:** Compilation error about duplicate `@RunWith`; or tests silently not running.

### Pitfall 4: detekt MagicNumber in Test Parameters

**What goes wrong:** `detekt` flags integer literals in `@Parameterized.Parameters` data as magic numbers.

**Why it happens:** The project's `detekt.yml` has `MagicNumber: active: true`.

**How to avoid:** Two options — (a) use named constants for test indices and lengths (`private const val SEVEN = 7` is absurd; prefer option b), or (b) add `@Suppress("MagicNumber")` to the parameterized test class. In test code, suppression is acceptable since detekt's MagicNumber rule is primarily aimed at production logic. The CLAUDE.md prohibition on `@Suppress` is a naming-over-comments principle for production code; test fixture data suppression is reasonable.

**Warning signs:** `./gradlew detekt` fails with MagicNumber violations in `WordRangesTest.kt`.

### Pitfall 5: `isFixed = true` on an Empty Tile

**What goes wrong:** A `ToggleFixed` reducer that doesn't guard against `letter == null` would allow `isFixed = true` on an empty tile, violating D-04.

**Why it happens:** Forgetting the guard condition.

**How to avoid:** First line of `handleToggleFixed`: `if (state.tiles[index].letter == null) return state`.

**Warning signs:** Test for D-11 fails; or downstream Phase 6 fixed-tile drag guard is unreliable.

### Pitfall 6: `SwapTiles` with Same Index

**What goes wrong:** Swapping a tile with itself (`fromIndex == toIndex`) produces a new list object but leaves content identical. The immutability test (D-09) still passes because a new object is created, but it's a no-op that wastes allocations.

**Why it happens:** Missing guard in the swap reducer.

**How to avoid:** Guard: `if (fromIndex == toIndex) return state`. Alternatively, document this as an acceptable no-op swap (both produce a new list). The success criteria only require a new list object on swap — same-index is edge case. Make a deliberate decision and encode it as a test.

---

## Code Examples

### Complete Tile Model

```kotlin
// Source: locked decision D-04; standard Kotlin data class (HIGH confidence)
data class Tile(
    val id: Int,
    val letter: Char?,
    val isFixed: Boolean,
)
```

### SwapTiles Reducer

```kotlin
// Source: Kotlin stdlib (HIGH confidence)
private fun handleSwapTiles(state: GridUiState, from: Int, to: Int): GridUiState {
    if (from == to) return state
    val tiles = state.tiles
    if (tiles[from].isFixed || tiles[to].isFixed) return state
    val newTiles = tiles.toMutableList().also {
        it[to] = tiles[from]
        it[from] = tiles[to]
    }.toList()
    return state.copy(tiles = newTiles)
}
```

### SetWordLengths Reducer

```kotlin
// Source: Kotlin stdlib (HIGH confidence)
private fun handleSetWordLengths(state: GridUiState, lengths: List<Int>): GridUiState {
    val ranges = computeWordRanges(lengths)
    val tiles = lengths.flatMapIndexed { wordIndex, length ->
        List(length) { slotIndex ->
            Tile(
                id = ranges[wordIndex].first + slotIndex,
                letter = null,
                isFixed = false,
            )
        }
    }
    return GridUiState(tiles = tiles, wordRanges = ranges, wordLengths = lengths)
}

private fun computeWordRanges(lengths: List<Int>): List<IntRange> {
    var offset = 0
    return lengths.map { length ->
        (offset until offset + length).also { offset += length }
    }
}
```

### Immutability Test (D-09)

```kotlin
// Source: success criterion 2 + Kotlin identity check (HIGH confidence)
@Test
fun swapTilesProducesNewListInstance() = runTest {
    viewModel.handleIntent(GridIntent.SetWordLengths(listOf(3)))
    val before = viewModel.uiState.value.tiles
    viewModel.handleIntent(GridIntent.SwapTiles(0, 1))
    val after = viewModel.uiState.value.tiles
    assertNotSame(before, after)
}
```

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `LiveData` for ViewModel state | `StateFlow` | ~2021 (Kotlin 1.5 / Compose GA) | Compose collects `StateFlow` natively; `LiveData` requires extra `observeAsState()` adapter |
| `Channel` for intents | Direct `handleIntent()` function | 2022–2023 | Channels add complexity for simple synchronous reducers; direct function calls are easier to test and reason about |
| `runBlockingTest` | `runTest` | kotlinx-coroutines-test 1.6.0 | `runBlockingTest` deprecated; `runTest` handles virtual time automatically |
| `lifecycle-viewmodel-ktx` as API source | `lifecycle-viewmodel` (the non-ktx artifact is now empty) | lifecycle 2.8.0 | Both artifact names work; under the hood, all APIs live in `lifecycle-viewmodel` |

**Deprecated/outdated:**
- `runBlockingTest`: removed in kotlinx-coroutines-test 1.7+; always use `runTest`.
- `TestCoroutineDispatcher`: replaced by `StandardTestDispatcher` / `UnconfinedTestDispatcher`.

---

## Environment Availability

Step 2.6: SKIPPED — Phase 2 is purely code/model changes. No external services, databases, CLI tools, or runtimes beyond the JDK are required. The Gradle build and JVM test runner are already verified working from Phase 1.

---

## Runtime State Inventory

Step 2.5: SKIPPED — Phase 2 is a greenfield addition (new source files). No rename, rebrand, or migration. No runtime state to audit.

---

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit4 4.13.2 |
| Config file | none — JUnit4 is detected by the AGP test runner automatically |
| Quick run command | `./gradlew :app:testDebugUnitTest --tests "com.example.xwordhelper.*"` |
| Full suite command | `./gradlew :app:testDebugUnitTest` |

### Phase Requirements to Test Map

Phase 2 has no formal requirement IDs (it is a foundational phase). The four Success Criteria from the ROADMAP serve as the test targets:

| Criterion | Behavior | Test Type | Automated Command |
|-----------|----------|-----------|-------------------|
| SC-1: all reducers | TypeLetter, SwapTiles, ToggleFixed, reject fixed drag | unit | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` |
| SC-2: new list on swap | `assertNotSame(before.tiles, after.tiles)` | unit | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest.swapTilesProducesNewListInstance"` |
| SC-3: wordRanges derivation | parameterized across multiple `wordLengths` inputs | unit | `./gradlew :app:testDebugUnitTest --tests "*.WordRangesTest"` |
| SC-4: GridUiState self-contained | structural review + compile-time check (no composable that calls outside state) | manual | N/A — enforced by Phase 3 not reaching outside the object |

### Sampling Rate

- **Per task commit:** `./gradlew :app:testDebugUnitTest`
- **Per wave merge:** `./gradlew :app:testDebugUnitTest ktlintCheck detekt`
- **Phase gate:** Full suite green before `/gsd:verify-work`

### Wave 0 Gaps

- [ ] `app/src/test/kotlin/com/example/xwordhelper/util/MainDispatcherRule.kt` — shared rule for all ViewModel tests; covers SC-1, SC-2
- [ ] `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` — covers SC-1, SC-2
- [ ] `app/src/test/kotlin/com/example/xwordhelper/model/WordRangesTest.kt` — parameterized; covers SC-3

---

## Open Questions

1. **Where does `computeWordRanges` live?**
   - What we know: It's a pure function with no state.
   - What's unclear: Private method on `GridViewModel`, or a top-level function in `GridUiState.kt`, or a companion object utility?
   - Recommendation: Private function on `GridViewModel` is simplest and keeps the reducer self-contained. If Phase 3 composables need to call it directly, promote to top-level at that point.

2. **Out-of-bounds index handling in reducers**
   - What we know: D-04 through D-11 define invariants; none address what happens if `TypeLetter(index = 999)` is sent to a 3-tile grid.
   - What's unclear: Throw, no-op, or assertion?
   - Recommendation: Silent no-op (return state unchanged) is safest for a v1 UI — the UI will never generate out-of-bounds indices; handling is defensive.

3. **`GridUiState` initial state**
   - What we know: `MutableStateFlow(GridUiState())` initializes to an empty grid.
   - What's unclear: Should the initial state require a `wordLengths` of `listOf(7)` default, or truly empty?
   - Recommendation: Empty (`tiles = emptyList(), wordRanges = emptyList()`) — the UI in Phase 3 will drive `SetWordLengths` before rendering anything.

---

## Sources

### Primary (HIGH confidence)

- Android Developers — [Testing Kotlin coroutines on Android](https://developer.android.com/kotlin/coroutines/test) — `MainDispatcherRule` pattern, `runTest`, `UnconfinedTestDispatcher`
- Android Developers — [Lifecycle releases](https://developer.android.com/jetpack/androidx/releases/lifecycle) — `lifecycle-viewmodel-ktx` 2.10.0 stable confirmed November 2025
- [Turbine README (trunk)](https://github.com/cashapp/turbine/blob/trunk/README.md?plain=1) — `test {}`, `testIn {}`, `awaitItem()` API
- Android Developers — [Testing flows](https://developer.android.com/kotlin/flow/test) — StateFlow `.value` direct assertion pattern

### Secondary (MEDIUM confidence)

- [JUnit4 Parameterized Kotlin gist (rossharper)](https://gist.github.com/rossharper/8f6c3c169b6b5c23e12c) — `@RunWith(Parameterized::class)` + `companion object` + `@JvmStatic` pattern, verified against JUnit4 docs
- [Unit Testing ViewModel with Kotlin Flow and StateFlow — OutcomeSchool](https://outcomeschool.com/blog/unit-testing-viewmodel-with-kotlin-flow-and-stateflow) — StateFlow `.value` assertion vs Turbine comparison
- [Testing Android Flows in ViewModel with Turbine — Tomas Repcik](https://tomasrepcik.dev/blog/2023/2023-06-08-testing-turbine/) — `turbineScope` + `backgroundScope` multi-flow pattern

### Tertiary (LOW confidence)

- None — all critical claims are backed by official sources or primary documentation.

---

## Metadata

**Confidence breakdown:**

- Standard stack: HIGH — versions confirmed against official Android Developers release page
- Architecture patterns: HIGH — all patterns from official Android docs or Kotlin stdlib
- Pitfalls: HIGH — derived from existing Phase 1 lessons + official coroutine testing docs
- Parameterized test interaction: MEDIUM — confirmed compatible in principle; actual `@RunWith(Parameterized::class)` + `runTest` combo is well-documented in Kotlin community articles

**Research date:** 2026-05-21
**Valid until:** 2026-08-21 (stable APIs; re-check if AGP or lifecycle major version bumps)
