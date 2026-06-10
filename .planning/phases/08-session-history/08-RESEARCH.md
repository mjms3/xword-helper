# Phase 8: Session History - Research

**Researched:** 2026-06-09
**Domain:** Android persistence (Room + DataStore), Compose Material3 (ModalBottomSheet, CenterAlignedTopAppBar, SwipeToDismissBox), ViewModel factory injection
**Confidence:** HIGH overall (Room, DataStore, top bar are all stable and well-documented; ModalBottomSheet remains @ExperimentalMaterial3Api)

---

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

- **D-01:** Add a `CenterAlignedTopAppBar` (Material 3) to the existing single screen. Bar has the app name centered, a **history icon** (`Icons.Default.History`) on one end, and a **settings icon** (`Icons.Default.Settings`) on the other.
- **D-02:** No Compose Navigation library is added. All new UI (history, settings) lives in bottom sheets and dialogs overlaid on `GridScreen`. Single-Activity, single-screen.
- **D-03:** Tapping the history icon opens a **ModalBottomSheet** listing saved sessions. Each row shows an auto-label (`7,3 · RTFAESL`) with fixed letters in `FixedTileGreen` and creation timestamp in `bodySmall`/`onSurfaceVariant`.
- **D-04:** The active session row is visually distinct (filled chip, checkmark, or `surfaceVariant` background).
- **D-05:** Sessions can be **swiped left to delete** from the history sheet. Standard `SwipeToDismiss` pattern.
- **D-06:** Tapping a non-active session switches to it and closes the bottom sheet.
- **D-07:** The settings icon opens a simple **AlertDialog** with one control: a number picker / slider for **maximum sessions to store** (range 3–50, default 10). Exceeding the limit drops the oldest session.
- **D-08:** Session-count setting persisted in **DataStore Preferences** (single integer key). Separate from Room DB.
- **D-09:** Entering new word lengths in `WordLengthInput` **always creates a new session**. Auto-saves current session before starting the new one. No confirmation.
- **D-10:** `WordLengthInput` placeholder text changes to `"New session (e.g. 7,3)"`.
- **D-11:** No separate "New Session" button.
- **D-12:** Session data persisted in **Room database**. Each session is one entity row; tiles serialized (JSON column or child entity).
- **D-13:** A **`SessionRepository` interface** abstracts storage from the ViewModel. `GridViewModel` calls repository methods only, never touches DAOs directly. Tests use fake/in-memory repository.
- **D-14:** Repository wired via **`ViewModelProvider.Factory` in `MainActivity`**. Factory constructs Room DB, DAO, `SessionRepository` implementation, injects into `GridViewModel`. No DI framework.
- **D-15:** `GridViewModel` gains a constructor parameter `SessionRepository`. Default no-arg construction is replaced by the manual factory.

### Claude's Discretion

- Exact Room entity schema (single entity with serialized tiles vs parent/child entities).
- Whether tiles stored as JSON column (simpler) or separate `TileEntity` table (more normalized).
- Exact `SwipeToDismiss` implementation details (Compose Foundation API vs manual gesture).
- Default session count limit value (10 is a reasonable starting point).
- Exact DataStore key name and file name.
- Auto-label format if word lengths are very long (truncation strategy).

### Deferred Ideas (OUT OF SCOPE)

- Max word length cap (note for Phase 9 or a quick task).
- User-editable session names.
- Dedicated "New Session" button.
</user_constraints>

---

## Summary

Phase 8 introduces the first database dependency into a previously in-memory app. The three new technology domains are: **Room 2.8.4** (structured local persistence), **DataStore Preferences 1.2.1** (single-value settings), and **Compose Material3 UI components** (ModalBottomSheet, CenterAlignedTopAppBar, SwipeToDismissBox).

The schema decision at Claude's discretion is straightforward: a single `SessionEntity` with a JSON-serialized tile list is the correct choice for this scale. There is no join complexity, no migration risk from over-normalizing, and the tile list is always read and written as a unit. The project already uses `kotlinx.serialization`-adjacent tooling (Kotlin 2.x, BOM-managed Compose); adding `kotlinx-serialization-json` for the `@TypeConverter` avoids introducing a Gson dependency.

The KSP plugin is the critical new build dependency: Room 2.x cannot use KAPT in new Kotlin 2.x / AGP 9 projects. KSP 2.3.0 is standalone (no longer version-locked to the Kotlin compiler plugin version), is compatible with Kotlin 2.3.0 and AGP 9.2.0, and must be added to both `libs.versions.toml` and the project-level `build.gradle.kts` before Room can be compiled.

