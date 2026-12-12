# Lana – Screen Specifications

## Dashboard / Trang chủ

### Purpose

Give the husband a focused overview of relationship state, care priorities and one-click actions.

### Existing functionality

- Profile completion state
- Days together
- Cycle summary
- Upcoming anniversary
- Drink order copy
- Emergency/SOS guidance
- Daily care task add, toggle and delete

### Visual spec

- One relationship hero with current status
- 2–3 quick actions, not a wall of equal cards
- Cycle card is compact and actionable
- Tasks use one grouped list
- Empty and setup states are explicit
- Use semantic theme roles

### States

- Profile incomplete
- Normal populated
- No cycle data
- No upcoming anniversary
- No tasks
- Task progress

## Wife / Vợ Yêu

### Purpose

Maintain and update profile information that personalizes every relevant feature.

### Existing functionality

- Name/nickname/birth/wedding/dating dates
- Preferences, sizes, allergies, cosmetics, perfume and notes
- Wishlist interactions
- Drink order dialogs

### Visual spec

- Grouped profile sections
- Bottom sheets/dialogs for focused editing
- Summary card with clear edit action
- Secondary information grouped rather than distributed across independent cards

## Cycle / Chu Kỳ

### Purpose

Explain current cycle state and provide a husband care guide.

### Existing functionality

- Last period date
- Cycle length
- Period duration
- Mood and notes
- Phase, next period and ovulation predictions
- Four-phase handbook

### Visual spec

- Setup state for incomplete data
- One central progress/phase summary
- Forecast row
- Mood and symptoms grouped card
- Care advice separated from educational handbook
- Bottom sheet or compact dialog for setup/edit

### States

- Incomplete
- Invalid date
- Populated
- Updated/saved
- Save error

## Anniversary / Kỷ Niệm

### Purpose

Track relationship milestones, reminders, gifts and diary entries.

### Existing functionality

- Profile-derived and custom anniversaries
- Countdown and gift ideas
- Gift records
- Diary entries
- Notifications and widget

### Visual spec

- Clear next-milestone hero
- Chronological/grouped event list
- Gift and diary sections as separate grouped modules
- No repeated large independent cards

## Toolkit / Bí Kíp

### Purpose

Provide practical personalized care suggestions and romantic messages.

### Existing functionality

- Date idea generation
- Romantic messages/categories
- Profile-aware advice
- Copy actions
- SOS dialog

### Visual spec

- One primary suggestion at a time
- Category chips remain compact
- Copy/share actions clear
- Advice cards use consistent hierarchy
- No false interactive controls

## Settings / Cài Đặt

### Purpose

Manage privacy, reminders, theme and backup.

### Existing functionality

- Theme mode
- Notifications
- App lock and lock timeout
- Secure-screen option
- Backup export/import
- Clear all data

### Visual spec

- Grouped iOS-like setting sections
- Short section labels
- Switch/radio controls aligned consistently
- Destructive action visually separate
- Confirmation dialogs for irreversible actions

## Shared acceptance expectations

- No overlap or clipped Vietnamese text
- Safe-area-compatible navigation
- Light/dark/system theme consistency
- Empty/loading/error states where data is asynchronous or absent
- Preserved route/state/persistence behavior
- Accessible touch and content semantics
