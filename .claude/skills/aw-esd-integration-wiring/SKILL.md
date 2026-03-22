---
name: aw-esd-integration-wiring
description: Use after /aw-new-integration to wire the ESD side of a TPS integration — creates service, controller, config beans, pre/post install hooks, and DTO adapters so the frontend can reach TPS
user-invocable: true
---

# ESD Integration Wiring

Wire the ESD side of a TPS integration so the frontend can reach TPS. Without this, the integration exists in TPS but nobody can use it.

## Input

```
/aw-esd-integration-wiring {ServiceName}
```

**Prerequisite:** The TPS integration must already be scaffolded via `/aw-new-integration`. The research doc at `docs/integration-research/{service-name}-research.md` must exist in the TPS repo.

## What To Generate

Read the research doc and the TPS OpenAPI spec, then generate these files in the **ESD repo**:

### 1. TPS API Client Bean Registration

Determine if the integration needs **custom TPS API clients** (for dropdown helpers, workflow actions that ESD calls directly). If yes:

- **Simple integrations** (1-2 API clients): Add beans to `esd-app/src/main/java/com/atomicwork/esd/configuration/ThirdPartyAppConfig.java`
- **Complex integrations** (3+ API clients): Create separate `ThirdParty{Service}Config.java` — see [references/config-bean-pattern.md](references/config-bean-pattern.md)

If the integration only uses generic TPS APIs (IntegrationApi, CredentialApi, AppMarketplaceApi), **no new beans needed**.

### 2. Service Interface + Implementation

- **File:** `esd-app/.../integration/apps/IAtomic{Service}Service.java`
- **File:** `esd-app/.../integration/apps/impl/Atomic{Service}ServiceImpl.java`
- Methods should match what the frontend/workflows need (dropdown helpers, data fetching)
- See [references/service-pattern.md](references/service-pattern.md)

Only needed if the integration provides **dropdown options** for workflow actions (e.g., list users, list groups, list teams). If the integration only has simple text-input actions, skip this.

### 3. Controller (if REST endpoints needed)

- **File:** `esd-web-app/.../controllers/integration/apps/{Service}Controller.java`
- Implements generated OpenAPI interface, delegates to service
- See [references/controller-pattern.md](references/controller-pattern.md)

Only needed if Skill #2's actions have `options_uri` pointing to ESD endpoints (e.g., `/api/integrations/{service}/users`).

### 4. Pre/Post Install Actions (update existing files)

- **File:** `esd-app/.../integration/service/management/impl/preinstall/PreInstallActions.java`
- **File:** `esd-app/.../integration/service/management/impl/postinstall/PostInstallActions.java`

Add conditional blocks for the new integration **only if** it needs:

| Need | Where | Example |
|---|---|---|
| SAML/OIDC setup | PreInstallActions | Okta SSO, Azure SSO |
| App sync activation | PostInstallActions | Okta (enables asset sync) |
| Skill activation | PostInstallActions | Okta (activates password reset skill) |
| Channel config | PostInstallActions | MS Teams |
| Webhook registration | PostInstallActions | JSM |

**Most integrations need nothing here.** Zoom has no pre/post install actions. Only add if the integration requires setup beyond what TPS handles.

### 5. App Sync Configuration (if asset sync needed)

Only if the integration syncs data (users, groups, assets) into ESD:

- **File:** `esd-app/.../model/pojo/{Service}AppSyncConfiguration.java`
- Extends `BaseAppSyncConfigConfiguration`
- Update `PostInstallActions` to enable AppSyncConfig

**Most new integrations don't need this initially.** Add later when sync is required.

### 6. ESD OpenAPI Spec (if controller created)

- **File:** `esd-app/src/main/resources/openapi/v1/appIntegrations/management/{service}-server.yaml`
- Defines the REST endpoints the ESD controller implements
- Auto-generates controller interface + DTOs during Maven build
- Must include `integration_id` query param on all endpoints
- See [references/esd-openapi-pattern.md](references/esd-openapi-pattern.md)

### 7. ESD pom.xml Updates

- **File:** `esd-app/pom.xml`
- Add **TPS client dependency**: `tps-{service}-client` (version from TPS build)
- Add **OpenAPI generator execution** for the ESD spec (generates controller interface + DTOs)
- See [references/esd-pom-pattern.md](references/esd-pom-pattern.md)

### 8. Feature Flag (always)

- **File:** `esd-app/src/main/java/com/atomicwork/esd/FeatureFlags/Features.java`
- Add `{SERVICE}_FEATURE` with `tenantBasedFeature` activation strategy
- Every new integration must be feature-flagged for per-tenant rollout

### 9. Trusted Knowledge Registration (always)

- **File:** `esd-app/src/main/java/com/atomicwork/esd/model/enums/TrustedKnowledgeAppType.java` — add enum entry with next available ID
- **File:** `esd-app/src/main/java/com/atomicwork/esd/constants/TrustedKnowledgeSynonymMap.java` — add service name synonyms
- **DB migration** in `esd-app/src/main/resources/db/migration/` — insert into trusted knowledge tables with icon, display name, description, category

### 10. Unit Tests (always)

- **File:** `esd-app/src/test/java/.../integration/apps/impl/Atomic{Service}ServiceImplTest.java`
- Test all service methods: success, null response, empty list, API exception
- Follow ESD testing patterns (see reference integration's test file)
- JavaDoc on every test with Purpose and Verifies sections

### 11. Constants & Enums (conditional)

- `AppSyncType` enum — if asset sync
- `SkillsConstants` — if integration has health status page (app name, logo URL, health URL)
- `AccountOnboardingConstants` — if integration should appear in onboarding (KB questions, incident questions)
- `AppConstants` — add string constant if needed

## How To Adapt

- **Read the reference integration** identified in the research doc (Zoom for simple, Okta for complex)
- **Zoom is the minimal example** — config bean, 2-method service, simple controller. Start here.
- **Okta is the maximal example** — extensive service, IAM, webhooks, user sync, skills. Don't build this much unless needed.
- Match the existing code style in the ESD repo (different from TPS conventions)

## Output

Present a summary of files created/modified, then tell the user:
- Connection is complete (frontend → ESD → TPS → external API)
- Next step: Deploy TPS and ESD to a dev environment
- Then test the OAuth/API key flow end-to-end

## Gotchas

See [gotchas.md](gotchas.md) for common ESD wiring mistakes.
