# Lana – Target Architecture

## Objective

Create a maintainable frontend architecture while preserving the existing single-module application and persisted data. Apply modern Android presentation patterns incrementally.

## Target layering

```text
Presentation
  Compose Screen
  immutable UiState
  ViewModel
  navigation
  design system

Domain — incremental
  use cases only when reuse or test isolation is justified
  domain models when legacy models are too persistence-oriented

Data
  repository interfaces/implementations
  SQLCipher Room
  legacy migration adapters
  JSON backup
  notification and privacy services
```

## Package direction

Keep the existing single module. Prefer feature-oriented package organization within `app/src/main/java/com/lana/wifecare`:

```text
core/
  designsystem/
  navigation/
  common/
  util/

feature/
  home/
  wife/
  cycle/
  memories/
  toolkit/
  settings/

data/
  repository/
  room/
  backup/

security/
notification/
widget/
```

Do not move all files during the design-system stage. Move a feature only when that feature is already being redesigned and the change is validated.

## State model

For redesigned screens:

- Use one immutable `UiState` for major screen state.
- Keep user actions in explicit ViewModel functions or event types.
- Collect state with lifecycle-aware APIs.
- Keep dialogs and sheets as presentation state, not repository state.
- Avoid duplicate ownership of the same persistent profile, cycle or task state.

## Repository boundaries

- Keep `LanaRepository` as the room/data adapter.
- Keep feature repositories thin and focused.
- Treat `DataManager` as a compatibility facade during migration, not the final architectural target.
- Add a repository only when it owns a real feature boundary.

## Dependency injection

Do not add Hilt, Koin or a custom service locator in the first redesign phase. The existing app is a single module and direct ViewModel construction remains manageable. Reassess DI after the design system and feature pilots prove stable.

## Migration sequence

1. Stabilize cycle and existing P0 crashes.
2. Centralize design tokens and reusable components.
3. Redesign Dashboard and Cycle as pilots.
4. Introduce explicit screen `UiState` only where state ownership is unclear or a pilot benefits from it.
5. Reorganize settings and group/profile state if no behavior changes are needed.
6. Move Profile, Anniversary and Toolkit progressively.
7. Only then assess feature packages and DI.

## Risks and mitigations

- Persistence migration: require import compatibility and Room migration tests.
- Profile synchronization: preserve `MainViewModel.updateProfile` behavior during UI changes.
- Notification behavior: keep scheduling and permissions isolated.
- App lock/privacy: preserve secure flag and lock timeout logic.
- UI regressions: use device smoke tests and Compose tests per screen.

## Architectural decision

Use incremental package-based MVVM/UDF and shared Compose design components. Do not introduce multi-module Gradle or broad repository rewrites before the UI is accepted and stable.

## Implemented foundation checkpoint

- `theme/Color.kt` defines Lana Premium brand values alongside compatibility values.
- `theme/Theme.kt` maps Lana values to Material 3 semantic roles.
- `theme/DesignTokens.kt` centralizes spacing, shapes, elevation and motion.
- `ui/components/CommonComponents.kt` provides grouped card, section header, hero, metric, loading and error foundations.
- Existing navigation and feature ViewModels remain unchanged at this checkpoint.
