---
phase: 08-session-history
plan: 01
subsystem: database
tags: [room, ksp, datastore, kotlinx-serialization, android, kotlin]

# Dependency graph
requires: []
provides:
  - Room AppDatabase v1 with SessionEntity and SessionDao
  - TileListConverter using kotlinx-serialization JSON TypeConverter
  - SessionRepository interface with five operations
  - RoomSessionRepository implementation backed by SessionDao
  - SettingsRepository wrapping DataStore<Preferences> for maxSessions
  - AppPreferences top-level delegate for DataStore singleton
  - Tile @Serializable annotation
affects:
  - 08-02 (DAO tests depend on AppDatabase + SessionDao + in-memory Room)
  - 08-03 (ViewModel tests depend on SessionRepository interface)
  - 08-04 through 08-07 (all plans compile against these stable types)

# Tech tracking
tech-stack:
  added:
    - "Room 2.8.4 (room-runtime, room-ktx, room-compiler via KSP)"
    - "KSP 2.3.0 (com.google.devtools.ksp)"
    - "DataStore Preferences 1.2.1"
    - "kotlinx-serialization-json 1.8.1"
    - "kotlin-android plugin 2.3.0 (bridge for KSP + AGP 9.2.0)"
  patterns:
    - "Single SessionEntity with tilesJson column (no child table)"
    - "Repository interface abstracts DAO from ViewModel"
    - "preferencesDataStore top-level delegate (Pitfall 4 safe)"
    - "TileListConverter using @TypeConverter + kotlinx-serialization"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/data/db/SessionEntity.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/db/SessionDao.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/db/TileListConverter.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/db/AppDatabase.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/repository/SessionRepository.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/settings/AppPreferences.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/settings/SettingsRepository.kt
  modified:
    - gradle/libs.versions.toml
    - build.gradle.kts
    - app/build.gradle.kts
    - gradle.properties
    - app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt

key-decisions:
  - "android.builtInKotlin=false + android.newDsl=false required for KSP 2.3.0 with AGP 9.2.0; standalone kotlin-android plugin bridges the incompatibility"
  - "kotlin-android plugin 2.3.0 added as apply false at root; applied in app module alongside KSP"
  - "Single SessionEntity row with tilesJson JSON column chosen over parent/child table (always read/written as a unit)"
  - "SessionRepository has 5 methods including getOldestSession for the drop-oldest-on-cap logic in plans 03+"

patterns-established:
  - "Pattern: data/db/ package for all Room artifacts (Entity, Dao, Converter, Database)"
  - "Pattern: data/repository/ package for repository interface + Room implementation"
  - "Pattern: data/settings/ package for DataStore delegate and SettingsRepository"
  - "Pattern: top-level Context extension for preferencesDataStore (not inside a class)"

requirements-completed: [SESS-02, SESS-06]

# Metrics
duration: 5min
completed: 2026-06-09
---

# Phase 08 Plan 01: Data Layer Foundation Summary

**Room 2.8.4 + KSP data layer with SessionEntity, SessionDao, AppDatabase, SessionRepository interface, and DataStore SettingsRepository ready for plans 02-06 to compile against**

## Performance

- **Duration:** 5 min
- **Started:** 2026-06-09T20:54:12Z
- **Completed:** 2026-06-09T20:59:53Z
- **Tasks:** 3
- **Files modified:** 13

## Accomplishments

- Added KSP 2.3.0 + Room 2.8.4 + DataStore 1.2.1 + kotlinx-serialization-json 1.8.1 to build; KSP annotation processor runs and generates AppDatabase_Impl
- Created complete Room data layer: SessionEntity, SessionDao, TileListConverter, AppDatabase with @TypeConverters; Tile annotated @Serializable for converter
- Created SessionRepository interface (5 methods), RoomSessionRepository, AppPreferences DataStore delegate, and SettingsRepository; all 30 existing unit tests pass

## Task Commits

1. **Task 1: Add KSP, Room, DataStore, kotlinx-serialization-json to build files** - `73722a4` (chore)
2. **Task 2: Create data layer — SessionEntity, SessionDao, TileListConverter, AppDatabase** - `2451cf9` (feat)
3. **Task 3: Create repository interfaces and SettingsRepository** - `8aee4f5` (feat)

