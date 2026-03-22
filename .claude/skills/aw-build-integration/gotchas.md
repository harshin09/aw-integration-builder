# Gotchas — Build Integration Orchestrator

## Phase Order

- **Never skip phases.** Each phase depends on the previous one's output.
- **Deploy TPS before testing ESD/WE wiring.** ESD and WE call TPS over HTTP. Without TPS deployed, everything 404s.
- **Build list actions before create/update actions in Phase 4.** Create actions often have dropdown fields that depend on list endpoints.
- **TPS client JAR must be published before Phase 5 (WE) and Phase 3 (ESD).** Both import from `tps-{service}-client`. Build and publish TPS first.
- **callApi action must be built last in Phase 4.** It's a standardized migration — see Skill 4 for the template.

## Dropdown Coordination (Phase 3 ↔ Phase 4)

- **Phase 3 creates ESD dropdown endpoints** (e.g., `/api/integrations/{service}/users`). But you may not know which endpoints are needed until Phase 4 defines `requestForm` fields with `options_uri`.
- **Prefer the generic `list-items/options` pattern** for new integrations — it calls TPS dynamically without custom ESD code. See Skill 4 for the URL pattern.
- **If custom ESD endpoints are needed**, add them during Phase 4 by going back to ESD and creating the service method + controller endpoint. This is expected — Phase 3 gives you the skeleton, Phase 4 may add more endpoints.

## Resuming

- **Check what exists before re-running phases.** Read `Apps.java` for the enum, `Features.java` for the flag, WE's `{Service}Actions.java`, frontend's `AllowedMarketplaceApps`. Don't regenerate files that already exist — you'll overwrite manual changes.
- **If the user made manual edits to generated files**, don't overwrite them. Only add new items.

## Manual Steps

- **SSM secrets are the most commonly forgotten step.** Without them, OAuth flow fails silently.
- **Icon SVG must be uploaded to CloudFront CDN** (not stored in repos). Without it, broken image in marketplace.
- **Feature flag must be enabled on the test environment.** Without it, the integration is invisible.

## Action Build Order

- **Present actions in dependency order.** If the user listed `createIssue,getTeams`, reorder to `getTeams,createIssue`.
- **If a dropdown field needs an endpoint that doesn't exist**, flag it before generating the migration.

## Cross-Repo Coordination (4 repos)

- **4 separate repos = 4 separate branches/PRs.** TPS, ESD, workflow-engine, esd-frontend.
- **TPS client JAR must be published before WE and ESD can build.** Both reference `tps-{service}-client` in pom.xml.
- **WE needs the JAR in all 3 modules** — common, automations, journeys pom.xml. Miss one and builds fail.
- **Deploy order matters: TPS → WE → ESD → Frontend.** Each depends on the previous at runtime.
- **Frontend has no build-time dependency** — it calls ESD at runtime. Can be deployed independently.
- **ActionHelperV2 action names must match TPS migration `action_function_name`** — these are the contract between TPS and WE. Mismatch = silent failure.
- **Frontend enum values must match TPS BizApps strings** — `AllowedMarketplaceApps.IncidentIo = 'INCIDENT_IO'` must match exactly.

## Phase 5 (WE) Specifics

- **callApi is mandatory for every integration.** Uses shared `CallApiRequestBuilder` + `AppActionApi`.
- **Journeys delegates are optional** — only for IAM/HR integrations used in onboarding flows.
- **Bean name in @Service annotation must match ActionHelperV2 Spring EL expression.**

## Phase 6 (Frontend) Specifics

- **Most integrations work with the generic ExternalApp handler.** Don't build custom components unless actions need complex UI.
- **4 enum registration points** — AllowedMarketplaceApps, ActionsType, JourneyModelActionType, FlowModelActionType. Miss any and the action won't render.
- **Workflow node types are a separate registration** — `data/workspace/workflow/types/workflow-node/{service}.ts`. Easy to forget.
