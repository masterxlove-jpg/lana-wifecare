# Lana – Project Overview

## Identity

- Project: Lana
- Product: Family Care & Relationship Companion
- Package: `com.lana.wifecare`
- Platform: Android Native
- Language: Kotlin
- UI: Jetpack Compose + Material 3
- Minimum Android: 8.0, API 26
- Target SDK: 34
- Compile SDK: 34

## Verified architecture

Lana is a single-application Android project using a package-based MVVM-style structure:

- `MainActivity` owns app shell and navigation composition.
- Feature ViewModels expose UI state with `StateFlow`.
- `DataManager` is the central legacy/data facade.
- Feature repositories isolate domain data access.
- SQLCipher Room is the primary persistent implementation.
- SharedPreferences/Gson remains for legacy migration and compatibility.

## Primary destinations

1. Trang chủ / Dashboard
2. Vợ Yêu / Profile
3. Chu Kỳ
4. Kỷ Niệm
5. Bí Kíp
6. Cài Đặt, accessible from the top bar

## Core capabilities

- Wife profile and profile synchronization
- Relationship countdown
- Cycle tracking and phase prediction
- Daily care tasks
- Anniversaries and countdown reminders
- Wishlist, gifts and diary
- Romantic toolkit and SOS guidance
- Theme selection
- App lock and secure-screen option
- JSON backup/import/export
- SQLCipher-encrypted local database
- Anniversary widget

## Build and tooling

- Gradle 8.7 wrapper
- Android Gradle Plugin 8.3.2
- Kotlin 1.9.23
- KSP 1.9.23-1.0.20
- Java 17
- Compose BOM 2024.04.01
- Compose compiler 1.5.11
- JUnit, Robolectric, Compose UI Test

## Product constraints

- Preserve existing functionality and persisted data.
- Modernize incrementally; do not rewrite the app into multiple modules immediately.
- Keep Vietnamese as the primary language.
- Treat relationship, cycle and health information as private.
- Prefer semantic theme tokens and reusable components.
- Use device and unit validation before release.

## Existing reports

- `PRD.md`
- `docs/full-device-audit-and-fix-plan.md`
- `docs/CURRENT_ARCHITECTURE.md`
- `docs/TARGET_ARCHITECTURE.md`
- `docs/DESIGN_SYSTEM.md`
- `docs/SCREEN_SPECIFICATIONS.md`
- `docs/IMPLEMENTATION_LOG.md`
