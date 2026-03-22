# Gotchas — Build Integration Orchestrator

## Phase Order

- **Never skip phases.** Phase 2 depends on Phase 1's research doc. Phase 3 depends on Phase 2's TPS OpenAPI spec. Phase 4 depends on Phases 2 and 3's endpoints.
- **Deploy TPS before testing ESD wiring.** ESD calls TPS over HTTP. If you test Phase 3 without deploying Phase 2, everything 404s.
- **Build list actions before create/update actions in Phase 4.** Create actions often have dropdown fields that depend on list endpoints.

## Resuming

- **Check what exists before re-running phases.** Read `Apps.java` for the enum, `Features.java` for the flag, `Actions.java` for action entries. Don't regenerate files that already exist — you'll overwrite manual changes (like the API call logic written in Phase 4).
- **If the user made manual edits to generated files**, don't overwrite them. Only add new items.

## Manual Steps

- **SSM secrets are the most commonly forgotten step.** Without them, OAuth flow fails silently with unhelpful error messages. Always verify SSM before testing.
- **Icon SVG is required for the app marketplace UI.** Without it, the integration shows a broken image. Can be added later but looks bad in demos.
- **Feature flag must be enabled on the test environment.** After deploying, run the enable curl command. Without it, the integration is invisible.

## Action Build Order

- **Present actions in dependency order.** If the user listed `createIssue,getTeams`, reorder to `getTeams,createIssue` because createIssue's "Team" dropdown needs getTeams.
- **If a dropdown field needs an endpoint that doesn't exist**, flag it before generating the migration. Don't create a requestForm with an options_uri that 404s.

## Cross-Repo Coordination

- **TPS and ESD are separate repos with separate PRs.** The orchestrator works across both, but commits and PRs are per-repo.
- **TPS client JAR must be published before ESD can build.** If ESD's pom.xml references `tps-{service}-client` but it hasn't been built yet, ESD's Maven build fails.
- **Deploy order matters: TPS first, then ESD.** ESD depends on TPS being available at runtime.
