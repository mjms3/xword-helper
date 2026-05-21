---
phase: 01-project-setup
plan: 03
subsystem: testing
tags: [junit4, mockk, turbine, kotlinx-coroutines-test, compose-ui-test, android, kotlin]

# Dependency graph
requires:
  - phase: 01-project-setup/01-01
    provides: Android app module with Compose BOM, build.gradle.kts, version catalog baseline
  - phase: 01-project-setup/01-02
    provides: ktlint + detekt + lefthook pre-commit hooks wired

provides:
  - JUnit4 4.13.2 wired as testImplementation (JVM unit test runner)
  - MockK 1.14.3 wired as testImplementation (mock framework)
  - Turbine 1.2.1 wired as testImplementation (Flow testing)
  - kotlinx-coroutines-test 1.10.1 wired as testImplementation (runTest coroutine support)
  - compose-ui-test-junit4 (BOM-aligned) wired as androidTestImplementation
  - androidx-test-junit 1.2.1 wired as androidTestImplementation
  - compose-ui-test-manifest (BOM-aligned) wired as debugImplementation
  - ExampleViewModelTest (src/test/) — one passing JVM unit test
  - ExampleComposeTest (src/androidTest/) — one Compose UI test compiling; runtime deferred to Task 4

affects: [phase-02-state-model, phase-03-grid-rendering, phase-04-input, phase-05-drag-drop, phase-06-fix-toggle, phase-07-polish]

# Tech tracking
tech-stack:
  added:
    - junit:junit:4.13.2
    - io.mockk:mockk:1.14.3
    - app.cash.turbine:turbine:1.2.1
    - org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1
    - androidx.test.ext:junit:1.2.1
    - androidx.compose.ui:ui-test-junit4 (via Compose BOM 2026.04.01)
    - androidx.compose.ui:ui-test-manifest (via Compose BOM 2026.04.01)
  patterns:
    - ViewModel unit tests in src/test/ (JVM, no Android runtime required)
    - Compose UI tests in src/androidTest/ (requires Android runtime — Pitfall 5)
    - MockK for stubbing; Turbine for Flow assertion; runTest for coroutine test context
    - ktlintFormat auto-applied before commit to resolve class body blank line and function signature violations

key-files:
  created:
    - app/src/test/kotlin/com/example/xwordhelper/ExampleViewModelTest.kt
    - app/src/androidTest/kotlin/com/example/xwordhelper/ExampleComposeTest.kt
  modified:
    - gradle/libs.versions.toml (added 5 version entries, 7 library entries)
    - app/build.gradle.kts (added 8 test dependency lines)

key-decisions:
  - "Test source set separation enforced: ViewModel/unit tests in src/test/ (JVM), Compose UI tests in src/androidTest/ (Android runtime) per Pitfall 5 from RESEARCH.md"
  - "ktlintFormat auto-applied at commit: class body blank lines and multiline function signatures must conform to standard rules — plan's exact file content required formatting before commit"
  - "connectedAndroidTest runtime deferred: no device/emulator attached; ExampleComposeTest.kt compiles but runtime pass deferred to Task 4 human-verify checkpoint"
  - "createComposeRule() deprecation warning noted: newer v2 API available; kept original per plan spec for now — migration to v2 can occur in any phase using Compose tests"

patterns-established:
  - "Pattern 1: All .kt files must pass ktlintFormat before commit — pre-commit hook enforces this; ktlintFormat must be run if plan-specified content has style issues"
  - "Pattern 2: Source set placement is load-bearing — src/test/ for JVM, src/androidTest/ for instrumented; never cross-contaminate"

requirements-completed: [SETUP-04]

# Metrics
duration: ~20min (continuation agent from rate-limited session)
completed: 2026-05-21
---

# Phase 1 Plan 03: Test Infrastructure Summary

**JUnit4 + MockK + Turbine + Compose UI test rules wired; one passing JVM unit test in src/test/ and one compiling Compose UI test in src/androidTest/ (runtime verification deferred to device)**

## Performance

- **Duration:** ~20 min (continuation agent resumed from rate-limited prior session)
- **Started:** 2026-05-21 (prior session); resumed 2026-05-21
- **Completed:** 2026-05-21
- **Tasks:** 3 of 4 auto-tasks complete; Task 4 is checkpoint:human-verify
- **Files modified:** 4

## Accomplishments

- All seven test framework dependencies declared in version catalog and app module build file
- `ExampleViewModelTest` passes `./gradlew test` — confirms JUnit4 runner, MockK mock creation, and Turbine Flow collection all wire correctly in the JVM test layer
- `ExampleComposeTest` compiles via `./gradlew :app:compileDebugAndroidTestKotlin` — confirms Compose UI test classpath (createComposeRule, assertIsDisplayed, onNodeWithText) resolves in the androidTest layer
- ktlint + detekt still pass after all changes; pre-commit hook accepted all commits

## Task Commits