**Primary recommendation:** Use Room 2.8.4 + KSP 2.3.0 + `kotlinx-serialization-json` TypeConverter for persistence; DataStore Preferences 1.2.1 for the max-sessions setting; and the Material3 `@ExperimentalMaterial3Api`-annotated `ModalBottomSheet` for the history sheet (stable enough for production, requires `@OptIn` suppression matching the pattern already used in this codebase).

---

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| `androidx.room:room-runtime` | `2.8.4` | Local SQLite persistence | Stable current version; Room 3.0 is still alpha-only |
| `androidx.room:room-ktx` | `2.8.4` | Suspend/Flow DAO extensions | Required for coroutine-based queries |
| `androidx.room:room-compiler` (via KSP) | `2.8.4` | DAO / Entity code generation | KSP is the Kotlin 2.x replacement for KAPT |
| `com.google.devtools.ksp` plugin | `2.3.0` | Annotation processing for Room | KSP 2.3.0 is standalone, compatible with AGP 9.2.0 |
| `androidx.datastore:datastore-preferences` | `1.2.1` | Typed preference storage | Stable; replaces SharedPreferences for single-value settings |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | `1.8.1` | JSON serialization for Room TypeConverter | No new JSON library (Gson/Moshi) needed; idiomatic Kotlin |

### Supporting (already in project)

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| `compose-material3` | BOM 2026.04.01 (1.4.0) | ModalBottomSheet, CenterAlignedTopAppBar, SwipeToDismissBox, AlertDialog | Already in project; use existing BOM pin |
| `lifecycle-viewmodel-ktx` | `2.10.0` | ViewModel, `viewModelScope`, `viewModelFactory` DSL | Already in project |
| `kotlinx-coroutines-test` | `1.10.1` | Testing suspend functions and Flow | Already in project |
| `androidx.room:room-testing` | `2.8.4` | `inMemoryDatabaseBuilder` for DAO tests | Test-only; add alongside room-runtime |

### Alternatives Considered

| Instead of | Could Use | Tradeoff |
|------------|-----------|----------|
| `kotlinx-serialization-json` TypeConverter | Gson | Adds Gson transitive dependency; no benefit in a Kotlin-only project |
| `kotlinx-serialization-json` TypeConverter | Moshi | Also acceptable; same tradeoff as Gson |
| Single `SessionEntity` with `tilesJson` | Parent + `TileEntity` child table | Child table adds DAO joins, migration complexity, no query benefit here |
| DataStore Preferences | SharedPreferences | SharedPreferences is not Flow-native; DataStore is the current recommendation |
| Manual `ViewModelProvider.Factory` | Hilt | Hilt adds KAPT/KSP setup, `@HiltAndroidApp`, AGP compatibility concerns; project explicitly chose no DI framework |

**Installation (new dependencies only):**
```bash
# In libs.versions.toml — add versions:
# room = "2.8.4"
# datastore = "1.2.1"
# kotlinxSerializationJson = "1.8.1"
# ksp = "2.3.0"

# In libs.versions.toml — add libraries:
# room-runtime, room-ktx, room-compiler, room-testing
# datastore-preferences
# kotlinx-serialization-json

# In libs.versions.toml — add plugin:
# ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }

# In root build.gradle.kts — add plugin alias (apply false):
# alias(libs.plugins.ksp) apply false

# In app/build.gradle.kts — add plugin:
# alias(libs.plugins.ksp)
# alias(libs.plugins.kotlin.serialization)  ← for @Serializable on Tile if used
```

