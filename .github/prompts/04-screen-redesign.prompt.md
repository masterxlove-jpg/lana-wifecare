---
description: "Redesign one approved Lana screen using the design system"
argument-hint: "Enter a screen name: Dashboard, Wife, Cycle, Anniversary or Toolkit"
agent: "agent"
---

# Lana Screen Redesign

Act as a Senior Android UI/UX Engineer.

Target screen: ${input:screen:Enter screen name}

Tasks:

1. Inspect the current screen and all existing interactions.
2. Identify the existing ViewModel, repository and data mappings.
3. Update `docs/SCREEN_SPECIFICATIONS.md` for the target screen.
4. Implement the redesign using approved reusable design-system components.
5. Preserve persisted data, navigation, validation and privacy behavior.
6. Implement loading, empty, populated and error states where applicable.
7. Optimize Vietnamese text, Android size classes and large-font behavior.

Do not redesign unrelated screens or invent feature behavior.
Run lint, relevant tests and assembleDebug.
Capture an actual device screenshot and report visual differences and remaining issues.
