# Phase 7: Polish - Context

**Gathered:** 2026-06-08
**Status:** Ready for planning

<domain>
## Phase Boundary

Deliver five requirements that make the app Play Store–ready: orientation state preservation (RELY-01), offline proof (RELY-02), dark/light mode (APPEAR-01), font auto-scaling (APPEAR-02), and 48dp touch targets (APPEAR-03).

This phase does NOT add new gestures, new screens, new features, or dictionary lookup. It polishes what already exists.

</domain>

<decisions>
## Implementation Decisions

### Dark Mode (APPEAR-01)
- **D-01:** Use **Material 3 dynamic color** — `dynamicLightColorScheme` / `dynamicDarkColorScheme` on Android 12+ (API 31+), with static `lightColorScheme` / `darkColorScheme` fallback for older devices. Detected via `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`.
- **D-02:** The Activity-level theme must change: replace manifest `@android:style/Theme.Material.Light.NoActionBar` with a `Theme.AppCompat.DayNight.NoActionBar` (or `android:theme` that supports `forceDarkAllowed`). The Compose wrapper becomes a project-specific `XwordHelperTheme` composable that handles the dynamic/static branching.
- **D-03:** `FixedTileGreen` adapts for dark mode — a separate `FixedTileGreenDark` color is defined (e.g. `Color(0xFF2E7D32)` — Material green-800). The green is selected via `isSystemInDarkTheme()` at the composable level, NOT via Material 3 color tokens (which may produce non-green tints).

### Touch Targets (APPEAR-03)
- **D-04:** Use `Modifier.minimumInteractiveComponentSize()` on each tile's clickable `Box`. This expands the touch area to 48dp invisibly without changing the visual tile size. Touch areas may overlap on dense grids — the closest tile wins (standard Android behavior). No layout restructuring needed.
- **D-05:** `TILE_MIN_SIZE` remains at 24dp (visual floor). Visual legibility is handled by font scaling (D-07). The 48dp touch area is a separate concern from the visual size.

### Font Scaling (APPEAR-02)
- **D-06:** Font size scales **proportionally with tile size**: `fontSize = (tileSizeDp * 0.5f).sp`, clamped to a minimum of `10.sp` and maximum of `22.sp`. This ensures letters remain legible as tiles shrink for long words on small screens.
- **D-07:** The `TileCard` composable receives `fontSize: TextUnit` as a parameter (not hardcoded). `GridScreen` / `TileGrid` computes `fontSize` from `tileSizeDp` and passes it down.

### Orientation State (RELY-01)
- **D-08:** Grid state (tiles, letters, fixed status, word lengths, cursor) already survives rotation via the `GridViewModel` — no changes needed there.
- **D-09:** Fix the keyboard re-appear bug: add a `keyboardRequested: Boolean = false` flag to `GridUiState`. The `SetWordLengths` reducer sets `keyboardRequested = true`; the `LaunchedEffect` in `GridScreen` keys off this flag (not `tiles.isNotEmpty()`). Rotation re-compositions see `keyboardRequested = true` but the effect won't re-run because the key hasn't changed.
- **D-10:** `WordLengthInput` text field state changes from `remember` to `rememberSaveable` — one-line fix to preserve input text across rotation.

### Offline Verification (RELY-02)
- **D-11:** No network code exists — RELY-02 is already architecturally satisfied. Verification is a **unit test** that parses `AndroidManifest.xml` and asserts that `android.permission.INTERNET` is not declared. This test lives in `src/test/` alongside other unit tests and will catch any future accidental INTERNET permission addition.

### Claude's Discretion
- Exact static fallback colors for `lightColorScheme` and `darkColorScheme` (seed color should be the app's default tile border/outline — a neutral blue-gray is appropriate).
- Whether `XwordHelperTheme` lives in `ui/theme/Theme.kt` (standard location) or inline in `MainActivity`.
- Exact font-scaling formula constants if 0.5× turns out to produce illegible letters at device testing time — tweak within the proportional approach.
- Test method name and exact XML parsing approach for the manifest test.

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — RELY-01, RELY-02, APPEAR-01, APPEAR-02, APPEAR-03 (all Phase 7 targets)

### Prior Phase Architecture
- `.planning/phases/03-grid-rendering/03-CONTEXT.md` — D-08 (tile size formula), D-09 (no horizontal scroll — all tiles simultaneously visible), D-04 (FixedTileGreen light green)
- `.planning/phases/06-fix-unfix/06-CONTEXT.md` — D-01/D-02 (double-tap gesture + clickable coexist), D-03 (DraggableItem enabled = !tile.isFixed)

### Existing Code (read before modifying)
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — hardcoded `20.sp` font (line ~87); receives `size: Dp` — needs `fontSize: TextUnit` parameter added
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — `TILE_MIN_SIZE`, `TILE_MAX_SIZE`, `tileSizeDp` computation in `TileGrid`; `LaunchedEffect(uiState.tiles.isNotEmpty())` (keyboard trigger to fix)
- `app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt` — `remember { mutableStateOf("") }` to change to `rememberSaveable`
- `app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt` — bare `MaterialTheme {}` wrapper; needs `XwordHelperTheme {}` replacement
- `app/src/main/kotlin/com/example/xwordhelper/ui/theme/AppColors.kt` — defines `FixedTileGreen`; needs `FixedTileGreenDark` added
- `app/src/main/AndroidManifest.xml` — uses `@android:style/Theme.Material.Light.NoActionBar`; no INTERNET permission (correct)
- `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` — add `keyboardRequested: Boolean = false`

### Project
- `.planning/PROJECT.md` — Core value (fast, tactile), offline constraint, Play Store target

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `BoxWithConstraints` in `TileGrid`: already used for tile-size computation — `tileSizeDp` is available where font size needs to be computed
- `MaterialTheme.colorScheme.onSurface`: already used for tile letter color in `TileCard` — will automatically adapt once the color scheme is wired correctly
- `MaterialTheme.colorScheme.outline`, `.primary`, `.secondary`: already used for tile borders — all adapt for free once the theme is correct

### Established Patterns
- Phase 2 D-01 (UnconfinedTestDispatcher): ViewModel tests are JVM unit tests — the manifest test should follow the same pattern (JVM, `src/test/`)
- Phase 3 D-07 (silent ignore): No error UI needed for offline mode — it already works silently

### Integration Points
- `MainActivity.kt`: single entry point for theme — replace `MaterialTheme {}` with `XwordHelperTheme {}` here
- `TileGrid` composable: compute `fontSize` alongside `tileSizeDp`, pass to `DraggableTile` → `TileCard`
- `DraggableTile`: forward `fontSize` to both the ghost `TileCard` and the live `TileCard`
- `GridUiState`: add `keyboardRequested` flag; `SetWordLengths` reducer sets it true

</code_context>

<specifics>
## Specific Ideas

- Material 3 dynamic color setup: `if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { dynamicLightColorScheme(context) } else { lightColorScheme() }` — standard idiom from Material 3 documentation.
- `minimumInteractiveComponentSize()` should be applied to the innermost clickable `Box` in `TileCard`, not the outer `Box` — so it doesn't conflict with the border/background rendering.
- Font formula: `(tileSizeDp.value * 0.5f).sp` with `coerceIn(10f, 22f).sp`. At 24dp tile → 12sp. At 48dp tile → 24sp → clamped to 22sp. At 56dp → 28sp → clamped to 22sp.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 07-polish*
*Context gathered: 2026-06-08*
