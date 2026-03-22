# Gotchas — New Integration Scaffold

Common mistakes when scaffolding integrations that cause build failures or runtime bugs.

## ClientConfig

- **OAuth2 configs MUST extend `InstallBaseClientConfig`** and use `@SuperBuilder`, `@Getter`, `@Setter`, `@NoArgsConstructor`. API_KEY configs use `@Value`, `@Builder` instead — they do NOT extend `InstallBaseClientConfig`. Mixing these up causes serialization failures.
- **`@JsonProperty` names must match what the OAuth token response returns.** If the service returns `access_token`, the field annotation must be `@JsonProperty("access_token")`, not `@JsonProperty("accessToken")`.
- **Don't forget `@JsonIgnoreProperties(ignoreUnknown = true)`** — without it, any extra field in the token response breaks deserialization.

## ClientProviderFactory

- **Add the switch case BEFORE the `default` throw.** If you add it after, it's dead code.
- **Don't forget `ClientConfigConverter` too.** The factory resolves the provider, but `ClientConfigConverter` maps raw JSON config → typed `ClientConfig` class. Missing this causes `ClassCastException` at runtime.

## Apps Enum

- **Check for ID gaps.** IDs are not sequential (e.g., 12 jumps to 14, 21 jumps to 22 then 23 then 24 then jumps to 51). Use the next number after the current highest, don't try to fill gaps.
- **The enum name must match exactly what the migration uses for the `apps` column value.** The integer ID in the enum must match the integer in the migration SQL.

## Proxy Implementation

- **`callApi` must handle the Authorization header.** It should add the Bearer token from the ClientConfig. Don't assume the caller passes it in the headers map.
- **Use `clientConfigResolver.getOrRefresh()`** not `clientConfigResolver.get()`. The `getOrRefresh` method handles token expiry and refresh automatically for OAuth2 integrations.
- **Error handling pattern must catch `IgnorableBaseException` and `BaseException` separately** before the generic `Exception` catch. See any existing ProxyImpl for the exact pattern.

## Migration

- **Use `(SELECT COALESCE(MAX(id), 0) + 1 FROM app_marketplace_entity)` for the ID.** Don't hardcode IDs — they vary across environments.
- **The `apps` column value must be the integer from `Apps.java`**, not the enum name string.
- **OAuth meta JSON: `clientId` and `clientSecret` fields are SSM property paths**, not actual credentials. Format: `apps.{service}.clientId` — these get resolved at runtime from SSM.
- **Escape single quotes in JSON** inside SQL strings. Use `''` (double single quote) for any apostrophes in descriptions.

## OpenAPI Spec

- **Don't generate DTOs manually.** They're auto-generated from the OpenAPI spec during `mvn generate-sources`. Writing them by hand means they'll be overwritten on next build.
- **Every endpoint must include `X-Tenant-ID` and `X-Integration-ID` header parameters.** Missing these causes 400 errors when ESD calls TPS.

## Install Handler

- **OAuth2 handlers go in `handler/install/impl/`, credential handlers go in `handler/basic/impl/`.** Different directories, different interfaces (`IAppInstallHandler` vs `ICredBasedAuthHandler`). Don't mix them up.
- **Register OAuth2 handlers in `AppInstallHandlerFactory`**, credential handlers in **`CredBasedAuthHandlerFactory`**. Two different factories.
- **The ping method for credential handlers must use a lightweight read-only endpoint.** Don't call a write endpoint — you're just validating credentials, not creating data.
- **OAuth2 handlers need `@Value("${apps.{service}.clientId}")` fields** — these resolve from application.properties at startup. If the property doesn't exist, the app won't start.

## BizApps & EnumConverter

- **BizApps entry must use the exact same name as the Apps enum** — `ZOOM("ZOOM")` not `ZOOM("Zoom")`.
- **EnumConverter maps Apps→BizApps.** If you forget this, DTO serialization of the app type returns null.

## Auth Header Provider

- **Only needed when auth format isn't standard Bearer token.** Okta uses `SSWS`, some services use custom headers. If it's standard OAuth2 Bearer, you don't need a custom provider — the default handles it.
- **Must be registered in `CredBasedAuthHandlerFactory.getAuthHeaderProvider()`.** If unregistered, callApi throws `UnsupportedOperationException`.

## pom.xml OpenAPI Generator

- **Two execution blocks are required** — one generates the Java client (for ESD), one generates Spring controller interfaces + DTOs (for TPS). Missing either breaks the build.
- **The execution `<id>` must be unique** across all integrations. Use `{service}-client` and `{service}`.
- **Package names follow strict convention**: client goes in `client.{service}`, controller in `controller.integrations.{service}`, DTOs in `dto.integrations.{service}`.

## application.properties & Deploy Templates

- **Only needed for OAuth2/FORM_BASED_OAUTH2/MTLS** — API_KEY and BASIC_AUTH credentials are stored per-tenant in the DB, not in properties.
- **Property format**: `apps.{service}.clientId=${SERVICE_CLIENT_ID:x}` — the `:x` provides a default so the app starts locally without real credentials.
- **Deploy templates**: add env vars in `deployment.yaml` AND secret mappings in `secrets.yaml`. Missing either causes deployment failures.

## Constants Class

- **Create `{Service}Constants.java` if the integration has multiple API paths, error codes, or config values.** 4 out of 5 real integrations have one (GitHub, Slack, DocuSign, ADP). Without it, magic strings scatter across ProxyImpl, HttpClientImpl, and Handler.
- **Location:** `core/service/integrations/{service}/{Service}Constants.java` or `core/constant/{Service}Constants.java`
- **Common contents:** API base path, endpoint patterns, error code constants, default timeouts, OAuth URLs, TLS version (for MTLS)

## MTLS — Much More Complex Than Other Auth Types

- **MTLS needs 3 extra classes beyond ClientConfig** — the MTLS template in `references/client-configs/mtls.java` is just the config. The real implementation also needs:
  1. **`{Service}TokenService.java`** — builds SSLContext from certificates, acquires OAuth tokens via MTLS, caches tokens with expiry
  2. **`{Service}SSLContextBuilder.java`** — parses PEM-encoded cert/key, creates Java KeyStore + TrustStore, initializes SSLContext with TLSv1.2
  3. Uses shared **`SSLKeyUtils.java`** (already exists in `core/util/`) for PEM parsing
- **MTLS uses `CredBasedAuthHandlerFactory`**, NOT `AppInstallHandlerFactory`.** It's credential-based because the user provides certificates at install time, not an OAuth authorization code flow.
- **No `application.properties` entries needed for MTLS** — credentials are per-tenant, stored in `credential_entity`, not in SSM/env vars.
- **No deploy template entries needed** — no `{SERVICE}_CLIENT_ID` env vars like OAuth2.
- See [references/mtls-token-service.java](references/mtls-token-service.java) and [references/mtls-ssl-context-builder.java](references/mtls-ssl-context-builder.java) for templates.

## Environment Switching (Dev vs Prod URLs)

- **Some services have separate dev/prod environments** (DocuSign: `account-d.docusign.com` vs `account.docusign.com`, ADP: different base URLs).
- **Store the environment in ClientConfig** as a field (e.g., `environment: "developer"` or `"production"`).
- **The install handler must pick the correct OAuth/API URLs** based on the environment value. Don't hardcode one environment.
- **The migration should include an environment field** in the `fields` array so the user can choose at install time.

## General

- **Run the formatter.** Code that doesn't match Google Java Format will fail CI.
- **Don't create test files in this skill.** Tests are handled by `/aw-integration-tests` after actions are added.
