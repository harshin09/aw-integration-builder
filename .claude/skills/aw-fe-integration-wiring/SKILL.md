---
name: aw-fe-integration-wiring
description: Use after WE wiring is done — wires the esd-frontend so users can connect integrations and configure workflow actions in the UI. Creates settings pages, action types, workflow node types, form components, journey/flow model types, and journey action drawer components.
user-invocable: true
---

# Frontend Integration Wiring

Wire the esd-frontend so users can connect and use integrations.

## Input

```
/aw-fe-integration-wiring {ServiceName} {action1,action2,...}
```

**Prerequisite:** TPS research doc + TPS action migrations must exist (for field definitions).

## Before You Start: Do You Need Custom Components?

Many integrations (Zoom, DocuSign, Workday) work with the **generic ExternalApp action handler** (`components/modules/actions/external-app/`) and need NO custom action components. The generic handler renders forms dynamically from backend metadata.

**You need custom action components when:**
- Actions have complex field interactions (dropdowns loading from API, conditional fields)
- Actions need custom UI beyond standard form inputs
- Actions are used in Journeys (CMMN) with custom drawer rendering

**If generic handler works:** only build Steps 1-3 (settings + enum registration).

## What To Generate

### Settings Page (always)

1. **App route page** — `src/app/(app)/settings/apps/{APP_ENUM}/page.tsx`
   - Feature gate + permission gate, renders module. See [references/settings-page.tsx](references/settings-page.tsx)

2. **Settings components** — `src/components/modules/settings/apps/{service}/`
   - `module.tsx` — fetches marketplace app via `useGetMarketplaceAppById`. See [references/settings-module.tsx](references/settings-module.tsx)
   - `installation.tsx` — switches authorized/unauthorized state
   - `app-authorized.tsx`, `app-unauthorized.tsx` — auth state UI
   - `disconnect-button.tsx` — disconnect action
   - OAuth integrations also need `auth-modal.tsx`

### Enum + Type Registrations (always)

3. **AllowedMarketplaceApps** — add entry in `src/data/integration/types.ts`

### Action Types (if actions exist)

4. **Action type interfaces** — `src/data/actions/types/{service}.ts`
   - One interface per action. Fields match TPS requestForm `reference_key` values.
   - See [references/action-types.ts](references/action-types.ts)

5. **ActionsType enum** — add entries in `src/components/modules/actions/list/enum.ts`
   - Format: `{Service}{Action} = '{APP_ENUM}_{ACTION_NAME}'`

6. **Workflow node types** — `src/data/workspace/workflow/types/workflow-node/{service}.ts`
   - Defines how action nodes appear in the workflow builder

### Form Action Components (if custom forms needed in workflow builder)

7. **Form components** — `src/components/modules/actions/{service}/`
   - Per-action form subdirectory with individual field components
   - Only needed when generic ExternalApp handler isn't sufficient

### Journey/Flow Model Types (if actions used in journeys/templates)

8. **Journey model action types** — `src/data/journey/types/journey-model-action/{service}.ts`
   - Extends action interface + `AutomatableModelAction`. See [references/journey-model-action.ts](references/journey-model-action.ts)

9. **JourneyModelActionType enum** + index.ts union — `journey-model-action/base.ts` + `index.ts`

10. **Flow model action types** — `src/data/template/types/flow-model-action/{service}.ts`
    - Same pattern but `FlowModelActionType`. See [references/flow-model-action.ts](references/flow-model-action.ts)

11. **FlowModelActionType enum** + index.ts union — `flow-model-action/base.ts` + `index.ts`

### Journey Action Components (if actions used in journey builder)

12. **Add-action entry** — `src/components/modules/journeys/actions/add-actions/{ENTITY_TYPE}/{service}-action.tsx`
    - Entry point in the "add action" picker

13. **Action drawer directory** — `src/components/modules/journeys/actions/type/{service}-action/`
    - `index.ts`, `instance-action-list-item.tsx` at root
    - Per-action: `{action}/action-list-item.tsx` + `drawer/{action}.tsx` + `drawer/props/{title,content,footer}.tsx`

### Optional: Advanced Features (IAM/HR integrations only)

14. **Workspace skills** — `src/components/modules/workspace/skills/{service}/` (Okta: provision-app, reset-password)
15. **People imports** — `src/app/(app)/settings/people/imports/{APP_ENUM}/` (user sync UI)
16. **Analytics sync config** — `src/components/modules/settings/apps/sync/.../{service}/` (Workday: data sync)

## Deciding What To Build

| Scenario | Steps | Files |
|----------|-------|-------|
| Settings-only + generic actions (Zoom/DocuSign) | 1-3 | ~7 |
| Settings + custom workflow actions | 1-7 | ~15-20 |
| Settings + workflow + journeys (Okta) | 1-13 | ~40-50 |
| + Skills/imports/sync (Okta/Workday max) | 1-16 | 60+ |

Most new integrations need **settings + generic actions only** (Steps 1-3).

## Gotchas

See [gotchas.md](gotchas.md).
