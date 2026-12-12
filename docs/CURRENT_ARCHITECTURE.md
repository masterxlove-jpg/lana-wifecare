# Lana – Current Architecture

## Application shell

- `MainActivity.kt` initializes theme, app-lock state and onboarding.
- `WifeCareApp` owns `NavHost` and the five-tab bottom navigation.
- Settings is reached from the top app bar.
- `WifeCareTheme` provides light/dark Material 3 color schemes.

## UI technology

- Main screens are Jetpack Compose + Material 3.
- XML remains in launcher resources, widget layout, themes, backup rules and string resources.
- No major XML Fragment-based feature screen migration is present.

## Presentation package

- `ui/`: feature screens and dialogs
- `theme/`: color, typography and design tokens
- `navigation/`: routes and bottom-nav item model
- `widget/`: anniversary home widget
- `notification/`: reminders and receivers
- `security/`: lock and privacy preferences

## State management

- Feature `ViewModel` classes expose `StateFlow` or individual state flows.
- `MainViewModel` owns profile, onboarding and theme state.
- Some screens collect root/profile state and feature state independently.
- UI updates are mostly Compose state and lifecycle collection.

## Data package

- `DataManager`: central persistence, migration and calculation facade.
- `data/repository`: feature repositories for profile, cycle, tasks, anniversary and wishlist.
- `data/room`: SQLCipher Room entities, DAO, converters and repositories.
- `BackupManager`: JSON import/export and validation.
- Legacy SharedPreferences/Gson migration remains for compatibility.

## Persistence

Primary:

- SQLCipher-encrypted Room database
- EncryptedSharedPreferences for key and privacy preferences
- Room database v2

Compatibility:

- SharedPreferences legacy keys
- Gson serialization
- JSON backup schema v2
- `allowBackup=false`

## Navigation

- `NavHost` destination routes:
  - `dashboard`
  - `profile`
  - `cycle`
  - `anniversary`
  - `toolkit`
  - `settings`
- Bottom navigation contains the five primary feature destinations.
- `Settings` is not a bottom-nav destination.

## Strengths

- Compose is already consistent across primary screens.
- Profile synchronization is centralized in `MainViewModel`.
- Feature repositories exist.
- SQLCipher migration and backup logic are established.
- Unit and Robolectric test coverage is broad for data logic.
- Existing cycle zero-data guard and regression tests reduce crash risk.

## Known architecture debt

- `DataManager` remains a large cross-domain facade.
- Legacy and Room persistence paths overlap.
- Multiple ViewModels can instantiate independent data dependencies.
- Dependency injection is not established.
- Feature UI is package-centric rather than feature-module-centric.
- Some UI components and theme values remain hardcoded.
- Reusable design-system adoption is partial across all screens.

## Audit conclusion

Do not rewrite the application architecture. Continue Compose, preserve navigation and repositories, and introduce incremental design-system components and clearer UI state boundaries.
