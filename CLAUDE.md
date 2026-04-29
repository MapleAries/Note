# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

An Android note-taking app (package `com.test.note`) built with Kotlin, Jetpack Compose, and Room. Allows users to create, edit, search, pin, and color-code memos, with swipe-to-pin/delete gestures on the list screen.

## Build & Run

All commands run from the project root (`~/AndroidStudioProjects/Test/`).

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install on connected device/emulator
./gradlew installDebug

# Full build (all variants)
./gradlew build

# Clean build outputs
./gradlew clean
```

> **Note**: Building requires Android SDK installed. `local.properties` must contain the correct `sdk.dir` path (gitignored).

## Test Commands

```bash
# Local JVM unit tests
./gradlew test

# Instrumented tests (requires connected device or running emulator)
./gradlew connectedAndroidTest

# Run a specific unit test class
./gradlew test --tests "com.test.note.ExampleUnitTest"

# Run a specific instrumented test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.test.note.ExampleInstrumentedTest
```

## Lint

```bash
./gradlew lint
# Report generated at: app/build/reports/lint-results-debug.html
```

No ktlint or detekt configured — only standard Android lint.

## Architecture

**MVVM + Repository pattern** with Jetpack Compose UI.

### Layer Overview

```
UI Layer (Compose)
  ├── MemoListScreen     — list with search bar + swipe gestures (pin/delete)
  ├── MemoEditScreen     — create/edit form with color picker
  └── MemoViewModel      — AndroidViewModel; exposes StateFlow<List<Memo>> + searchQuery

Data Layer
  ├── MemoRepository     — thin wrapper over DAO
  ├── MemoDao            — Room DAO; getMemos() returns Flow; uses @Upsert
  ├── MemoDatabase       — singleton RoomDatabase (memo_db)
  └── Memo               — Room @Entity (id, title, content, colorIndex, isPinned, updatedAt)
```

### Key Patterns

- **Reactive search**: `_searchQuery: MutableStateFlow<String>` → `flatMapLatest { repo.getMemos(it) }` → `stateIn(...)` — the list auto-updates as the user types
- **Upsert pattern**: `MemoDao.upsert()` uses `@Upsert` — handles both insert and update; `id=0` means new record
- **Swipe gestures**: `SwipeToDismissBox` — swipe right → toggle pin, swipe left → delete
- **Navigation**: `AppNavigation` uses Jetpack Navigation Compose with a sealed `Screen` class; 2 routes: `list` and `edit?memoId={memoId}` (memoId optional for new memo)
- **Color system**: `MemoColors` list (6 colors, index 0 = none/white); stored as `colorIndex: Int` in the DB; rendered as a left color strip on cards
- **Dynamic theming**: `TestTheme` supports Material You dynamic colors on Android 12+ (API 31+)
- **KSP**: Room uses KSP (not kapt) for annotation processing; generated sources wired into debug/release sourceSets

### Package Structure

```
com.test.note/
├── MainActivity.kt                   # Single Activity; creates ViewModel + sets Compose content
├── data/
│   ├── Memo.kt                       # Room entity
│   ├── MemoDao.kt                    # DAO interface
│   ├── MemoDatabase.kt               # Singleton RoomDatabase
│   └── MemoRepository.kt             # Repository
└── ui/
    ├── MemoViewModel.kt              # AndroidViewModel
    ├── navigation/
    │   └── AppNavigation.kt          # NavHost + Screen sealed class
    ├── screens/
    │   ├── MemoListScreen.kt         # Main list screen
    │   └── MemoEditScreen.kt         # Create/edit screen
    ├── components/
    │   └── ColorPickerRow.kt         # Reusable color swatch picker + MemoColors palette
    └── theme/
        ├── Color.kt                  # Brand colors
        ├── Theme.kt                  # TestTheme composable
        └── Type.kt                   # Typography
```

## Key Dependencies

| Library | Version | Purpose |
|---|---|---|
| Kotlin | 2.0.21 | Language |
| AGP | 9.1.0 | Android Gradle Plugin |
| Compose BOM | 2026.02.01 | Compose version alignment |
| Material 3 | (via BOM) | UI components |
| Room | 2.7.0 | Local SQLite database (via KSP) |
| Navigation Compose | 2.8.9 | Screen navigation |
| ViewModel Compose | 2.8.7 | Lifecycle-aware state |
| Coroutines | 1.10.1 | Async/Flow |
| KSP | 2.0.21-1.0.28 | Annotation processing for Room |

Versions are managed via **Gradle Version Catalog** at `gradle/libs.versions.toml`.

## Configuration Notes

- `minSdk = 33` (Android 13) — no need to handle older permission models
- `targetSdk = 36` — using preview/extension API
- No ProGuard/R8 minification enabled on release builds (`isMinifyEnabled = false`)
- JVM target: Java 11
- `android.disallowKotlinSourceSets=false` in `gradle.properties` to allow KSP-generated source dirs
