# Phase Detection — How to Resume Mid-Build

When the orchestrator runs, it checks what already exists to skip completed phases.

## Detection Logic

| Phase | How to Check If Complete |
|---|---|
| Phase 1 (Research) | `docs/integration-research/{service-name}-research.md` exists in TPS repo |
| Phase 2 (TPS Connection) | `Apps.java` contains the service enum entry |
| Phase 3 (ESD Wiring) | `Features.java` contains `{SERVICE}_FEATURE` |
| Phase 4 (Actions) | `Actions.java` contains `{SERVICE}_{ACTION}` for each action |
| Phase 5 (Checklist) | Always show — it's a checklist, not code generation |

## Rules

- **If Phase 1 exists but Phase 2 doesn't** → start at Phase 2
- **If Phases 1-3 exist but some actions are missing** → start Phase 4, skip completed actions
- **If the user says "start fresh"** → ignore detection, regenerate everything (warn about overwriting manual changes)
- **Never overwrite files with manual edits** — if `{Service}ProxyImpl.java` exists and has real API call logic, don't regenerate it. Only add new methods.
