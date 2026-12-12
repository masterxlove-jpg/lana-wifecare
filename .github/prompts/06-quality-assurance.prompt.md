---
description: "Perform full Lana UI and architecture quality assurance"
agent: "agent"
---

# Lana Quality Assurance

Act as a Senior Android QA Engineer.

Perform Visual, Functional and Technical QA.

Verify:

- five navigation sections
- small and large Android screen layouts
- light, dark and system themes
- Vietnamese text and large font scale
- loading, empty, error and success states
- profile, cycle, anniversary, tasks, backup/import and app-lock behavior
- notification and reboot behavior where the environment permits
- state restoration and back navigation
- accessibility labels and touch targets
- lifecycle, recomposition and memory risks

Run:

- `gradlew.bat lintDebug`
- `gradlew.bat testDebugUnitTest`
- `gradlew.bat assembleDebug`
- release signing workflow only after approval

Create or update `docs/QA_REPORT.md` with passed checks, failed checks, fixed issues, remaining issues, actual build/test results and screenshots.

Do not mark a check passed unless it was executed.
