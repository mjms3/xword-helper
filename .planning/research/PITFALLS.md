# Domain Pitfalls: Android Drag-and-Drop Letter Tile App

**Domain:** Android gesture-heavy tile grid UI (Jetpack Compose)
**Researched:** 2026-05-20
**Scope:** Xword Helper — anagram scratch pad with drag-and-drop, fixed/unfixed tiles, multi-row grid

---

## Critical Pitfalls

Mistakes that cause rewrites or major functionality loss.

---

### Pitfall 1: Combining Gesture Detectors in a Single `pointerInput` Block

**What goes wrong:** Two gesture detectors placed inside one `Modifier.pointerInput { }` block silently fail. The first `detect*` call suspends the coroutine indefinitely; every detector after it is unreachable dead code. No error is thrown — the second gesture simply never fires.

This is directly relevant because the app needs `detectDragGesturesAfterLongPress` (drag) AND `detectTapGestures` (double-tap to toggle fix). If both are placed in one block, one will silently not work.

**Why it happens:** Each `detect*` function is a suspending function that occupies the coroutine. The Compose gesture system doesn't chain them automatically.

**Consequences:** The fix/unfix double-tap gesture appears broken while drag works, or vice versa, depending on order — with no diagnostic output to explain why.

**Prevention:**
- Use separate chained `Modifier.pointerInput` instances for each detector:
  ```kotlin
  Modifier
      .pointerInput(Unit) { detectDragGesturesAfterLongPress(...) }
      .pointerInput(Unit) { detectTapGestures(onDoubleTap = { ... }) }
  ```
- Alternatively, drop down to `awaitEachGesture` with manual pointer tracking for full control over the long-press → drag → double-tap decision tree.

**Warning signs:** A gesture works in isolation but stops working when a second gesture is added. No crash or warning.

**Phase:** Foundation / gesture layer (whichever phase introduces the fix-toggle and drag together).

---

### Pitfall 2: Stale State Captured in `pointerInput` Lambda

**What goes wrong:** `Modifier.pointerInput(Unit)` with `Unit` as the key never restarts the gesture coroutine after initial composition. Any mutable state captured at composition time — such as the `isFixed` flag for a tile, the tile's current index, or the grid configuration — is frozen to its initial value for the lifetime of the composable. Dragging a tile updates state but the gesture handler still reads the old value.

**Why it happens:** Using `Unit` as key is idiomatic for "start once, never restart." It is correct only when the lambda never reads state that can change between gestures.

**Consequences:** A tile drag handler reads a stale `isFixed = false` even after the user fixed the tile. Dragging a fixed tile moves it when it should not.

**Prevention:**
- For state that changes but should not restart the coroutine, use `rememberUpdatedState`:
  ```kotlin
  val currentIsFixed by rememberUpdatedState(tile.isFixed)
  Modifier.pointerInput(Unit) {
      detectDragGesturesAfterLongPress(
          onDragStart = { if (currentIsFixed) cancel() ... }
      )
  }
  ```
- For state whose change should restart the handler entirely, pass it as the key: `pointerInput(tile.isFixed) { ... }`.

**Warning signs:** Gesture behavior matches the tile's state at the moment it was last composed, not its current state. Fixed tiles can still be dragged after the first interaction cycle.

**Phase:** Gesture layer / tile state model.

---

### Pitfall 3: Mutable List Mutation Not Triggering Recomposition

**What goes wrong:** Tile state held in a `mutableListOf()` or `ArrayList` — and passed to `mutableStateOf` — does not trigger recomposition when items inside the list are mutated in place (e.g., swapping indices or toggling `isFixed`). Compose tracks object references, not structural equality of contents.

**Why it happens:** `mutableStateOf(myMutableList)` only observes whether the reference changes. Calling `list[i] = newTile` replaces content but keeps the same list object. Compose sees no change and skips recomposition.

**Consequences:** The grid visually freezes or shows stale positions after a drag-and-drop swap. The logical state has changed but the UI has not updated.

