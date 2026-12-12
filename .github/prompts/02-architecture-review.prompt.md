---
description: "Review Lana architecture and produce an incremental target plan"
agent: "agent"
---

# Lana Architecture Review

Act as a Senior Android Software Architect.

Use `docs/CURRENT_ARCHITECTURE.md` and `docs/PROJECT_OVERVIEW.md` as the source of truth. Evaluate Compose vs XML, MVVM/UDF, StateFlow, repositories, navigation, package boundaries, persistence, DI, testing and lifecycle behavior.

Produce:

- Current versus target architecture
- Package organization recommendation
- Incremental migration roadmap
- Dependency impact
- Risks and rollback strategy
- Architecture decision records

Write `docs/TARGET_ARCHITECTURE.md` and `docs/IMPLEMENTATION_LOG.md`.

Do not perform a full rewrite or introduce multi-module Gradle architecture unless explicitly justified.