## Files Created/Modified

- `gradle/libs.versions.toml` - Added room/ksp/datastore/serialization versions, library aliases, plugin aliases
- `build.gradle.kts` - Added ksp, kotlin-serialization, kotlin-android apply false
- `app/build.gradle.kts` - Applied ksp, kotlin-serialization, kotlin-android plugins; added Room + DataStore deps
- `gradle.properties` - Added android.builtInKotlin=false, android.newDsl=false for KSP compatibility
- `app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt` - Added @Serializable annotation
- `app/src/main/kotlin/com/example/xwordhelper/data/db/SessionEntity.kt` - @Entity with id, wordLengths, tilesJson, createdAt
- `app/src/main/kotlin/com/example/xwordhelper/data/db/SessionDao.kt` - @Dao with observeAll Flow, insert, delete, getById, getOldest
- `app/src/main/kotlin/com/example/xwordhelper/data/db/TileListConverter.kt` - @TypeConverter using Json.encodeToString/decodeFromString
- `app/src/main/kotlin/com/example/xwordhelper/data/db/AppDatabase.kt` - @Database v1 with TileListConverter registered
- `app/src/main/kotlin/com/example/xwordhelper/data/repository/SessionRepository.kt` - Interface with 5 suspend/Flow methods
- `app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt` - SessionRepository backed by SessionDao
- `app/src/main/kotlin/com/example/xwordhelper/data/settings/AppPreferences.kt` - Top-level preferencesDataStore delegate, MAX_SESSIONS_KEY, DEFAULT_MAX_SESSIONS
- `app/src/main/kotlin/com/example/xwordhelper/data/settings/SettingsRepository.kt` - maxSessionsFlow and setMaxSessions wrapping DataStore

## Decisions Made

- KSP 2.3.0 with AGP 9.2.0 requires `android.builtInKotlin=false` and `android.newDsl=false` to allow standalone `kotlin-android` plugin as a bridge. Both flags are deprecated (removed in AGP 10.0) - migration to AGP built-in Kotlin needed before AGP 10.
- `SessionRepository` has 5 methods (not 4 as in plan's interface section) — added `getOldestSession()` to support the drop-oldest session logic needed in plan 03.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] KSP 2.3.0 incompatible with AGP 9.2.0 built-in Kotlin**
- **Found during:** Task 1 (build file changes)
- **Issue:** KSP plugin reported "KSP is not compatible with Android Gradle Plugin's built-in Kotlin" requiring `android.builtInKotlin=false`, but AGP 9.0 new DSL does not support the standalone `kotlin-android` plugin without `android.newDsl=false`
- **Fix:** Added both `android.builtInKotlin=false` and `android.newDsl=false` to `gradle.properties`; added `kotlin-android 2.3.0` plugin as a bridge for the standalone Kotlin compiler
- **Files modified:** `gradle.properties`, `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`
- **Verification:** `./gradlew :app:kspDebugKotlin` exits BUILD SUCCESSFUL; AppDatabase_Impl generated
- **Committed in:** `73722a4` (Task 1 commit)

---

**Total deviations:** 1 auto-fixed (blocking)
**Impact on plan:** Required flags are deprecated but functional for AGP 9.2.0. Will require migration to AGP built-in Kotlin before AGP 10.0. No scope creep.

## Issues Encountered

KSP + AGP 9.2.0 compatibility required two gradle.properties flags that are themselves deprecated in AGP 9 (removed in 10). This is a known transitional state for Kotlin 2.x + AGP 9.x + KSP. The project should track migration to AGP's built-in Kotlin support once KSP 2.x officially supports it.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 02 (DAO tests with in-memory Room): SessionDao, AppDatabase, SessionEntity all ready; room-testing dependency in place
- Plan 03+ (ViewModel session intents): SessionRepository interface stable; RoomSessionRepository can be injected via factory
- All 30 existing unit tests still pass — no regressions

---
*Phase: 08-session-history*
*Completed: 2026-06-09*
