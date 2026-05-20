<!-- GSD:project-start source:PROJECT.md -->
## Project

**Xword Helper**

An Android anagram scratch pad for crossword solvers. Users specify word lengths (e.g. "7,3"), type their available letters into the resulting tile grid, and drag tiles freely between any slot to explore arrangements. Known letters can be fixed in place so they don't move while the rest are rearranged.

**Core Value:** Fast, tactile rearrangement of letters within a correctly-sized grid — no paper, no mental juggling.

### Constraints

- **Platform**: Android (Play Store target) — iOS not ruled out but not in scope for v1
- **External dependencies**: None in v1 — no dictionary API, no network calls
- **Framework**: UNDECIDED — see Key Decisions; requires research before Phase 1
<!-- GSD:project-end -->

<!-- GSD:stack-start source:research/STACK.md -->
## Technology Stack

## Recommended Framework
## Rationale
### 1. Drag-and-drop gesture quality is the deciding factor
### 2. The OCR future path is a first-class native story
### 3. Cross-platform deferral does not favour Flutter today
### 4. Solo developer, Android-first — native tooling reduces overhead
### 5. Production word-game evidence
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
## What NOT to Use
## Confidence
- Compose BOM version verified against official Android Developers BOM mapping page (2026.04.01 / 1.11.0 stable confirmed).
- ML Kit version verified against official Google for Developers documentation (16.0.1, minSdk 23).
- CameraX version verified against Android Developers blog post (1.5.x stable, camera-compose now stable).
- compose-dnd version verified against Maven repository and GitHub releases (0.5.0).
- Framework performance claims are corroborated by the December 2025 Compose release notes (scroll perf matches View system) and multiple comparison articles from 2025.
- The only LOW-confidence element is `compose-dnd` 0.5.0 fitness for a free-form grid (not a sortable list) — this needs a short spike in Phase 1 to confirm the library works for arbitrary drop zones, with `detectDragGestures` as the fallback.
<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->
## Conventions

Conventions not yet established. Will populate as patterns emerge during development.
<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->
## Architecture

Architecture not yet mapped. Follow existing patterns found in the codebase.
<!-- GSD:architecture-end -->

<!-- GSD:workflow-start source:GSD defaults -->
## GSD Workflow Enforcement

Before using Edit, Write, or other file-changing tools, start work through a GSD command so planning artifacts and execution context stay in sync.

Use these entry points:
- `/gsd:quick` for small fixes, doc updates, and ad-hoc tasks
- `/gsd:debug` for investigation and bug fixing
- `/gsd:execute-phase` for planned phase work

Do not make direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.
<!-- GSD:workflow-end -->



<!-- GSD:profile-start -->
## Developer Profile

> Profile not yet configured. Run `/gsd:profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->