**Prevention:**
- Model tile state as `State<List<Tile>>` (immutable list) via `mutableStateOf`:
  ```kotlin
  var tiles by mutableStateOf(listOf(...))
  // Mutation:
  tiles = tiles.toMutableList().also { it[from] = it[to].also { _ -> it[to] = it[from] } }.toList()
  ```
- Or use `mutableStateListOf()` from Compose, which wraps a `SnapshotStateList` that does track structural mutations.
- Never call `.clear()`, `.add()`, or index assignment on a plain `MutableList` held behind `mutableStateOf`.

**Warning signs:** Drag completes without any visual update; adding a debug log shows the state object was modified but `recomposition count` did not increment.

**Phase:** State model — must be correct before gesture layer is built on top.

---

### Pitfall 4: Long-Press to Drag vs. Double-Tap to Fix: Timing Conflict

**What goes wrong:** Long press (to initiate drag) and double-tap (to toggle fix) share a common first gesture: a short finger press. The double-tap detector introduces a deliberate delay — it must wait to confirm whether a second tap follows before firing `onDoubleTap`. During this wait window, if the user holds slightly too long, the long-press threshold fires first and the drag starts instead of the fix toggle.

**Why it happens:** `detectTapGestures` waits the double-tap timeout (~300 ms) before resolving a single tap as confirmed. `detectDragGesturesAfterLongPress` fires after the platform long-press threshold (~400–500 ms). The windows are close and platform-dependent.

**Consequences:** Users trying to double-tap to fix a tile accidentally start dragging it; users trying to drag accidentally toggle fixed state. The interaction model feels unreliable.

**Prevention:**
- Make the two gestures more distinct: long press for drag is well-established; use a **single long-press** (with visual hold indicator) to toggle fix, rather than double-tap. This moves fix-toggle to the same gesture family as drag and gives each gesture a clear threshold.
- If double-tap is kept: drop to `awaitEachGesture` + manual pointer tracking to precisely control which gesture wins based on timing, movement threshold, and tap count. Do not use the two separate `detect*` approach for this combination.
- Validate the gesture model with real users early — before gesture logic is locked.

**Warning signs:** QA reports "fixed tile moved" or "drag started by accident." Tester comments that tapping quickly sometimes drags.

**Phase:** Gesture design — decide gesture model in the design phase before Phase 1 implementation.

---

### Pitfall 5: Losing the Keystore Before Play Store Enrollment

**What goes wrong:** The `.jks` keystore file is the permanent signing identity of the app. If it is lost and the app was not enrolled in Google Play App Signing, no update to an existing Play Store listing is possible. The only recovery path is publishing under a new package name — losing all reviews, ratings, and installs.

**Why it happens:** The keystore is generated once, is not stored by Android Studio or Google, and is easy to leave on a single machine or delete with an old project directory.

**Consequences:** Total loss of the Play Store listing. Recovery via Google is only available if Play App Signing was enrolled before the upload key was lost.

**Prevention:**
- Enroll in **Google Play App Signing** from the very first release. Google holds the app signing key; the keystore is only used as an "upload key" and can be reset.
- Immediately back up the keystore to at least two independent locations (password manager, encrypted cloud storage, separate physical drive).
- Never commit the keystore to version control. Store keystore path and credentials in `local.properties` (gitignored), not in `build.gradle`.
- Document the keystore alias, store password, and key password in a secure location separate from the file itself.

**Warning signs:** Keystore file lives only inside the project directory or on a single developer's machine.

**Phase:** Pre-release setup — must happen before the first Play Store upload, ideally at project initialization.

---

## Moderate Pitfalls

---

### Pitfall 6: Drag-and-Drop Coordinate-to-Tile-Index Mapping Off by One

**What goes wrong:** During a drag, the dragged tile's position is tracked as an absolute screen offset. To determine which slot the tile is hovering over, the code must convert this offset to a (row, column) index. Errors in this calculation — off-by-one from padding, gap, or border-box misalignment — cause the tile to snap to the wrong slot.

