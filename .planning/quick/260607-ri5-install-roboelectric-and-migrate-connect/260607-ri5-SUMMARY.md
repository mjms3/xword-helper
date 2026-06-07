---
phase: quick
plan: 260607-ri5
subsystem: testing
tags: [robolectric, compose-test, unit-test, migration]
dependency_graph:
  requires: []
  provides: [local-compose-tests-on-jvm]
  affects: [app/src/test, app/build.gradle.kts, gradle/libs.versions.toml]
tech_stack:
  added: [robolectric 4.16.1]
  patterns: [RobolectricTestRunner, @Config(sdk=[34]), testOptions.unitTests.isIncludeAndroidResources]
key_files:
  created:
    - app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/ExampleComposeTest.kt
  modified:
    - gradle/libs.versions.toml
    - app/build.gradle.kts
  deleted:
    - app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt
    - app/src/androidTest/kotlin/com/example/xwordhelper/ExampleComposeTest.kt
decisions:
  - assertExists is a member function on SemanticsNodeInteraction (not a top-level extension); remove stray import
  - Robolectric 4.16.1 required for compileSdk=36 (Android Baklava); older 4.12-4.15 do not support SDK 36
  - @Config(sdk=[34]) used for stable fast SDK images; compileSdk=36 does not need to match the Robolectric sim SDK
metrics:
  duration: ~15 min
  completed: 2026-06-07
  tasks_completed: 3
  files_changed: 6
---

# Quick Task 260607-ri5: Install Robolectric and Migrate Compose Tests Summary

**One-liner:** Robolectric 4.16.1 wired into testImplementation; GridScreenTest (7 tests) and ExampleComposeTest migrated from androidTest to src/test and passing on the JVM via `./gradlew test`.

## Objective

Move pure-Compose semantics tests from `app/src/androidTest` (connected/instrumented) to `app/src/test` (local JVM) so they run in seconds with `./gradlew test` without requiring a device.

## Tasks Completed

| # | Task | Commit | Outcome |
|---|------|--------|---------|
| 1 | Add Robolectric + Compose test deps to catalog and build.gradle.kts | f4e23f1 | Robolectric 4.16.1 on testImplementation; isIncludeAndroidResources=true; project configures clean |
| 2 | Migrate GridScreenTest and ExampleComposeTest to src/test under Robolectric | abee032 | Both classes annotated @RunWith(RobolectricTestRunner) + @Config(sdk=[34]); old androidTest copies deleted; all 8 tests pass |
| 3 | Full local test + lint sweep | (no files changed) | ./gradlew test ktlintCheck detekt exits 0 |

## Verification

- `./gradlew test` — all 8 tests (7 GridScreenTest + 1 ExampleComposeTest) pass as JVM unit tests via Robolectric
- `./gradlew ktlintCheck detekt` — clean, no violations
- No `.kt` files remain in `app/src/androidTest/kotlin`
- androidTest sourceSet wiring preserved for future genuine instrumented tests

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Removed spurious `assertExists` top-level import**
- **Found during:** Task 2 compile
- **Issue:** The plan suggested adding `import androidx.compose.ui.test.assertExists` as an explicit import. However, in Compose 1.11.0, `assertExists()` is a member function of `SemanticsNodeInteraction`, not a top-level extension function — so no import is needed or possible.
- **Fix:** Removed the import. The `.assertExists()` call in test bodies resolves via the member function directly.
- **Files modified:** `app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt`
- **Commit:** abee032

## Known Stubs

None — all tests exercise real production code via Robolectric.

## Self-Check: PASSED
