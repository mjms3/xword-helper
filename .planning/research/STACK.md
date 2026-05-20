# Stack Research

## Recommended Framework

**Native Kotlin + Jetpack Compose** (BOM 2026.04.01 / Compose 1.11.0 stable) — the only choice that gives this app native gesture fidelity on Android without a translation layer, with a direct path to ML Kit OCR and zero cross-platform tax for a solo, Android-first developer.

---

## Rationale

### 1. Drag-and-drop gesture quality is the deciding factor

This app's entire value is tactile tile manipulation. Every extra layer between a finger and the renderer introduces latency or gesture-conflict risk.

Jetpack Compose runs directly on the Android Skia/HWUI pipeline. The `dragAndDropSource` / `dragAndDropTarget` modifiers dispatch on the same thread as layout and hit-testing, so there is no bridge to cross. For tiles that are smaller than 48dp, Compose's `minimumInteractiveComponentSize` automatically expands the invisible hit region — the documented gotcha is that crowded, small tiles (< 48dp visible, < 24dp spacing) will see overlapping invisible touch zones. The fix is straightforward: space tiles with enough padding or explicitly set `minimumInteractiveComponentSize` to prevent the automatic expansion where you control hit testing manually via `detectDragGestures`.

Flutter's `Draggable` / `DragTarget` widgets are mature and performant, but Flutter renders into its own OpenGL/Vulkan surface that is composited on top of native Android views. That extra surface boundary means the Android system does not participate in gesture disambiguation — which matters less here since there are no overlapping Android views, but the architecture is still heavier than it needs to be for an Android-only app.

React Native's story for free-form drag-and-drop (not list reordering) requires `react-native-gesture-handler` + `react-native-reanimated` plus a third library (`react-native-drax` or `react-native-reanimated-dnd`) for arbitrary drop-zone logic. Three co-operating libraries whose versions must stay in sync is unnecessary complexity for one developer and one platform.

### 2. The OCR future path is a first-class native story

ML Kit Text Recognition v2 (`com.google.mlkit:text-recognition:16.0.1`) is a Google-maintained on-device library that requires minSdk 23 and zero network calls. Integrating it with CameraX 1.5.x stable and Compose involves roughly one `AndroidView` wrapper for the camera preview — a pattern that is documented, tested in production (see the Androidify reference app from Google I/O 2025), and covered by multiple tutorials. The same ML Kit library also wraps the Android photo picker without any extra package.

In Flutter the ML Kit integration is indirect: `google_mlkit_text_recognition` is a community-maintained Flutter plugin that wraps the same underlying library. It works, but each Flutter SDK upgrade is a potential plugin compatibility break, and the developer absorbs the plugin maintenance risk on top of the app logic. In React Native the situation is similar (`@react-native-ml-kit/text-recognition` or firebase ML kit wrappers), with the same plugin-dependency risk.

### 3. Cross-platform deferral does not favour Flutter today

The project explicitly defers iOS to a later decision. If and when iOS becomes a target, Compose Multiplatform (Kotlin Multiplatform + Compose for Android/iOS) has reached a stable API tier for UI (see the `susumunoda/word-game` Scrabble clone on Compose Multiplatform). The migration path from Compose-Android to Compose Multiplatform is additive — the existing Compose code stays valid and iOS support is layered on top. This is now a credible alternative to Flutter for cross-platform word games specifically.

Flutter's cross-platform advantage was stronger when Compose Multiplatform was in beta. That gap has narrowed. Given that v1 is Android-only, the decision to "start Flutter for future iOS" no longer carries enough weight to justify the added complexity today.

### 4. Solo developer, Android-first — native tooling reduces overhead

A single developer benefits from the shortest debugging loop. Android Studio, the Compose Preview, Layout Inspector, and the Compose performance profiler all have zero extra configuration when targeting native Compose. There is no Dart toolchain to maintain, no Metro bundler to restart, and no bridge architecture to reason about. The December 2025 Compose release explicitly brought scroll and layout performance to parity with the legacy View system; the April 2026 release (1.11.0) added a Grid layout and FlexBox API that map directly to the tile-grid layout this app needs.

### 5. Production word-game evidence

Open-source survey: Wordle clones split roughly 70/30 Flutter vs Compose, but Flutter clones are predominantly built for iOS + Android cross-platform publication. The Android-native Wordlex (Jetpack Compose + Material You) and the Compose Multiplatform Scrabble helper both demonstrate that the Compose ecosystem handles word-game tile UIs without workarounds. No Flutter-specific capability is needed here.

