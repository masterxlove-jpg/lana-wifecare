---
description: "Audit the existing Lana Android project before UI modernization"
agent: "agent"
---

# Lana Project Audit

Act as a Senior Android Architect. Inspect the entire repository before changing source code.

Verify:

- Gradle, Android Gradle Plugin, Kotlin, KSP, Java/JDK versions
- compileSdk, targetSdk and minSdk
- Compose, XML, Java and Kotlin usage
- navigation and the five primary destinations
- ViewModels, repositories, Room/SharedPreferences/Gson and backup behavior
- dependencies and build variants
- resources, assets, widget, notification and security code
- unit, Robolectric and instrumentation test coverage
- existing build evidence and CI workflows

Map Dashboard, Wife, Cycle, Anniversary, Toolkit and Settings.

Create or update:

- `docs/PROJECT_OVERVIEW.md`
- `docs/CURRENT_ARCHITECTURE.md`
- `docs/SCREEN_SPECIFICATIONS.md`

Deliver a verified-facts and assumptions split, feature inventory, technical debt list, risks, and recommended modernization sequence.

Do not modify application source code during this audit.
