---
phase: 07-polish
plan: "03"
subsystem: ui/TileCard
tags: [appearance, accessibility, dark-mode, font-scaling, touch-targets]
dependency_graph:
  requires: [07-01]
  provides: [TileCard-fontSize-param, TileCard-48dp-touch-target, TileCard-dark-mode-green]
  affects: [GridScreen.kt, DraggableTile ghost call site]
tech_stack:
  added: []
  patterns:
    - minimumInteractiveComponentSize() for invisible 48dp touch target expansion
    - isSystemInDarkTheme() branch for semantic colors not expressible as Material 3 tokens
    - Required fontSize: TextUnit parameter forces all call sites to supply font size at compile time
key_files:
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
decisions:
  - "fontSize made required (no default) so the compiler catches missing ghost call site in DraggableTile — Pitfall 4 avoidance"
  - "minimumInteractiveComponentSize() placed before .size() per Pitfall 3 — order matters for constraint expansion"
  - "sp import removed as unused once 20.sp literal replaced by fontSize parameter"
metrics:
  duration_minutes: 1
  completed_date: "2026-06-09"
  tasks_completed: 1
  files_modified: 1
---

# Phase 7 Plan 03: TileCard Appearance (fontSize, touch targets, dark-mode green) Summary

**One-liner:** TileCard receives caller-supplied fontSize, expands inner clickable Box to 48dp minimum via minimumInteractiveComponentSize, and uses FixedTileGreenDark in dark mode.

## What Was Built

Three appearance requirements implemented exclusively in `TileCard.kt`:

**APPEAR-02 (font scaling):** Replaced hardcoded `20.sp` with a required `fontSize: TextUnit` parameter placed after `size: Dp` and before `modifier`. No default value ensures callers (GridScreen.kt via DraggableTile) are forced to pass it at compile time — the compiler will block GridScreen.kt until plan 04 fixes those call sites.

**APPEAR-03 (48dp touch target):** Added `Modifier.minimumInteractiveComponentSize()` as the first modifier in the inner clickable Box's chain, before `.size(size)`. This invisibly reserves at least 48×48dp of touch area without changing the visual tile size or the outer Box that renders the border/background.

**APPEAR-01 (dark-mode green):** Updated `backgroundColor` when block to branch on `isSystemInDarkTheme()` for fixed tiles: `FixedTileGreenDark` (0xFF2E7D32, Material green-800) in dark mode, `FixedTileGreen` (0xFFC8E6C9) in light mode.

## Tasks

| Task | Name | Commit | Files |
|------|------|--------|-------|
| 1 | Add fontSize param, 48dp touch target, and dark-mode green to TileCard | acbc66b | app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt |

## Deviations from Plan

None — plan executed exactly as written.

## Verification Status

The targeted unit test `TileCardFontScaleTest` compiles and exercises `TileCard` at the test's own call site (which supplies `fontSize = 12.sp`). The test will pass GREEN once `compileDebugKotlin` succeeds, which requires plan 04 to fix the two `TileCard(...)` call sites in `GridScreen.kt` that are missing the new required `fontSize` argument.

Per the plan's verification note: `./gradlew app:compileDebugKotlin` **FAILS** at GridScreen.kt lines 252 and 280 — this is expected behavior. Plan 04 (wave 3) closes it.

## Known Stubs

None.

## Self-Check: PASSED

- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — FOUND
- Commit acbc66b — FOUND