**Why it happens:** Tile size, inter-tile spacing, row padding, and the grid container's own offset on screen all contribute to the coordinate mapping. Getting the math right requires careful accounting of all offsets. Compose's `onGloballyPositioned` or `LayoutCoordinates` must be used to get accurate screen positions.

**Prevention:**
- Calculate hit targets using `LayoutCoordinates.boundsInWindow()` from `onGloballyPositioned`, not manually from tile size and padding.
- Write unit tests that assert: given tile size X, gap Y, container position Z, coordinate C maps to index I.
- Add a debug overlay (toggled by a BuildConfig flag) that renders the computed hit box for each tile slot during development.

**Warning signs:** Drag-and-drop works correctly in the center of the grid but drops to adjacent slots near the edges or gaps.

**Phase:** Grid layout + drag layer.

---

### Pitfall 7: Touch Target Overlap When Tiles Are Small

**What goes wrong:** Compose's Material components automatically expand touch targets to 48dp × 48dp (the Material accessibility minimum). When tiles are small and densely packed, these invisible expanded touch regions overlap each other. A tap intended for one tile fires on an adjacent tile instead.

**Why it happens:** Compose silently expands interactive composables' touch area to 48dp even when the visible tile is smaller. In a tight grid with 10+ tiles per row, this creates invisible overlapping rectangles.

**Consequences:** Letter input lands on wrong tile; fix toggles the wrong tile; drag picks up the wrong letter.

**Prevention:**
- Size tiles to at least 48dp × 48dp visually. For a multi-letter grid, this constrains the minimum usable screen width — design the grid layout with this constraint in mind from the start.
- If tiles must be smaller (landscape, many letters), explicitly disable the invisible touch expansion with `Modifier.minimumInteractiveComponentSize()` being set to a fixed value, and instead rely on the tile's own visible bounds. Accept the trade-off that small tiles are harder to tap.
- Test on a physical phone in portrait mode with the maximum expected letter count (e.g., 12 tiles in one row).

**Warning signs:** User taps a tile and the wrong tile highlights. Accessibility Scanner reports overlapping touch targets.

**Phase:** Grid layout design.

---

### Pitfall 8: Drag Ghost / Shadow Jank from Composition-Phase State Reads

**What goes wrong:** The floating tile shadow drawn while dragging is positioned by reading an `Offset` state that updates every pointer event (many times per frame). If this offset is read during the composition phase (e.g., passed as a direct `Modifier.offset(x, y)` argument), it triggers a full recomposition every frame — causing visible jank on mid-range devices.

**Why it happens:** Compose's rendering pipeline has three phases: composition, layout, and draw. Reading rapidly-changing state in composition forces the most expensive phase to rerun. Reading it in the draw or layout phase is cheaper and skips composition entirely.

**Prevention:**
- Use the lambda form of `Modifier.offset { IntOffset(x, y) }` so the offset is read in the layout phase, bypassing recomposition.
- For the draw-phase version: use `Modifier.graphicsLayer { translationX = ...; translationY = ... }`.
- Keep the dragged tile's position in a `mutableStateOf<Offset>` that composables only read via lambda modifiers.

**Warning signs:** Composable recomposition count spikes in Layout Inspector during a drag. Frame time exceeds 16 ms on a Pixel 5 during drag.

**Phase:** Drag implementation.

---

### Pitfall 9: `derivedStateOf` Omitted for Computed Grid State

**What goes wrong:** Values computed from tile state — e.g., "is any tile currently being dragged?", "which slot is the drag hovering over?" — are recomputed on every recomposition if not wrapped in `derivedStateOf`. Because pointer events trigger many state changes per second during a drag, this causes cascading recompositions of composables that only care about coarser changes.

**Why it happens:** Derived values computed inline in composable bodies re-run every time any upstream state changes, even when the derived result has not actually changed.

**Prevention:**
- Wrap any computed value that changes less frequently than the raw state it derives from in `remember { derivedStateOf { ... } }`.
- Apply this specifically to: hover-target index, whether the grid has any fixed tiles, whether a drag is active.

**Warning signs:** Layout Inspector shows recompositions of the entire grid on every drag-move event.

**Phase:** State model.

