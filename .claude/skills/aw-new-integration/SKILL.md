---
name: aw-new-integration
description: Use after /aw-research-integration is approved — scaffolds all TPS connection files (enum, config, provider, factory, proxy, controller, OpenAPI, migration) for a new third-party integration
user-invocable: true
---

# New Integration Scaffold

Generate all boilerplate files needed to connect Atomicwork to a new third-party service. Reads the research doc and creates the connection layer.

## Input

```
/aw-new-integration {ServiceName}
```

**Prerequisite:** Research doc must exist at `docs/integration-research/{service-name}-research.md`. If missing, tell the user to run `/aw-research-integration` first.

## What To Generate

Read the research doc, identify the auth type, then generate these files:

### Registration (enums & factories)
1. **`core/model/entity/enums/Apps.java`** — add enum with next available int ID
2. **`core/model/pojo/BizApps.java`** — add matching string enum entry
3. **`core/model/converter/EnumConverter.java`** — add Apps→BizApps mapping
4. **`core/client/ClientProviderFactory.java`** — add switch case in `getByAppMarketPlace()`
5. **`core/client/config/ClientConfigConverter.java`** — add config class mapping

### Client layer
6. **`core/client/config/{Service}ClientConfig.java`** — use template from [references/client-configs/](references/client-configs/) matching auth type
7. **`core/client/impl/{Service}ClientProvider.java`** — SDK: [references/client-provider-with-sdk.java](references/client-provider-with-sdk.java), raw HTTP: [references/client-provider-raw-http.java](references/client-provider-raw-http.java)
8. If raw HTTP → also create **`core/client/serviceclient/I{Service}HttpClient.java`** + **`impl/{Service}HttpClientImpl.java`**

### Install handler
9. **OAuth2/FORM_BASED_OAUTH2** → create **`core/client/handler/install/impl/{Service}Handler.java`** implementing `IAppInstallHandler<{Service}ClientConfig>` — handles OAuth authorization URL, token exchange, token refresh. See [references/install-handler-oauth2.java](references/install-handler-oauth2.java). Register in **`AppInstallHandlerFactory.java`** switch.
10. **API_KEY/BASIC_AUTH** → create **`core/client/handler/basic/impl/{Service}Handler.java`** implementing `ICredBasedAuthHandler<{Service}ClientConfig>` — validates credentials via ping. See [references/install-handler-credential.java](references/install-handler-credential.java). Register in **`CredBasedAuthHandlerFactory.java`** switch.
11. **MTLS** → create credential handler **plus** 2 extra classes:
    - **`core/client/handler/basic/impl/{Service}Handler.java`** — implements `ICredBasedAuthHandler`, uses TokenService for ping/refresh. Register in **`CredBasedAuthHandlerFactory.java`**.
    - **`core/service/integrations/{service}/{Service}TokenService.java`** — acquires tokens via MTLS certificates. See [references/mtls-token-service.java](references/mtls-token-service.java).
    - **`core/service/integrations/{service}/{Service}SSLContextBuilder.java`** — builds SSLContext from PEM certs. See [references/mtls-ssl-context-builder.java](references/mtls-ssl-context-builder.java).
    - Uses shared `core/util/SSLKeyUtils.java` (already exists) for PEM parsing.

### Constants (if integration has multiple API paths or config values)
12. **`core/service/integrations/{service}/{Service}Constants.java`** or **`core/constant/{Service}Constants.java`** — API base path, endpoint patterns, error codes, OAuth URLs, timeouts. Most integrations have this.

### Auth header provider (for callApi)
12. If the service uses non-standard auth headers (e.g., Okta uses `SSWS` instead of `Bearer`) → create **`core/service/integrations/callapi/providers/{Service}AuthHeaderProvider.java`** implementing `IAuthHeaderProvider`. Register in **`CredBasedAuthHandlerFactory.getAuthHeaderProvider()`** switch. See [references/auth-header-provider.java](references/auth-header-provider.java).

### Proxy + controller
13. **`core/service/integrations/{service}/I{Service}Proxy.java`** — interface with `callApi` + action stubs as comments
14. **`core/service/integrations/{service}/{Service}ProxyImpl.java`** — `callApi` fully implemented, action methods added later by `/aw-add-integration-action`
15. **`controller/integrations/{service}/{Service}ApiImpl.java`** — controller stub wired to proxy

### OpenAPI + code generation
16. **`src/main/resources/openApi/integrations/v1/{service}.yaml`** — minimal skeleton
17. **`pom.xml`** — add 2 OpenAPI generator execution blocks (client + controller/DTO). See [references/pom-openapi-generator.xml](references/pom-openapi-generator.xml).

### Database migration
18. **`src/main/resources/db/migration/V{x}_{ts}__add_{service}_entity.sql`** — use template from [references/migrations/](references/migrations/)

### Configuration (OAuth2/FORM_BASED_OAUTH2/MTLS only)
19. **`src/main/resources/application.properties`** — add credential property entries (e.g., `apps.{service}.clientId=${SERVICE_CLIENT_ID:x}`)
20. **`deploy/base/templates/deployment.yaml`** — add env var entries for `{SERVICE}_CLIENT_ID`, `{SERVICE}_CLIENT_SECRET`
21. **`deploy/base/templates/secrets.yaml`** — add K8s secret mappings

### SDK dependency (if applicable)
22. **`pom.xml`** — add Maven dependency if research doc specifies a Java SDK

## How To Adapt

- **Always read the reference integration** (identified in the research doc) before generating code. Match its exact style — imports, annotations, formatting.
- If something in the research doc doesn't fit the standard templates, adapt. Not every integration is cookie-cutter.
- Run `./mvnw com.spotify.fmt:fmt-maven-plugin:format` after generating all files.

## Output

Present a summary of all files created, list manual steps needed (SSM keys, OAuth app registration, icon SVG), and tell the user the next step is `/aw-esd-integration-wiring {ServiceName}`.

Wait for confirmation.

## Gotchas

See [gotchas.md](gotchas.md) for common scaffold mistakes.
