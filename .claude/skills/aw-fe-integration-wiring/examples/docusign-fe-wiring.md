# Example: DocuSign Frontend Wiring (Settings-only)

DocuSign has a settings page for OAuth connection but NO workflow action components. Simplest pattern.

## Files Created/Modified

| File | What |
|---|---|
| `src/app/(app)/settings/apps/DOCUSIGN/page.tsx` (new) | Route page with feature gate `DOCUSIGN_FEATURE` |
| `src/components/modules/settings/apps/docusign/module.tsx` (new) | Fetches marketplace app, renders installation |
| `src/components/modules/settings/apps/docusign/installation.tsx` (new) | Switches authorized/unauthorized state |
| `src/components/modules/settings/apps/docusign/app-authorized.tsx` (new) | Shows connected state |
| `src/components/modules/settings/apps/docusign/app-unauthorized.tsx` (new) | Shows OAuth connect flow |
| `src/components/modules/settings/apps/docusign/auth-modal.tsx` (new) | OAuth authorization modal |
| `src/components/modules/settings/apps/docusign/disconnect-button.tsx` (new) | Disconnect integration |
| `src/data/integration/types.ts` (modified) | Added `Docusign = 'DOCUSIGN'` to AllowedMarketplaceApps |

**Total: 7 new files, 1 modified**

## No Action Components

DocuSign actions (create/get/update envelope) are handled by the **generic ExternalAppAction** drawer in the workflow builder. No custom action components needed because all fields come from backend metadata.
