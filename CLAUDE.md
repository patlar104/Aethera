# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build the project
./gradlew build

# Run unit tests (JVM)
./gradlew test

# Run instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest

# Run a single unit test class
./gradlew test --tests "com.novamind.assistant.ExampleUnitTest"

# Assemble debug APK
./gradlew assembleDebug

# Clean build
./gradlew clean build
```

### API Key Setup
Add to `local.properties` (not committed):
```
GEMINI_API_KEY=your_key_here
```

## Architecture

**Clean Architecture with MVVM** across three layers:

- **Data** (`data/`): Room database entities/DAOs, repository implementations, Firebase AI SDK calls
- **Domain** (`domain/`): Repository interfaces, use case classes (thin wrappers delegating to repositories)
- **UI** (`ui/`): Jetpack Compose screens + `@HiltViewModel` ViewModels using `StateFlow`

**Dependency Injection**: Hilt throughout. `NovaMindApplication` is `@HiltAndroidApp`, `MainActivity` is `@AndroidEntryPoint`. DI modules in `di/` provide the database, DAOs, and bind repository interfaces to implementations.

**Navigation**: Sealed class `Screen` defines routes; `NavGraph.kt` wires them with Compose Navigation. Start destination is `Screen.Home`. Chat screen accepts `conversationId` and optional `prompt` nav args.

**State management**: ViewModels expose `MutableStateFlow` as `asStateFlow()`. Compose screens collect via `.collectAsState()`. Repository-level flows use `.stateIn(WhileSubscribed(5000))`.

**AI integration**: Firebase AI Logic SDK (Gemini). `ChatRepositoryImpl` streams responses and writes chunks to Room incrementally. Model, max tokens, and API key are configurable via `SettingsManager` (DataStore).

## Key Files

| File | Purpose |
|------|---------|
| `app/src/main/java/com/novamind/assistant/data/repository/ChatRepositoryImpl.kt` | Core AI + DB logic |
| `app/src/main/java/com/novamind/assistant/ui/navigation/NavGraph.kt` | Navigation wiring |
| `app/src/main/java/com/novamind/assistant/di/` | Hilt DI modules |
| `app/src/main/java/com/novamind/assistant/settings/SettingsManager.kt` | DataStore-backed settings |
| `gradle/libs.versions.toml` | All dependency versions (version catalog) |

## Conventions

- Base package: `com.novamind.assistant`
- All new screens go in `ui/<feature>/` with a matching ViewModel
- Use cases in `domain/usecase/` are single-responsibility; inject them into ViewModels
- Room DB is `novamind_database`, version 1, with `fallbackToDestructiveMigration()` — add explicit migrations when incrementing version
- DataStore key names are plain strings in `SettingsManager`; extend there for new settings
