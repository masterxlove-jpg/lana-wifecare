# Lana – Premium Family Care Design System

## Visual direction

Premium, warm, elegant and emotionally engaging. The system should feel intimate and calm, not promotional or overly playful.

## Palette

Use semantic Material 3 roles backed by Lana visual tokens:

- Ruby Pink: `#A51D48`
- Rose: `#D83D73`
- Peach: `#F58C9C`
- Blush: `#F5D9E1`
- Burgundy: `#351722`
- Ivory: `#FFF7F8`
- Charcoal: `#252126`
- Muted: `#B98C9B`

Semantic mapping:

- `primary`, `onPrimary`
- `primaryContainer`, `onPrimaryContainer`
- `secondary`, `onSecondary`
- `background`, `onBackground`
- `surface`, `onSurface`
- `surfaceVariant`, `onSurfaceVariant`
- `outlineVariant`
- `error`, `onError`

Do not place raw feature-screen hex values in composables.

## Typography

- Large title: clear, bold and emotionally warm.
- Screen title: strong hierarchy with one supporting sentence only when needed.
- Body: 14–16 sp equivalent for compact readability.
- Caption/label: 11–13 sp equivalent.
- Preserve Vietnamese diacritics and avoid all-caps promotional copy.
- Let `MaterialTheme.typography` provide the hierarchy.

## Spacing

Use an 4/8/12/16/20/24 dp spacing scale:

- 4 dp: tight control spacing
- 8 dp: compact spacing
- 12 dp: component internal spacing
- 16 dp: standard screen margins
- 20 dp: emphasized card padding
- 24 dp: section separation

Existing `LanaSpacing` should become the canonical source for these values.

## Shapes

- Small control: 12 dp
- Card: 16–20 dp
- Hero or modal: 24 dp
- Bottom navigation: floating/system surface, not a heavy container
- Dialog/bottom sheet: 20–28 dp

Existing `LanaShapes` is the starting implementation.

## Elevation

- Prefer tonal surface and 1–2 dp elevation over large shadows.
- Use elevation for hierarchy, not decoration.
- In dark mode, prefer surface contrast and tonal elevation.

## Gradients

Use gradients only for:

- Hero relationship state
- High-priority emergency/action moments
- One or two branded focus areas

Do not apply gradient backgrounds to every card or entire screen.

## Components

Implemented foundation:

- `LanaSectionHeader`
- `LanaGroupedCard`
- `LanaSpacing`
- `LanaShapes`

Next reusable components:

- LanaTopBar
- FamilyHeroSection
- RelationshipCounterCard
- EmergencyBanner
- QuickActionCard
- CycleInformationCard
- ReminderCard
- FeatureShortcut
- LanaBottomNavigation
- EmptyStateCard
- GroupedSettingsSection
- BottomSheetField
- Loading/Error/Success state wrappers

## Navigation

- Maximum five visible top-level tabs.
- Tab label + icon, no emoji as primary navigation icon.
- Tab bar is navigation, not an action container.
- Preserve Trang chủ, Vợ Yêu, Chu Kỳ, Kỷ Niệm, Bí Kíp.

## Interaction states

Every interactive component should have:

- Default
- Pressed/selected
- Disabled
- Loading
- Empty
- Error
- Success where meaningful

Touch targets should remain accessible and text must not clip at large font scale.

## Screen hierarchy

- One primary screen objective
- One hero or current-state block
- One or two primary actions
- Grouped supporting information
- Lower-priority details in expandable or secondary sections

## Accessibility

- Meaningful content descriptions
- Visible contrast for text and icons
- Radio/check/switch semantics
- Logical focus order
- Large-font-safe scrolling
- Do not rely only on color to communicate state