---

## Key Libraries

| Library | Version | Purpose | Why |
|---------|---------|---------|-----|
| `androidx.compose:compose-bom` | `2026.04.01` | Compose version alignment | Single BOM pin keeps all Compose modules (ui, foundation, material3, animation) at 1.11.0 stable |
| `androidx.compose.material3:material3` | `1.4.0` (via BOM) | UI components, theming | Material 3 tokens map cleanly to tile colours (fixed = green surface tint, unfixed = default surface) |
| `androidx.compose.foundation:foundation` | `1.11.0` (via BOM) | `detectDragGestures`, `pointerInput`, layout primitives | Core hit-testing and gesture APIs needed for free-form drag |
| `com.mohamedrejeb.dnd:compose-dnd` | `0.5.0` | Higher-level drag-and-drop container | Wraps `pointerInput` drag with DragAndDropContainer / DraggableItem / dropTarget; handles visual drag ghost and state bookkeeping. Evaluate before rolling bespoke code; if its list-reorder assumptions don't fit the free-grid model, fall back to raw `detectDragGestures` |
| `com.google.mlkit:text-recognition` | `16.0.1` | On-device OCR (future phase) | Bundled, offline, minSdk 23, integrates directly with CameraX |
| `androidx.camera:camera-core` + `camera-camera2` + `camera-compose` | `1.5.1` stable | Camera preview + photo capture (future phase) | `camera-compose` is the new stable Compose-native surface; eliminates the `AndroidView` wrapper that older CameraX integrations required |
| `androidx.activity:activity-compose` | latest stable via BOM | Photo picker contract, back-handler | `rememberLauncherForActivityResult` with `PickVisualMedia` contract for screenshot import |
| Kotlin | `2.x` (match AGP) | Language | Matches current AGP; compose compiler plugin ships with Kotlin since Kotlin 2.0 |
| AGP | `8.x` | Build | Play Store target SDK 35 requires AGP 8+ |

---

## What NOT to Use

**Flutter** — ruled out because: (a) adds a Dart toolchain and separate rendering surface for zero cross-platform benefit in v1; (b) ML Kit OCR goes through an extra community plugin layer instead of a direct Google library; (c) the cross-platform advantage that justified Flutter in 2021–2023 has eroded as Compose Multiplatform matured; (d) Flutter's gesture disambiguation operates outside Android's native gesture arena, which is a structural disadvantage for dense, small-tile drag interfaces.

**React Native** — ruled out because: (a) free-form drag-and-drop (not list reordering) requires three co-dependent libraries (`react-native-gesture-handler`, `react-native-reanimated`, `react-native-drax` or equivalent) that introduce version-lock and maintenance overhead; (b) the JavaScript bridge, even with the New Architecture (Fabric/JSI), adds conceptual overhead for a gesture-heavy UI that runs no business logic on the JS thread; (c) this is an Android app with no web or desktop ambition — the RN value proposition of code sharing across platforms does not apply.

**Jetpack Compose `dragAndDropSource` / `dragAndDropTarget` modifiers (as the sole DnD mechanism)** — these modifiers transfer `ClipData` payloads and are designed for cross-app drag (e.g., dragging an image between apps). For within-app tile movement, `pointerInput` + `detectDragGestures` (or `compose-dnd`) is the correct primitive. Do not mistake the Android system drag API for the intra-app gesture API.

**`LazyGrid` for the tile layout** — lazy layouts measure children on demand and interfere with drag-ghost offset calculations. Use a non-lazy `FlowRow` / custom `Layout` composable so all tile positions are known during the drag.

---

## Confidence

**High.**

- Compose BOM version verified against official Android Developers BOM mapping page (2026.04.01 / 1.11.0 stable confirmed).
- ML Kit version verified against official Google for Developers documentation (16.0.1, minSdk 23).
- CameraX version verified against Android Developers blog post (1.5.x stable, camera-compose now stable).
- compose-dnd version verified against Maven repository and GitHub releases (0.5.0).
- Framework performance claims are corroborated by the December 2025 Compose release notes (scroll perf matches View system) and multiple comparison articles from 2025.
- The only LOW-confidence element is `compose-dnd` 0.5.0 fitness for a free-form grid (not a sortable list) — this needs a short spike in Phase 1 to confirm the library works for arbitrary drop zones, with `detectDragGestures` as the fallback.
