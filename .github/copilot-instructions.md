# Lana GitHub Copilot Project Instructions

## Project identity

- Project: Lana
- Product: family care and relationship companion
- Platform: Android Native
- Primary language: Kotlin
- UI: Jetpack Compose + Material 3
- Data: SQLCipher Room primary storage, legacy SharedPreferences/Gson migration, JSON backup
- Development environment: VS Code, Android SDK, Gradle

## Mission

Modernize Lana into a consistent Premium Family Care product without breaking existing functionality. Preserve profile, cycle, anniversary, wishlist, diary, task, notification, backup, privacy, and widget behavior.

## Mandatory workflow

1. Inspect the relevant source and current documentation before changing code.
2. Explain the implementation proposal, affected files, risks, and validation criteria before substantial changes.
3. Preserve business logic and persisted data formats unless a migration and rollback plan are documented.
4. Do not migrate XML or rebuild the app architecture without approval.
5. Do not introduce fake functionality or hardcode dynamic user data.
6. Keep UI components reusable and free of embedded persistence or business rules.
7. Preserve five primary destinations: Trang chủ, Vợ Yêu, Chu Kỳ, Kỷ Niệm, Bí Kíp.
8. Treat profile, relationship, cycle, health, and family data as private.

## Architecture

- Presentation: Compose, Material 3, navigation, reusable components
- State: ViewModel + immutable UI state + StateFlow
- Data: repositories and DataManager/LanaRepository
- Prefer incremental package-based organization, not a multi-module rewrite
- Use UDF for new/refactored features
- Avoid abstractions that do not solve a verified problem
- Use existing repositories and models before adding domain/use-case layers

Reference documents:

- `docs/PROJECT_OVERVIEW.md`
- `docs/CURRENT_ARCHITECTURE.md`
- `docs/TARGET_ARCHITECTURE.md`
- `docs/DESIGN_SYSTEM.md`
- `docs/SCREEN_SPECIFICATIONS.md`
- `docs/IMPLEMENTATION_LOG.md`

## Design system

- Primary visual direction: Premium Family Care
- Language: Vietnamese with correct diacritics
- Palette: Ruby Pink, Deep Rose, Champagne Pink, Warm Peach, Burgundy, Ivory, Charcoal
- Centralize colors, typography, spacing, shapes, elevation, gradients, and component states
- Use `dp` for layout dimensions and `sp` for typography
- Build for Android phones first; support small screens, large text, dark/system themes and safe areas
- Use controlled gradients and subtle elevation, not decorative overuse
- Preserve Material 3 semantic roles for light and dark themes
- Do not use arbitrary fixed colors or dimensions in feature screens

## Build and validation

- JDK 17
- AGP 8.3.2 / Kotlin 1.9.23 / Gradle wrapper 8.7
- SDK: compile/target 34, min 26
- Validate changes with:
  - `./gradlew lintDebug`
  - `./gradlew testDebugUnitTest`
  - `./gradlew assembleDebug`
  - `./gradlew assembleRelease` only when release signing is configured
- On Windows use `gradlew.bat`

## Security and data integrity

- Never expose or repeat signing passwords or keystore material in code, logs or documentation.
- Keep backup and private data export confirmation explicit.
- Preserve `allowBackup=false` unless migration policy is approved.
- Preserve app-lock, secure-window and notification permission behavior.
- Any persisted-data change requires migration, import compatibility and rollback review.

## Completion protocol

After implementation, report:

1. Changed files
2. Architecture/design decisions
3. Validation commands and actual results
4. Tests executed and counts
5. Remaining risks or unverified device cases

Do not report a task complete unless build and relevant tests actually passed.
