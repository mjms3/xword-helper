---
phase: 01-project-setup
plan: 02
subsystem: infra
tags: [android, gradle, kotlin, ktlint, detekt, lefthook, code-quality]

# Dependency graph
requires:
  - phase: 01-project-setup plan 01
    provides: Buildable Android Kotlin + Jetpack Compose skeleton; libs.versions.toml as single source of truth
provides:
  - ktlint 14.2.0 applied to all subprojects via Gradle; ./gradlew ktlintCheck exits 0
  - detekt 1.23.8 applied to all subprojects via Gradle; ./gradlew detekt exits 0
  - lefthook pre-commit hook blocking commits with ktlint violations
  - .editorconfig with 120-char line length and Composable PascalCase exemption
  - config/detekt/detekt.yml excluding build/ dirs; Composable FunctionNaming exemption
affects: [02-code-quality, 03-grid-rendering, 04-tile-input, 05-drag-drop, 06-ocr, 07-release]

# Tech tracking
tech-stack:
  added:
    - ktlint-gradle 14.2.0 (org.jlleitschuh.gradle.ktlint) — AGP 9 compatible, creates per-source-set tasks
    - io.gitlab.arturbosch.detekt 1.23.8
    - lefthook 2.1.8 (via npm) — Git pre-commit hook manager
  patterns:
    - Plugin versions declared exclusively in libs.versions.toml (ktlint, detekt)
    - Root build.gradle.kts applies lint plugins at root level AND propagates via subprojects {} block
    - detekt source.setFrom() pattern to restrict scanning to src/ (avoids scanning build/)
    - tasks.withType<Detekt>().configureEach { exclude("**/build/**") } as belt-and-suspenders build/ exclusion
    - lefthook installed via npm prepare script — runs lefthook install automatically after npm install

key-files:
  created:
    - .editorconfig
    - config/detekt/detekt.yml
    - lefthook.yml
    - package.json
    - package-lock.json
  modified:
    - gradle/libs.versions.toml (added ktlint = "14.2.0", detekt = "1.23.8" versions and plugin aliases)
    - build.gradle.kts (added ktlint + detekt plugin applications; subprojects block)
    - app/build.gradle.kts (auto-formatted by ktlintFormat — method chains expanded to multi-line)

key-decisions:
  - "lefthook pinned to 2.1.8 (not plan's 1.13.7 which does not exist on npm); 2.x is the current stable series"
  - "ktlint-gradle 14.2.0 confirmed to create per-source-set tasks on AGP 9 — Pitfall 2 avoided"
  - "detekt configured with source.setFrom() + task exclude pattern to skip build/ (Pitfall 3 mitigated)"
  - "app/build.gradle.kts auto-formatted by ktlintFormat: libs.versions.X.get().toInt() chains expanded to multi-line per 'expected newline before dot' rule"

patterns-established:
  - "Pattern: All lint plugin versions in libs.versions.toml — ktlint and detekt versions never inlined in .kts files"
  - "Pattern: Root build applies ktlint+detekt at root then re-applies via subprojects{} so :app gets tasks"
  - "Pattern: lefthook via npm prepare — any new clone runs npm install and gets the pre-commit hook automatically"

requirements-completed: [SETUP-02, SETUP-03]

# Metrics
duration: ~3min
completed: 2026-05-21
---

# Phase 01 Plan 02: Code Quality Gates Summary

**ktlint 14.2.0 and detekt 1.23.8 wired as Gradle tasks on AGP 9; lefthook 2.1.8 pre-commit hook blocks ktlint violations**

## Performance

- **Duration:** ~3 min
- **Started:** 2026-05-21T07:41:53Z
- **Completed:** 2026-05-21T07:44:39Z
- **Tasks:** 4 (Tasks 1-3 auto, Task 4 human-verify checkpoint — PASSED)
- **Files modified:** 7

## Accomplishments

- ktlint 14.2.0 declared in libs.versions.toml; applied to root and :app via subprojects block; per-source-set tasks confirmed (Pitfall 2 avoided — `app:ktlintMainSourceSetCheck` and `app:ktlintKotlinScriptCheck` present)
- detekt 1.23.8 declared in libs.versions.toml; configured to scan only `src/` dirs (not `build/`); Composable FunctionNaming exemption in detekt.yml
- `./gradlew ktlintCheck detekt` exits 0 on the Plan 01 skeleton (SETUP-02 satisfied)
- lefthook 2.1.8 installed via npm; `.git/hooks/pre-commit` exists and references lefthook; pre-commit hook confirmed active (ran on Task 3 commit and showed lefthook header)
- Task 4 (human-verify) PASSED: `git commit` with a deliberate ktlint violation was rejected by the lefthook pre-commit hook — SETUP-03 satisfied

## Gradle Tasks Registered

Both linters registered their full task suites per `./gradlew tasks --all`:

**ktlint tasks (sample):**
- `ktlintCheck`, `ktlintFormat` (root)
- `app:ktlintCheck`, `app:ktlintFormat`
- `app:ktlintMainSourceSetCheck` (per-source-set — proves Pitfall 2 avoided)
- `app:ktlintKotlinScriptCheck`, `app:ktlintDebugSourceSetCheck`, etc.

