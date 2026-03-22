# Example: Okta Frontend Wiring (Full — Settings + Actions + Journeys)

Okta has settings pages, 5 custom action types, and journey action drawer components. Most complex pattern.

## Files Created/Modified

### Settings Page (~7 files)
| File | What |
|---|---|
| `src/app/(app)/settings/apps/OKTA/page.tsx` | Route page (no feature flag for Okta) |
| `src/components/modules/settings/apps/okta/index.tsx` | Module component |
| `src/components/modules/settings/apps/okta/installation.tsx` | Installation page |
| + more state/config components | Okta has extensive settings |

### Enum Registrations (3 files modified)
| File | Entries Added |
|---|---|
| `src/data/integration/types.ts` | `Okta = 'OKTA'` in AllowedMarketplaceApps |
| `src/components/modules/actions/list/enum.ts` | 5 entries: `OktaAddUser`, `OktaSuspendUser`, `OktaDeactivateUser`, `OktaAddUserToGroup`, `OktaRemoveUserToGroup` |
| `src/data/journey/types/journey-model-action/base.ts` | 4 entries in JourneyModelActionType |
| `src/data/template/types/flow-model-action/base.ts` | 4 entries in FlowModelActionType |

### Type Definitions (3 new files)
| File | What |
|---|---|
| `src/data/actions/types/okta.ts` | 3 interfaces: OktaAddUserAction, OktaUserAction, OktaAddUserToGroupAction |
| `src/data/journey/types/journey-model-action/okta.ts` | 4 journey model types + union |
| `src/data/template/types/flow-model-action/okta.ts` | 4 flow model types + union |

### Journey Action Components (~41 files)
| Directory | Actions |
|---|---|
| `src/components/modules/journeys/actions/type/okta-action/` | Root index + instance-action-list-item |
| `okta-action/add-user/` | action-list-item + drawer (title, content, footer, form) |
| `okta-action/suspend-user/` | Same structure |
| `okta-action/deactivate-user/` | Same structure |
| `okta-action/add-user-to-group/` | Same structure |

Each action subdirectory follows:
```
{action}/
├── index.ts
├── action-list-item.tsx
└── drawer/
    ├── index.ts
    ├── {action-name}.tsx
    └── props/
        ├── index.ts
        ├── title.tsx
        ├── content.tsx
        └── footer.tsx
```

**Total: ~45 new files, 4 modified files**

## Key Pattern

- Settings page fetches app metadata from backend — not hardcoded
- Action type interfaces bridge backend field schemas with frontend TypeScript
- Drawer components provide UI shell; form fields come from `/api/app-actions/OKTA`
- Journey and Flow model types are nearly identical but use different base enums
