# Gotchas — Frontend Integration Wiring

## Settings Page

- **Feature flag name must match ESD's `Features.java`** — e.g., `DOCUSIGN_FEATURE`. If ESD has `INCIDENT_IO_FEATURE`, the frontend page.tsx must use `feature="INCIDENT_IO_FEATURE"`.
- **`AllowedMarketplaceApps` enum value must match TPS `BizApps` string exactly** — e.g., `Docusign = 'DOCUSIGN'`, not `DocuSign = 'DOCUSIGN'`. The frontend enum key can be PascalCase but the VALUE must match BizApps.
- **OAuth integrations need an auth modal component** — API_KEY integrations don't, they use inline form fields from the backend metadata.
- **`useGetMarketplaceAppById` fetches from ESD, not TPS** — the app metadata must be in ESD's database (populated by TPS migrations). If TPS isn't deployed, this returns empty.

## Action Types

- **Interface field names must match TPS migration `requestForm` `reference_key` values** — these are the field identifiers used by both backend and frontend. Mismatch breaks form binding.
- **Don't define every field in the TypeScript interface** — only define fields the frontend needs for type-safe access. The form itself is rendered from backend metadata. Interfaces are for the drawer component props.
- **Export from `data/actions/types/index.ts`** — forgetting the re-export means other files can't import the types.

## Enum Registrations (3 places)

- **`ActionsType` enum** in `components/modules/actions/list/enum.ts` — format: `{Service}{Action} = '{APP_ENUM}_{ACTION_NAME}'`. Value must match `action_function_name` from TPS migration exactly.
- **`JourneyModelActionType` enum** in `data/journey/types/journey-model-action/base.ts` — only if actions are used in journeys.
- **`FlowModelActionType` enum** in `data/template/types/flow-model-action/base.ts` — only if actions are used in workflow templates.
- **Miss any of these and the action won't render** — the UI uses these enums to route to the correct component.

## Journey/Flow Model Types

- **Journey and Flow model types are nearly identical** — they extend the same action interface but with different base types (`JourneyModelActionType` vs `FlowModelActionType`). Don't forget to create both.
- **Union type exports in `index.ts` must include the new types** — both `journey-model-action/index.ts` and `flow-model-action/index.ts` have union types that route action rendering. Missing entry = action type silently ignored.
- **Import action interfaces from `data/actions/types`** — don't redefine them in model type files.

## Journey Action Components

- **Component directory structure must match exactly** — the journey builder uses directory conventions to find drawers. Wrong structure = broken UI.
- **Each action needs its own subdirectory** with: `action-list-item.tsx`, `drawer/index.ts`, `drawer/{action}.tsx`, `drawer/props/{title,content,footer}.tsx`.
- **`instance-action-list-item.tsx`** at the root of `{service}-action/` handles rendering in journey instance views. Don't forget it.
- **Drawer form fields come from backend** — the drawer component calls `useGetActionFields` or similar to get field schemas. Don't hardcode form inputs that should be dynamic.

## i18n

- **All user-facing strings must use `<FormattedMessage>`** — ESD frontend uses React Intl. After adding text, run `yarn lint:ts --fix` then `yarn intl`.
- **Use sentence case** for all UI text (only first word capitalized, except proper nouns).
- **Message IDs are auto-generated** — don't manually create them. The `lint:ts --fix` step handles this.

## Styling

- **Use theme tokens, never raw pixels** — `paddingSM`, `borderRadius`, etc.
- **Use Obsidian components** (`Caption`, `Text`, `Flex`, `Card`) over custom styled equivalents.
- **Never use `'use client'` in `page.tsx`** — only in module components.

## Common Mistakes

- **Creating action components before the backend has action metadata** — the drawer forms need `/api/app-actions/{app_name}` to return field schemas. Deploy TPS + ESD first.
- **Forgetting to register in all 3 enum files** — ActionsType, JourneyModelActionType, FlowModelActionType. Each serves a different rendering path.
- **Assuming actions need frontend components at all** — if actions only have text inputs and the workflow builder handles them generically, you may not need custom drawer components. Check if the generic `ExternalAppAction` drawer handles your case.