---

### Pitfall 10: `performTouchInput` in Compose Tests Does Not Simulate Real Gesture Timing

**What goes wrong:** Compose's `performTouchInput` batches all events in a block and dispatches them before any recomposition occurs. This means a simulated drag-and-drop in a test may not match the actual gesture behavior in production. Specifically, mid-drag state updates (e.g., highlighting the hover target slot) may never be observed during testing.

There is also a known issue (Google Issue Tracker #242221780) where the Compose UI Testing library can interfere with gesture handling in the component under test.

**Why it happens:** The test framework prioritizes determinism over timing fidelity. All events in a `performTouchInput { }` block are resolved to screen coordinates before any of them take effect — which means coordinate-dependent state (e.g., slot highlight) may be computed before the composable has had a chance to recompose with the new drag position.

**Prevention:**
- Prefer testing the **state model directly** (unit tests on the ViewModel/state holder) for swap logic correctness. Keep gesture integration tests minimal.
- For gesture integration tests, split `performTouchInput` into separate `down()`, `moveBy()`, `up()` calls with `mainClock.advanceTimeBy()` between them to simulate real timing.
- Treat gesture integration tests as smoke tests, not as the primary correctness check.

**Warning signs:** A drag-and-drop test passes but the corresponding behavior is broken on device. Or test assertions on intermediate hover state always read the initial value.

**Phase:** Testing strategy — establish before writing any UI tests.

---

### Pitfall 11: Neglecting TalkBack Alternative Actions for Drag-and-Drop

**What goes wrong:** Drag-and-drop is physically inaccessible to TalkBack users (and Switch Access users). WCAG 2.5.7 requires a pointer-gesture-based action to have an accessible alternative. If the only way to move a tile is by dragging, the app fails basic accessibility requirements — which also affects Play Store listing quality ratings.

**Why it happens:** Drag-and-drop is built as a visual gesture interaction with no semantic accessibility hook. Compose's `dragAndDropSource`/`dragAndDropTarget` has no built-in TalkBack affordance.

**Prevention:**
- Add custom accessibility actions via `Modifier.semantics { customActions = listOf(...) }` on each tile. The actions should expose "Move tile left", "Move tile right", "Move to position N" as TalkBack-navigable operations.
- Test with TalkBack enabled on a real device before every release.
- This does not have to be production-ready in the first phase, but the state model should be designed to support it (i.e., programmatic tile-swap must be possible, not only gesture-driven).

**Warning signs:** No `semantics` modifier on tile composables. No custom accessibility actions defined. TalkBack announces tiles as "unlabelled".

**Phase:** Accessibility pass — after core gesture behavior is stable.

---

## Minor Pitfalls

---

### Pitfall 12: Haptic Feedback Missing on Fix-Toggle and Drop

**What goes wrong:** Without haptic feedback on tile-fix toggle and on drop, the interaction feels uncertain — the user is unsure whether their gesture registered. This is especially noticeable when a long-press both starts a drag AND could toggle fix, making users anxious about which action occurred.

**Prevention:**
- Call `view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)` on drag start.
- Call `view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)` on fix toggle.
- In Compose, access via `LocalHapticFeedback.current`.
- Keep haptic events short (the system handles this; just choose the right constant).

**Phase:** Polish pass.

---

### Pitfall 13: Hardcoding Tile Size in dp Without Accounting for System Font Scale

**What goes wrong:** A tile sized to exactly fit a single capital letter at the default font scale overflows when the system font scale is 1.5× or 2×. The letter is clipped inside the tile, making tiles unreadable.

**Prevention:**
- Use `sp` units for the letter text and give tiles a minimum size in `dp` with content allowed to grow.
- Test with `System Settings > Accessibility > Font Size` set to largest.
- Do not set `overflow = TextOverflow.Clip` without a minimum tile size that accommodates scaled text.

**Phase:** Grid layout.

---

### Pitfall 14: Gradle `release` Build Variant Using `debug` Keystore

**What goes wrong:** Android Studio's default `release` build type has no `signingConfig` defined, so it falls through to the `debug` keystore. Distributing an APK or AAB signed with the debug keystore to the Play Store will be rejected. The mistake is silent during local builds — the app installs and runs normally.

**Prevention:**
- Define an explicit `signingConfig` for the `release` build type in `app/build.gradle`.
- Store keystore credentials in `local.properties` (which is gitignored by default), not hardcoded in the Gradle file.
- Add a CI check that the release build does not include `debug` in its certificate fingerprint.

**Warning signs:** `./gradlew assembleRelease` completes without error but the certificate in the AAB is the `debug.keystore`.

**Phase:** Release setup (before first Play Store upload).

---

## Phase-Specific Warnings

| Phase Topic | Likely Pitfall | Mitigation |
|-------------|---------------|------------|
| Gesture model design | Long-press / double-tap timing conflict (Pitfall 4) | Decide gesture vocabulary before writing code |
| State model | Mutable list not triggering recomposition (Pitfall 3) | Use `mutableStateListOf` or immutable list from day one |
| State model | Stale closure in `pointerInput` for `isFixed` (Pitfall 2) | Use `rememberUpdatedState` for all captured tile state |
| Gesture layer | Silent dead code from combining detectors (Pitfall 1) | Separate `pointerInput` blocks per detector |
| Grid layout | Touch target overlap at small tile sizes (Pitfall 7) | Establish minimum tile size constraint before layout work |
| Grid layout | Coordinate-to-index mapping errors (Pitfall 6) | Use `LayoutCoordinates.boundsInWindow()`, add debug overlay |
| Drag implementation | Animation jank from composition-phase offset reads (Pitfall 8) | Lambda modifiers from the first line of drag code |
| Testing strategy | Compose gesture tests not reflecting real timing (Pitfall 10) | Unit-test state model separately; minimise gesture integration tests |
| Pre-release | Keystore loss (Pitfall 5) | Play App Signing + backup before first upload |
| Pre-release | `release` variant signed with debug key (Pitfall 14) | Explicit `signingConfig` in Gradle before any release build |
| Accessibility pass | Drag has no TalkBack alternative (Pitfall 11) | Design state model to support programmatic swap from day one |

---

## Sources

- Android Developers — Understand gestures (Compose): https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures
- Android Developers — Drag and drop (Compose): https://developer.android.com/develop/ui/compose/touch-input/user-interactions/drag-and-drop
- Android Developers — Follow best practices (performance): https://developer.android.com/develop/ui/compose/performance/bestpractices
- Android Developers — Accessibility API defaults: https://developer.android.com/develop/ui/compose/accessibility/api-defaults
- Android Developers — Haptics design principles: https://developer.android.com/develop/ui/views/haptics/haptics-principles
- Android Developers — App signing: https://developer.android.com/studio/publish/app-signing
- Google Issue Tracker — Compose UI Testing library breaks gesture handling (#242221780): https://issuetracker.google.com/issues/242221780
- CVS Health — Minimum Touch Target Size (Compose accessibility): https://github.com/cvs-health/android-compose-accessibility-techniques/blob/main/doc/interactions/MinimumTouchTargetSize.md
- Canopas — Gestures in Jetpack Compose: https://canopas.com/gestures-in-jetpack-compose-all-you-need-to-know-part-1-9d26570e56bb
- Medium / Artemakis — Reordering list via drag-n-drop in Compose: https://medium.com/@artemsi93/reordering-list-via-drag-n-drop-in-jetpack-compose-cfb8c63ccf9b
- Android Bug Fix — Combine detectTapGestures and detectDragGesturesAfterLongPress: https://www.androidbugfix.com/2022/07/combine-detecttapgestures-and.html
- Moldstud — Common Pitfalls in Android App Signing: https://moldstud.com/articles/p-common-pitfalls-in-android-app-signing-and-how-to-avoid-them
- DEV Community — Keystore Lost = App Dead? Not Anymore: https://dev.to/vaibhav_shakya_e6b352bfc4/keystore-lost-app-dead-not-anymore-heres-the-play-store-fix-you-need-in-2025-12ok