**Version verification:**
Versions above were verified against official sources on 2026-06-09:
- Room 2.8.4: [developer.android.com/training/data-storage/room](https://developer.android.com/training/data-storage/room)
- DataStore 1.2.1: [developer.android.com/topic/libraries/architecture/datastore](https://developer.android.com/topic/libraries/architecture/datastore)
- KSP 2.3.0: [central.sonatype.com KSP artifact](https://central.sonatype.com/artifact/com.google.devtools.ksp/com.google.devtools.ksp.gradle.plugin/2.3.0)
- kotlinx-serialization-json 1.8.1: confirmed available (LOW confidence on exact patch — verify with `./gradlew dependencies` after adding)

---

## Architecture Patterns

### Recommended Project Structure (additions for Phase 8)

```
app/src/main/kotlin/com/example/xwordhelper/
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt          # @Database, Room.databaseBuilder
│   │   ├── SessionEntity.kt        # @Entity, @PrimaryKey(autoGenerate)
│   │   ├── SessionDao.kt           # @Dao, Flow<List<SessionEntity>>
│   │   └── TileListConverter.kt    # @TypeConverter using Json
│   └── repository/
│       ├── SessionRepository.kt    # interface
│       └── RoomSessionRepository.kt # implementation wrapping SessionDao
├── intent/
│   └── GridIntent.kt               # + SwitchSession, DeleteSession, SaveCurrentSession
├── model/
│   └── GridUiState.kt              # + sessions list, activeSessionId
├── ui/
│   ├── HistoryBottomSheet.kt       # ModalBottomSheet composable
│   ├── SessionRow.kt               # single history row with AnnotatedString label
│   ├── MaxSessionsDialog.kt        # AlertDialog for settings
│   └── GridScreen.kt               # + CenterAlignedTopAppBar, Scaffold
└── viewmodel/
    └── GridViewModel.kt            # + SessionRepository param, session intents
```

### Pattern 1: Room Entity with JSON TypeConverter

**What:** Single `SessionEntity` row; tile list serialized to JSON column via `@TypeConverter`.
**When to use:** When the nested type is always read/written together with the parent, with no need for independent queries on the child.

```kotlin
// Source: developer.android.com/training/data-storage/room
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val wordLengths: String,     // comma-separated, e.g. "7,3"
    val tilesJson: String,       // JSON of List<Tile>
    val createdAt: Long          // epoch millis
)

@TypeConverter pair (on AppDatabase via @TypeConverters annotation):
fun fromTileList(tiles: List<Tile>): String = Json.encodeToString(tiles)
fun toTileList(json: String): List<Tile> = Json.decodeFromString(json)
```

Note: `Tile` must be `@Serializable` OR the TypeConverter can encode a simpler intermediate form (e.g. a list of `SerializableTile` data classes, keeping `Tile` unchanged). The simplest approach is to add `@Serializable` to `Tile` directly — it has no Android dependencies and `@Serializable` only adds a Kotlin annotation.

### Pattern 2: SessionRepository Interface + Fake for Tests

**What:** Interface with suspend/Flow operations; `RoomSessionRepository` implements it; tests inject `FakeSessionRepository`.
**When to use:** Every time a ViewModel needs to be unit-tested without a real database.

```kotlin
// Source: developer.android.com/topic/libraries/architecture/viewmodel
interface SessionRepository {
    fun observeAllSessions(): Flow<List<SessionEntity>>
    suspend fun saveSession(session: SessionEntity): Long
    suspend fun deleteSession(id: Long)
    suspend fun getSession(id: Long): SessionEntity?
}

// In tests:
class FakeSessionRepository : SessionRepository {
    private val sessions = mutableListOf<SessionEntity>()
    // ... simple in-memory implementations
}
```

### Pattern 3: ViewModelProvider.Factory via `viewModelFactory` DSL

**What:** Wires repository into ViewModel at Activity scope using the modern AndroidX factory DSL (no Hilt).
**When to use:** Any ViewModel that needs non-default-constructable dependencies.

```kotlin
// Source: developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-factories
// In MainActivity.kt:
val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "xword.db").build()
val repository: SessionRepository = RoomSessionRepository(db.sessionDao())
val factory = viewModelFactory {
    initializer {
        GridViewModel(repository)
    }
}
setContent {
    XwordHelperTheme {
        GridScreen(viewModel = viewModel(factory = factory))
    }
}
```

Key: `GridScreen` already accepts a `viewModel` parameter (for testability). The `viewModel(factory = factory)` call at the `setContent` site replaces the default no-arg construction.

### Pattern 4: DataStore Preferences for maxSessions

**What:** Top-level Context delegate creates the singleton DataStore; ViewModel reads it as a Flow; writes via `edit {}`.

```kotlin
// At top level of e.g. AppPreferences.kt:
val Context.appPreferences: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")
val MAX_SESSIONS_KEY = intPreferencesKey("max_sessions")

// In GridViewModel (or a SettingsRepository):
val maxSessionsFlow: Flow<Int> = context.appPreferences.data.map { it[MAX_SESSIONS_KEY] ?: 10 }

suspend fun setMaxSessions(n: Int) {
    context.appPreferences.edit { it[MAX_SESSIONS_KEY] = n }
}
```

Note: Passing a `Context` (application context) to the ViewModel is acceptable because it is the application context (not an Activity context). The preferred approach is to create a `SettingsRepository` that holds the DataStore and pass it alongside `SessionRepository` via the factory, keeping the ViewModel context-free.

### Pattern 5: ModalBottomSheet with LazyColumn + SwipeToDismissBox

**What:** `@ExperimentalMaterial3Api` modal sheet containing a `LazyColumn` of session rows; each row wrapped in `SwipeToDismissBox` for swipe-to-delete.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
    sessions: List<SessionEntity>,
    activeSessionId: Long,
    onSessionSelected: (Long) -> Unit,
    onSessionDeleted: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn {
            items(sessions, key = { it.id }) { session ->
                val dismissState = rememberSwipeToDismissBoxState()
                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = { DeleteBackground() },
                    onDismiss = { onSessionDeleted(session.id) },
                ) {
                    SessionRow(
                        session = session,
                        isActive = session.id == activeSessionId,
                        onClick = { onSessionSelected(session.id); onDismiss() }
                    )
                }
            }
        }
    }
}
```

`ModalBottomSheet` is still `@ExperimentalMaterial3Api` (verified 2026-06-09). Use `@OptIn(ExperimentalMaterial3Api::class)` at composable or file level — consistent with the `@file:Suppress` pattern already used in this codebase.

### Pattern 6: CenterAlignedTopAppBar + Scaffold

**What:** Wrap `GridScreenContent` in a `Scaffold` with a `CenterAlignedTopAppBar`. `CenterAlignedTopAppBar` is **stable** (no `@ExperimentalMaterial3Api`).

```kotlin
// Source: developer.android.com/develop/ui/compose/components/app-bars
Scaffold(
    topBar = {
        CenterAlignedTopAppBar(
            title = { Text("Xword Helper") },
            navigationIcon = {
                IconButton(onClick = onHistoryClick) {
                    Icon(Icons.Default.History, contentDescription = "Session history")
                }
            },
            actions = {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        )
    }
) { innerPadding ->
    GridScreenContent(
        modifier = Modifier.padding(innerPadding),
        ...
    )
}
```

Adding `Scaffold` wrapping means `GridScreenContent` must accept and apply `innerPadding` so content is not obscured by the top bar.

### Anti-Patterns to Avoid

- **Touching the DAO from the ViewModel directly:** Always go through `SessionRepository`. The interface boundary is required for testability and is a locked decision (D-13).
- **Using KAPT instead of KSP for Room:** KAPT is incompatible with AGP 9 + KSP 2.x projects going forward. KSP must be used.
- **Calling `Room.databaseBuilder()` inside a Composable:** Room DB is expensive to create; construct once in `MainActivity.onCreate`, not inside `setContent`.
- **Using `applicationContext` to create DataStore inside the ViewModel:** The ViewModel should receive a pre-built repository or the DataStore context delegate; never hold an Activity context reference.
- **Adding `Scaffold` without passing `innerPadding`:** The grid will render behind the top bar if `innerPadding` is ignored.
- **Shipping `@ExperimentalMaterial3Api` without `@OptIn`:** Will fail to compile. Annotate at the composable call site or with `@file:OptIn`.
- **Using `rememberSaveable` for the history sheet's `sheetState`:** The sheet state recreates fine; use `rememberSheetState()` inside the composable. No need to save across process death.

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| SQLite schema management | Custom SQLite helper, manual CREATE TABLE | Room 2.8.4 | Migration support, query type-safety, coroutine integration |
| JSON tile serialization | Manual string building | `kotlinx-serialization-json` `@TypeConverter` | Handles nulls, type mismatches, escaping correctly |
| Preferences persistence | Manual file I/O, SharedPreferences | DataStore Preferences | Coroutine-safe, type-safe, no ANR risk |
| Swipe-to-delete gesture | Custom `pointerInput` drag offset tracking | `SwipeToDismissBox` (Material3) | Threshold handling, animation, accessibility all included |
| Modal sheet overlay | Full-screen composable with animated offset | `ModalBottomSheet` (Material3) | Scrim, back-press handling, drag gesture, insets all handled |
| ViewModel dependency injection | Reflection-based or global singleton | `viewModelFactory {}` DSL | Type-safe, testable, no DI framework overhead |

**Key insight:** Every item in this list looks deceptively simple but has 3–10 edge cases that libraries handle. The session count limit logic (drop oldest) is genuinely simple custom logic and *should* be hand-rolled — it belongs in the repository implementation, not in a library.

---

## Common Pitfalls

### Pitfall 1: KSP Plugin Declaration Order
**What goes wrong:** Build fails with `Unresolved reference: SessionDao` or `Cannot find symbol @Dao` even though Room dependencies are present.
**Why it happens:** The `com.google.devtools.ksp` plugin must be declared *before* `com.android.application` in `app/build.gradle.kts`, or it must at minimum be declared in the root `build.gradle.kts` with `apply false` and then applied in the app module. AGP 9 is strict about plugin ordering.
**How to avoid:** Declare KSP plugin at root level (`apply false`) and apply in `app/build.gradle.kts`. Verify with `./gradlew :app:kspDebugKotlin`.
**Warning signs:** Build error mentioning `room-compiler` or symbol resolution failures on generated DAO implementations.

### Pitfall 2: Missing `allowMainThreadQueries()` in Room Tests
**What goes wrong:** `IllegalStateException: Cannot access database on the main thread` in unit tests using `inMemoryDatabaseBuilder`.
**Why it happens:** Room enforces off-main-thread queries by default; `runTest` with `UnconfinedTestDispatcher` runs on the test thread (main thread equivalent in Robolectric).
**How to avoid:** Add `.allowMainThreadQueries()` to `Room.inMemoryDatabaseBuilder(...)` in test `@Before` setup. This is acceptable in tests only.
**Warning signs:** Tests pass in isolation but fail when run from Gradle, or vice versa.

### Pitfall 3: ModalBottomSheet `@ExperimentalMaterial3Api` Compile Error
**What goes wrong:** Build fails with `This declaration is experimental and its usage must be marked with @OptIn`.
**Why it happens:** `ModalBottomSheet` is still annotated `@ExperimentalMaterial3Api` in Material3 1.4.0 (BOM 2026.04.01).
**How to avoid:** Add `@OptIn(ExperimentalMaterial3Api::class)` to each composable that calls `ModalBottomSheet`, `rememberModalBottomSheetState`, or any sheet-state API. Alternatively use `@file:OptIn(ExperimentalMaterial3Api::class)` at the top of `HistoryBottomSheet.kt`.
**Warning signs:** Compilation error only (cannot miss it).

### Pitfall 4: DataStore Created Multiple Times from `preferencesDataStore` Delegate
**What goes wrong:** `IllegalStateException: There are multiple DataStores active for the same file` crash at runtime.
**Why it happens:** The `preferencesDataStore` property delegate creates a singleton per-process; if the `by preferencesDataStore(...)` declaration is inside a class that gets instantiated multiple times (e.g., inside a ViewModel or Repository constructor), multiple DataStore instances fight over the same file.
**How to avoid:** Declare `val Context.appPreferences: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")` at **top level** in a Kotlin file (not inside a class). Pass `context.appPreferences` into the repository constructor from `MainActivity`.
**Warning signs:** Crash on second Activity creation (e.g., rotation) or during tests that spin up multiple instances.

### Pitfall 5: `Scaffold` innerPadding Not Applied → Content Behind Top Bar
**What goes wrong:** The grid content renders behind the 56dp top app bar; the first word-length input row is clipped.
**Why it happens:** `Scaffold` provides `innerPadding` as a `PaddingValues` parameter to its content slot; if ignored, all content starts at (0,0) which is under the top bar.
**How to avoid:** `GridScreenContent` must accept a `Modifier` parameter, and the caller passes `Modifier.padding(innerPadding)`. The existing `SCREEN_VERTICAL_PADDING = 32.dp` is added to `innerPadding`, not used as a replacement.
**Warning signs:** Visual regression — top of word-length input field is hidden.

### Pitfall 6: Session Auto-Save Timing (Race Between SetWordLengths and Repository)
**What goes wrong:** The current session is lost when entering new word lengths because auto-save is skipped on the very first session creation (no previous session exists) or the save call is fire-and-forget and crashes silently.
**Why it happens:** `handleSetWordLengths` is a synchronous reducer. Saving to Room requires a suspend call. The intent dispatch and the DB write need to be coordinated.
**How to avoid:** The ViewModel's `handleIntent` for `SetWordLengths` must: (1) read the current session from state, (2) launch a coroutine on `viewModelScope` to save it before starting the new session, (3) update the UI state synchronously with the new (empty) session while the save happens in background. Sequence matters: save-old → create-new.
**Warning signs:** Sessions missing from history on the session immediately before the most recent one.

### Pitfall 7: `SwipeToDismissBox` `onDismiss` API Change
**What goes wrong:** Old examples use `confirmStateChange` lambda; newer API uses `onDismiss` callback. Mixing them causes compile errors or wrong behavior.
**Why it happens:** The API evolved between Material3 1.2 and 1.4; `confirmValueChange` on `SwipeToDismissBoxState` is deprecated.
**How to avoid:** Use the `onDismiss: (SwipeToDismissBoxValue) -> Unit` parameter on `SwipeToDismissBox` directly (verified in BOM 2026.04.01 / Material3 1.4.0).
**Warning signs:** Deprecation warnings at compile time; items not being removed from list.

### Pitfall 8: detekt `LongParameterList` on HistoryBottomSheet / SessionRow
**What goes wrong:** detekt fails because composables have > 6 parameters (the project threshold from Phase 5 onwards).
**Why it happens:** Bottom sheets and session rows naturally accumulate: session data + callbacks + active state + theme parameters.
**How to avoid:** Group session display data into a `SessionDisplayState` data class. Use `@Suppress("LongParameterList")` on `@Composable` functions per the `ignoreAnnotated = ["Composable"]` rule already configured in this project (confirmed in STATE.md Phase 5 decision).
**Warning signs:** CI failing on detekt, not ktlint.

---

## Code Examples

### Room Entity + DAO

```kotlin
// Source: developer.android.com/training/data-storage/room

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordLengths: String,    // "7,3"
    val tilesJson: String,      // JSON array
    val createdAt: Long         // System.currentTimeMillis()
)

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity): Long

    @Delete
    suspend fun delete(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SessionEntity?

    @Query("SELECT * FROM sessions ORDER BY createdAt ASC LIMIT 1")
    suspend fun getOldest(): SessionEntity?
}

@Database(entities = [SessionEntity::class], version = 1)
@TypeConverters(TileListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
}
```

### TypeConverter using kotlinx-serialization

```kotlin
// Tile must be @Serializable (add annotation, no other changes needed)
class TileListConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromTileList(tiles: List<Tile>): String = json.encodeToString(tiles)

    @TypeConverter
    fun toTileList(value: String): List<Tile> = json.decodeFromString(value)
}
```

### DataStore — top-level delegate + read/write

```kotlin
// Source: developer.android.com/topic/libraries/architecture/datastore
// AppPreferences.kt (top level, NOT inside a class)
val Context.appPreferences: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")
val MAX_SESSIONS_KEY = intPreferencesKey("max_sessions")
private const val DEFAULT_MAX_SESSIONS = 10

class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    val maxSessionsFlow: Flow<Int> = dataStore.data.map {
        it[MAX_SESSIONS_KEY] ?: DEFAULT_MAX_SESSIONS
    }

    suspend fun setMaxSessions(n: Int) {
        dataStore.edit { it[MAX_SESSIONS_KEY] = n }
    }
}
```

### ViewModelProvider.Factory (manual, no Hilt)

```kotlin
// Source: developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-factories
// MainActivity.kt onCreate():
val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "xword.db").build()
val sessionRepo: SessionRepository = RoomSessionRepository(db.sessionDao())
val settingsRepo = SettingsRepository(applicationContext.appPreferences)
val factory = viewModelFactory {
    initializer { GridViewModel(sessionRepo, settingsRepo) }
}
setContent {
    XwordHelperTheme {
        GridScreen(viewModel = viewModel(factory = factory))
    }
}
```

### AnnotatedString for fixed-letter label

```kotlin
// Per CONTEXT.md D-03 and the specifics section
fun buildSessionLabel(session: SessionEntity, tiles: List<Tile>): AnnotatedString =
    buildAnnotatedString {
        append(session.wordLengths)
        append(" · ")
        tiles.forEach { tile ->
            if (tile.isFixed) {
                withStyle(SpanStyle(color = FixedTileGreen)) {
                    append(tile.letter?.toString() ?: " ")
                }
            } else {
                append(tile.letter?.toString() ?: " ")
            }
        }
    }
```

### Room in-memory test setup

```kotlin
// Consistent with project's existing Robolectric + UnconfinedTestDispatcher pattern
@RunWith(RobolectricTestRunner::class)
class SessionDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: SessionDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.sessionDao()
    }

    @After
    fun tearDown() { db.close() }
}
```

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| KAPT for Room annotation processing | KSP (required for Kotlin 2.x + AGP 9) | AGP 9.0 / Kotlin 2.0 | Must use KSP; KAPT not supported in this project's AGP version |
| SharedPreferences | DataStore Preferences | 2021 (stable 1.0) | DataStore is now the recommended single-value store |
| `SwipeToDismiss` (Foundation) | `SwipeToDismissBox` (Material3) | Material3 1.1 | Material3 version has richer background content slot; use this one |
| `viewModel()` with no-arg constructor | `viewModel(factory = ...)` with `viewModelFactory {}` DSL | lifecycle 2.5+ | Required when ViewModel has constructor parameters |
| `Room.databaseBuilder` with KAPT | `Room.databaseBuilder` with KSP | AGP 8+ | Only the annotation processor changes; builder API is the same |

**Deprecated / outdated:**
- `SwipeToDismiss` from `androidx.compose.material`: Use `SwipeToDismissBox` from `material3` instead.
- `confirmValueChange` on `SwipeToDismissBoxState`: Deprecated; use `onDismiss` on `SwipeToDismissBox`.
- Room 3.0 (`androidx.room3`): Still in alpha03 as of 2026-04-08. Do NOT use for production.

---

## Open Questions

1. **Tile `@Serializable` compatibility with existing detekt / ktlint rules**
   - What we know: Adding `@Serializable` to `Tile` requires the `kotlin.plugin.serialization` Gradle plugin applied to the `app` module.
   - What's unclear: Whether the serialization plugin version must be pinned separately or if it inherits from the Kotlin plugin version (Kotlin 2.3.0 in this project).
   - Recommendation: Add `alias(libs.plugins.kotlin.serialization)` to `app/build.gradle.kts`. The serialization plugin is maintained alongside the Kotlin compiler and does not need independent versioning when using the Kotlin BOM / Compose BOM approach.

2. **GridUiState shape for multi-session**
   - What we know: `GridUiState` currently holds the single active session's tiles. It needs to gain `activeSessionId: Long?` and `sessions: List<SessionEntity>` (or a summary type).
   - What's unclear: Whether sessions list should be in `GridUiState` (kept in ViewModel memory) or observed separately as a Flow exposed from the ViewModel.
   - Recommendation: Expose sessions as a separate `StateFlow<List<SessionEntity>>` on the ViewModel (collected via `stateIn`), distinct from `GridUiState`. This avoids rebuilding the active tile state every time the session list changes.

3. **Room migration strategy for future phases**
   - What we know: Phase 8 starts at `version = 1`. Any schema change later requires a `Migration` or `fallbackToDestructiveMigration()`.
   - What's unclear: Whether any Phase 9+ feature would require schema changes.
   - Recommendation: Add `fallbackToDestructiveMigration()` to the builder for Phase 8. Session data is expendable (scratch pad). Document this in the DB builder comment. Remove if schema stability is required later.

---

## Environment Availability

| Dependency | Required By | Available | Version | Fallback |
|------------|------------|-----------|---------|----------|
| Android SDK / Gradle | Room KSP compilation | Confirmed in project | AGP 9.2.0 | — |
| Kotlin Serialization plugin | `@Serializable` on Tile | Not yet in project | Will use Kotlin 2.3.0 companion plugin | — |
| KSP Gradle plugin | Room code generation | Not yet in project | 2.3.0 | No fallback — required for Room |
| Internet (for dependency download) | First Gradle sync with new deps | Assumed available | — | Offline: pre-cache with `--refresh-dependencies` |

**Missing dependencies with no fallback:**
- KSP 2.3.0 plugin must be added; Room will not compile without it on AGP 9.

**Missing dependencies with fallback:**
- None — all other new deps are in stable Maven Central.

---

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit4 + Robolectric 4.16.1 |
| Config file | `testOptions.unitTests.isIncludeAndroidResources = true` in `app/build.gradle.kts` |
| Quick run command | `./gradlew :app:testDebugUnitTest --tests "*.session*" --tests "*.SessionDao*" --tests "*.GridViewModel*"` |
| Full suite command | `./gradlew :app:testDebugUnitTest` |

### Phase Requirements → Test Map

| ID | Behavior | Test Type | Automated Command | File Exists? |
|----|----------|-----------|-------------------|-------------|
| SESS-01 | New word lengths creates new session + auto-saves previous | unit (ViewModel) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| SESS-02 | Session list observable from Room | unit (DAO) | `./gradlew :app:testDebugUnitTest --tests "*.SessionDaoTest"` | ❌ Wave 0 |
| SESS-03 | Switch session restores correct tile state | unit (ViewModel) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| SESS-04 | Delete session removes it from list | unit (ViewModel + DAO) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| SESS-05 | Oldest session dropped when count exceeds maxSessions | unit (ViewModel) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 |
| SESS-06 | maxSessions persisted + read back from DataStore | unit (SettingsRepository) | `./gradlew :app:testDebugUnitTest --tests "*.SettingsRepositoryTest"` | ❌ Wave 0 |
| SESS-07 | History sheet rows display with AnnotatedString labels | unit (Compose) | `./gradlew :app:testDebugUnitTest --tests "*.HistoryBottomSheetTest"` | ❌ Wave 0 |
| SESS-08 | Active session row visually distinct | unit (Compose) | `./gradlew :app:testDebugUnitTest --tests "*.HistoryBottomSheetTest"` | ❌ Wave 0 |
| SESS-09 | App restart restores last active session (persistence) | manual-only | Human verify on device | — |

### Sampling Rate

- **Per task commit:** `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest" --tests "*.SessionDaoTest"`
- **Per wave merge:** `./gradlew :app:testDebugUnitTest`
- **Phase gate:** Full suite green before `/gsd:verify-work`

### Wave 0 Gaps

- [ ] `app/src/test/kotlin/.../viewmodel/SessionIntentsTest.kt` — covers SESS-01, SESS-03, SESS-04, SESS-05 (new intents on `GridViewModel`)
- [ ] `app/src/test/kotlin/.../data/SessionDaoTest.kt` — covers SESS-02 (DAO Flow queries with in-memory DB)
- [ ] `app/src/test/kotlin/.../data/SettingsRepositoryTest.kt` — covers SESS-06 (DataStore read/write with `TestCoroutineScope`)
- [ ] `app/src/test/kotlin/.../ui/HistoryBottomSheetTest.kt` — covers SESS-07, SESS-08 (Compose Robolectric tests for label rendering and active row styling)
- [ ] `app/src/test/kotlin/.../data/FakeSessionRepository.kt` — shared test double used in ViewModel tests
- [ ] `libs.versions.toml` and `app/build.gradle.kts` — KSP + Room + DataStore + kotlinx-serialization dependencies (prerequisite before any Wave 0 tests compile)

---

## Sources

### Primary (HIGH confidence)
- [developer.android.com/training/data-storage/room](https://developer.android.com/training/data-storage/room) — Room 2.8.4 setup, KSP, entity/DAO patterns
- [developer.android.com/topic/libraries/architecture/datastore](https://developer.android.com/topic/libraries/architecture/datastore) — DataStore Preferences 1.2.1, `preferencesDataStore` delegate
- [developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-factories](https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-factories) — `viewModelFactory {}` DSL pattern
- [developer.android.com/develop/ui/compose/components/app-bars](https://developer.android.com/develop/ui/compose/components/app-bars) — `CenterAlignedTopAppBar` stable API with Scaffold
- [central.sonatype.com KSP artifact](https://central.sonatype.com/artifact/com.google.devtools.ksp/com.google.devtools.ksp.gradle.plugin/2.3.0) — KSP 2.3.0 exact version

### Secondary (MEDIUM confidence)
- [composables.com/material3/modalbottomsheet](https://composables.com/material3/modalbottomsheet) — `ModalBottomSheet` still `@ExperimentalMaterial3Api`, verified parameters
- [composables.com/material3/swipetodismissbox](https://composables.com/material3/swipetodismissbox) — `SwipeToDismissBox` stable, `onDismiss` parameter confirmed
- [Room 3.0 alpha status](https://developer.android.com/jetpack/androidx/releases/room3) — confirmed Room 3.0 is still in alpha03; Room 2.8.4 is production stable

### Tertiary (LOW confidence — flag for validation)
- kotlinx-serialization-json 1.8.1 version: verified as available but exact latest patch should be re-checked with `./gradlew :app:dependencies` after adding
- KSP 2.3.9 as latest patch release (GitHub releases page scraped) — use 2.3.0 as the pinned version matching the established pattern unless a specific bug fix in a later patch is needed

---

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH — Room 2.8.4 and DataStore 1.2.1 confirmed against official Android docs; KSP 2.3.0 confirmed against Maven Central
- Architecture: HIGH — all patterns verified against official Android architecture documentation
- ModalBottomSheet experimental status: HIGH — confirmed still `@ExperimentalMaterial3Api` via live docs fetch
- CenterAlignedTopAppBar stable: HIGH — confirmed stable (no experimental annotation) via live docs fetch
- SwipeToDismissBox API: MEDIUM — confirmed current signature but `onDismiss` callback deprecation notes need watching
- kotlinx-serialization-json version: LOW — 1.8.1 stated by search result; verify with registry before pinning

**Research date:** 2026-06-09
**Valid until:** 2026-07-09 (stable libraries; ModalBottomSheet experimental status could change if Material3 1.5.0 stabilizes)