**detekt tasks:**
- `detekt` (root, NO-SOURCE — no root-level Kotlin files)
- `app:detekt` (app module — scans src/main/kotlin)

## Task Commits

Each task was committed atomically:

1. **Task 1: Add ktlint and detekt to version catalog and root build** - `2ea3516` (chore)
2. **Task 2: Run ktlintCheck and detekt; fix violations** - `7258860` (fix)
3. **Task 3: Install lefthook and configure pre-commit hook** - `93b2194` (chore)
4. **Task 4: Human-verify pre-commit hook blocks violation** — PASSED (no commit produced; verified by human, Task 4 was a checkpoint not an auto task)

## Files Created/Modified

- `gradle/libs.versions.toml` - Added ktlint = "14.2.0", detekt = "1.23.8" versions and plugin aliases
- `build.gradle.kts` - Replaced: added ktlint+detekt plugin applications; subprojects block with DetektExtension config
- `.editorconfig` - 120-char line length, Composable PascalCase exemption, trailing comma rules
- `config/detekt/detekt.yml` - Minimal detekt config; Composable FunctionNaming exemption; MagicNumber allowlist (0, 1, 2, -1)
- `app/build.gradle.kts` - Auto-formatted by ktlintFormat (method chains expanded to multi-line)
- `lefthook.yml` - Pre-commit job: glob *.{kt,kts}, run ./gradlew ktlintCheck
- `package.json` - lefthook 2.1.8 devDependency; prepare script runs lefthook install
- `package-lock.json` - npm lock file

## Decisions Made

- **lefthook version drift:** Plan specified `1.13.7` but that version does not exist on npm. Resolved to `2.1.8` (latest 2.x stable). No behavioral differences for our use case (the lefthook.yml format is identical between 1.x and 2.x).
- **app/build.gradle.kts auto-format:** ktlint's "expected newline before dot" rule requires multi-line method chains; `ktlintFormat` expanded all `libs.versions.X.get().toInt()` calls to 4-line chains. The formatted output is functionally identical.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] lefthook version 1.13.7 does not exist on npm**
- **Found during:** Task 3 (npm install)
- **Issue:** `npm install` failed with ETARGET — lefthook@1.13.7 not found. The npm lefthook package jumped from 1.x to 2.x series; latest is 2.1.8.
- **Fix:** Updated package.json to `lefthook: "2.1.8"`; npm install succeeded; lefthook install wrote `.git/hooks/pre-commit` as expected.
- **Files modified:** package.json, package-lock.json
- **Verification:** `node_modules/lefthook/` exists; `.git/hooks/pre-commit` contains `lefthook`
- **Committed in:** 93b2194 (Task 3 commit)

**2. [Rule 1 - Bug] ktlint violations in app/build.gradle.kts from Plan 01**
- **Found during:** Task 2 (ktlintCheck)
- **Issue:** Method chain calls (`libs.versions.compileSdk.get().toInt()`) flagged as "Expected newline before '.'". Plan predicted this was likely.
- **Fix:** Ran `./gradlew ktlintFormat` — auto-formatted 3 method chains to multi-line style.
- **Files modified:** app/build.gradle.kts
- **Verification:** `./gradlew ktlintCheck detekt` exits 0 after formatting
- **Committed in:** 7258860 (Task 2 commit)

---

**Total deviations:** 2 auto-fixed (1 blocking version mismatch, 1 expected style violation)
**Impact on plan:** Both auto-fixes necessary to satisfy the plan's must-haves. No scope creep.

## Human Verification Result (Task 4)

**Result: PASSED**

Task 4 was a `checkpoint:human-verify` gate proving SETUP-03: the pre-commit hook actually blocks a commit containing a ktlint violation.

Steps executed by the human verifier:
1. Created `app/src/main/kotlin/com/example/xwordhelper/Violation.kt` with deliberately badly-formatted function (`fun  badlyFormatted( ){println("hi")}`)
2. Staged the file with `git add`
3. Attempted `git commit -m "test: deliberate ktlint violation"` — **commit was rejected** (non-zero exit)
4. lefthook ran `./gradlew ktlintCheck` which failed; lefthook blocked the commit
5. `git log -1` showed the same commit hash as before the attempt (no new commit was created)
6. Cleaned up: `git restore --staged` + `rm Violation.kt`; working tree was clean after cleanup

SETUP-03 satisfied.

## Issues Encountered

- The lefthook 2.x npm package includes a pre-generated default `lefthook.yml` template when `lefthook install` runs. This was overwritten with our configuration and `lefthook install` re-run to register the pre-commit hook.

## Known Stubs

None introduced in this plan. `MainActivity.kt` stub from Plan 01 is unchanged.

## Next Phase Readiness

- SETUP-02: `./gradlew ktlintCheck detekt` exits 0 — satisfied
- SETUP-03: lefthook pre-commit hook installed and verified — `git commit` with a ktlint violation is blocked
- Plan 03 (test infrastructure) is ready to proceed
- The `ktlintFormat` style for method chains is now established — new .kts files should follow multi-line chain style

---
*Phase: 01-project-setup*
*Completed: 2026-05-21*