1. **Task 1: Add test framework versions and libraries** - `6cfabf2` (chore) — PRIOR SESSION
2. **Task 2: ExampleViewModelTest** - `f0b465e` (test) — ktlintFormat applied (class body blank line, function signature wrapping)
3. **Task 3: ExampleComposeTest** - `20951df` (test) — ktlintFormat applied (class body blank line)
4. **Task 4: connectedAndroidTest checkpoint** - not committed (human-verify gate, no device attached)

**Plan metadata:** (pending — created with SUMMARY commit)

## Files Created/Modified

- `gradle/libs.versions.toml` - Added 5 version entries (junit, mockk, turbine, coroutinesTest, androidxTestJunit) and 7 library entries
- `app/build.gradle.kts` - Added 8 test dependency lines across testImplementation, androidTestImplementation, debugImplementation
- `app/src/test/kotlin/com/example/xwordhelper/ExampleViewModelTest.kt` - JVM smoke test: JUnit4 + MockK + Turbine + runTest
- `app/src/androidTest/kotlin/com/example/xwordhelper/ExampleComposeTest.kt` - Compose UI smoke test: createComposeRule + setContent + assertIsDisplayed

## Decisions Made

- **Source set separation:** ViewModel tests in src/test/, Compose UI tests in src/androidTest/ — enforced to avoid Pitfall 5 (ClassNotFoundException if Compose tests run on JVM)
- **ktlintFormat auto-applied:** Both new test files had a blank line after the class opening brace (standard:no-empty-first-line-in-class-body) and the ViewModel test had multiline function signature issues. `./gradlew ktlintFormat` fixed both before commit.
- **createComposeRule() deprecation:** The newer `androidx.compose.ui.test.junit4.v2.createComposeRule` API exists (uses StandardTestDispatcher). Kept the original import per plan's "EXACTLY this file" spec. Can migrate in a future phase if needed.
- **connectedAndroidTest deferred:** `adb devices` returned no attached devices. Compilation was verified; runtime deferred to Task 4 checkpoint.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] ktlintFormat applied to ExampleViewModelTest.kt**
- **Found during:** Task 2 (ExampleViewModelTest)
- **Issue:** Plan's exact file content had a blank line after `class ExampleViewModelTest {` and `fun exerciseFrameworkWiring() = runTest {` on one line — both violate ktlint standard rules (no-empty-first-line-in-class-body, multiline-expression-wrapping, function-signature)
- **Fix:** Ran `./gradlew ktlintFormat`; formatter removed blank line and split function body onto new line
- **Files modified:** `app/src/test/kotlin/com/example/xwordhelper/ExampleViewModelTest.kt`
- **Verification:** `./gradlew ktlintCheck` exits 0; `./gradlew test` still passes
- **Committed in:** `f0b465e`

**2. [Rule 1 - Bug] ktlintFormat applied to ExampleComposeTest.kt**
- **Found during:** Task 3 (ExampleComposeTest)
- **Issue:** Same class body blank line violation (standard:no-empty-first-line-in-class-body) after `class ExampleComposeTest {`
- **Fix:** Ran `./gradlew ktlintFormat`; formatter removed blank line
- **Files modified:** `app/src/androidTest/kotlin/com/example/xwordhelper/ExampleComposeTest.kt`
- **Verification:** `./gradlew ktlintCheck` exits 0; `./gradlew :app:compileDebugAndroidTestKotlin` passes
- **Committed in:** `20951df`

---

**Total deviations:** 2 auto-fixed (2x Rule 1 - ktlint formatting from plan's exact file content)
**Impact on plan:** Formatting only — no logic or behavior changes. Pre-commit hook requires clean ktlint; plan's template content had style issues that auto-format resolves cleanly.

## Issues Encountered

- **Rate limit mid-execution:** Previous agent hit a rate limit during Task 2; this is a continuation session. Task 1 was already committed; Tasks 2-3 were completed fresh.
- **createComposeRule() deprecation warning:** Kotlin compiler emits a deprecation warning for the v1 API. This is a warning, not an error — compilation and (expected) runtime both work. Not blocking for Phase 1.

## User Setup Required

**Task 4 — connectedAndroidTest — requires a connected device or running emulator.**

To complete SETUP-04 fully, attach an Android device or start an AVD and run:

```bash
./gradlew connectedAndroidTest
```

Expected: EXIT 0, report at `app/build/reports/androidTests/connected/index.html` showing `ExampleComposeTest > placeholderComposeTest` passing.

If no AVD exists:
```bash
sdkmanager "system-images;android-36;google_apis;x86_64"
avdmanager create avd -n pixel3a_api36 -k "system-images;android-36;google_apis;x86_64" --device "pixel_3a"
emulator -avd pixel3a_api36 &
adb wait-for-device shell getprop sys.boot_completed   # wait for "1"
./gradlew connectedAndroidTest
```

## Next Phase Readiness

- JVM unit test layer is fully ready for Phase 2 (state model ViewModel tests)
- Compose UI test layer compiles and is ready for Phase 3+ once a device is available for runtime verification
- SETUP-04 is 95% satisfied — only the runtime Compose test run on a device remains
- ktlint + detekt gates are clean; pre-commit hook will continue enforcing style on all future test files

---
*Phase: 01-project-setup*
*Completed: 2026-05-21*
