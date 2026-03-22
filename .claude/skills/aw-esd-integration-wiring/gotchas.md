# Gotchas — ESD Integration Wiring

## Config Bean Registration

- **`basePath` must match the TPS controller's `@RequestMapping`.** If TPS has `@RequestMapping("/api/zoom")`, the ESD bean basePath must be `tps.url + "/zoom"` — NOT `tps.url + "/api/zoom"` because `tps.url` already includes `/api`.
- **Don't forget the Jersey HTTP client setup.** Every bean must configure `ApacheConnectorProvider` and `JerseyRequestTracingInterceptor`. Without tracing, you lose request correlation in logs.
- **API client classes come from TPS's generated OpenAPI client JAR.** If you get "class not found" for `{Service}UsersApi`, the TPS OpenAPI client hasn't been published yet. Build and publish TPS first.

## Service Layer

- **Always use `TenantContext.getTenantId()` when calling TPS APIs.** TPS requires tenant ID for multi-tenancy. Forgetting this causes data leaks across tenants.
- **Transform TPS DTOs to ESD DTOs.** Don't expose TPS internal DTOs to the frontend. Even if they look identical, create ESD-side DTOs or use the generic ones.
- **Handle TPS errors gracefully.** TPS might return 4xx/5xx. Catch `ApiException` from the generated client and wrap in ESD's exception types.

## Pre/Post Install Actions

- **Most integrations need NOTHING here.** Don't add empty conditionals. Zoom has zero pre/post install logic. Only add when there's a genuine requirement (SAML setup, sync activation, webhook registration).
- **PreInstallActions run BEFORE TPS creates the integration.** Don't try to use the integration ID here — it doesn't exist yet.
- **PostInstallActions receive the created integration DTO.** You can use the integration ID and config details here.
- **Both are called during disable too** (`takeAppDisableAction`). If you add setup logic, add matching cleanup logic.

## Controller

- **ESD controllers need their own OpenAPI spec** — separate from TPS. The TPS spec generates TPS controllers; the ESD spec generates ESD controller interfaces. Don't mix them up.
- **Controller endpoints are for the FRONTEND**, not for TPS. The URL pattern is `/api/integrations/{service}/{resource}`, not `/api/{service}/{resource}`.
- **Check if a generic endpoint already exists.** `AtomicIntegrationController` handles create/get/list/disable for ALL integrations. Don't duplicate that.

## App Sync

- **Don't build app sync on day one.** Get the basic connection and actions working first. App sync (user import, asset discovery) is a separate initiative that involves Temporal workflows, field mappings, and async processing.
- **If you do add sync**, you need: AppSyncConfiguration class, field mapping, Temporal activity, PostInstallActions to enable it. Look at Okta as the reference — but it's the most complex example.

## ESD OpenAPI Spec

- **The ESD OpenAPI spec is SEPARATE from TPS.** TPS spec → TPS controllers. ESD spec → ESD controllers. Don't use the TPS spec in ESD's pom.xml.
- **Put the spec in the right directory**: `esd-app/src/main/resources/openapi/v1/appIntegrations/management/{service}-server.yaml`. Other locations won't be picked up by the generator.
- **Check if shared schemas exist** in `schema.yaml` before defining new ones. `AtomicDropDownObjectResponse` and `PaginatedAtomicDropDownObjectResponse` already exist.

## ESD pom.xml

- **Two changes needed**: TPS client dependency AND OpenAPI generator execution. Missing either causes build failure.
- **TPS client version must match what TPS published.** If TPS hasn't built and published the client JAR, ESD can't resolve the dependency. Build TPS first.
- **OpenAPI execution `<id>` must be unique.** Use `{service}-server-atomic-app-integration` pattern.

## Feature Flag

- **Every new integration MUST have a feature flag.** Without it, the integration is visible to all tenants immediately — no staged rollout.
- **Use `tenantBasedFeature` activation strategy.** This lets you enable per-tenant.
- **The feature flag enum name convention is `{SERVICE}_FEATURE`** (e.g., `ZOOM_FEATURE`, `WORKDAY_FEATURE`).
- **Don't forget to enable the flag on your test environment** after deploying. Use the curl commands in ESD's CLAUDE.md.

## Trusted Knowledge

- **Every integration needs a TrustedKnowledgeAppType entry.** Without it, the AI assistant can't reference this app's knowledge base.
- **ID must be globally unique** — check the highest existing ID in the enum.
- **Add synonyms to TrustedKnowledgeSynonymMap** — both lowercase and capitalized forms of the service name.
- **Create a DB migration** to insert into the trusted knowledge tables with icon URL, display name, description, and category.

## Unit Tests

- **Test all service methods** — success, null response, null list, empty list, API exception. Reference: `AtomicZoomServiceImplTest.java` has 14 tests.
- **Test error wrapping** — the `wrapApiException` helper method that converts TPS errors to ESD exceptions.
- **Don't mock DTOs or POJOs** — ESD coding standards prohibit this.

## Common Mistakes

- **Wiring ESD but forgetting to deploy TPS first.** ESD calls TPS over HTTP. If TPS isn't deployed with the new integration, ESD gets 404s. Always deploy TPS before testing ESD wiring.
- **Creating service/controller for an integration that has no dropdown fields.** If all workflow action inputs are free-text, you don't need ESD-side service/controller at all. The generic integration management endpoints handle everything.
- **Forgetting to add the TPS client dependency to ESD's pom.xml.** The generated API client classes live in a TPS Maven artifact. ESD must declare it as a dependency.
- **Forgetting to regenerate OpenAPI sources after adding the ESD spec.** Run `mvn generate-sources` or the specific execution to generate the controller interface before writing the controller.
