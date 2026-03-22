# Gotchas — WE Integration Wiring

## TPS Client JAR

- **TPS client JAR must be published before WE can build.** The Actions class imports from `com.atomicwork.thirdpartyappintegration.client.{service}.*`. If the JAR isn't in the Maven repo, WE fails to compile.
- **Version must match across all 3 pom.xml files.** `common/pom.xml`, `automations/pom.xml`, and `journeys/pom.xml` all declare the same version property and dependency. Miss one and you get inconsistent builds.
- **Use `-SNAPSHOT` suffix for dev versions.** e.g., `1.0.0-SNAPSHOT`. Only drop SNAPSHOT for releases.

## Client Config

- **Base path format is `tps.host + "/{service}"`** — NOT `tps.host + "/api/{service}"`. The `tps.host` property already includes the base path.
- **Automations config must register both tracing interceptors.** `JerseyRequestTracingInterceptor` and `JerseyExecutionTracingInterceptor`. Missing tracing loses request correlation.
- **Journeys config is simpler** — no tracing interceptors needed (see Okta journeys config). But bean names must not collide with Automations beans. Use `get{Service}{Resource}Api()` naming.
- **Use `ApacheConnectorProvider`** in Automations config — the default Jersey connector has issues with Java 21 modules.

## Actions Class

- **`@RegisterFunction` name must match the `action_function_name` in TPS migration** — this is how the workflow engine routes to the correct method. Mismatch = action silently does nothing.
- **`app_name` in `@RegisterFunction` must be the BizApps string** — e.g., `"DOCUSIGN"`, `"INCIDENT_IO"`. Must match `BizApps.java` enum value exactly.
- **Field names must match TPS migration `requestForm` `reference_key` values** — extracted via `FieldHandlerServiceV2.getFieldFromInputParams()`.
- **Always pass `context.getTenantId()` and `context.getIntegrationId()` to TPS API calls** — these map to `X-Tenant-ID` and `X-Integration-ID` headers. Without them, TPS returns 400.
- **Catch `ApiException` specifically before generic `Exception`** — `ApiException` is from the TPS client JAR. Generic catch should wrap in `new ApiException(message)`.

## callApi Method

- **Every integration must include a `{service}CallApi` method.** It uses the shared `CallApiRequestBuilder` + `AppActionApi` from `tps-action-client`. This is NOT optional.
- **`AppActionApi` bean must be defined in the client config** — it comes from `tps-action-client` dependency (already in common/pom.xml), but needs a Spring bean in the Automations config.
- **`AppName.fromValue("{APP_ENUM}")` must match the BizApps enum string exactly.**
- **Don't forget the `{APP_ENUM}_CALL_API` entry in ActionHelperV2.**

## Executor

- **Bean name annotation matters.** `@Service("docuSignActionExecutor")` — the name must match the Spring EL expression in ActionHelperV2: `${docuSignActionExecutor.executeGetEnvelope(execution)}`.
- **Always store output via `flowableHelper.storeOutputWithOriginalResponse()`** — without this, downstream workflow steps can't access the action's response data.
- **One execute method per action** — even if the methods look similar. Each maps to a specific ActionHelperV2 entry.

## ActionHelperV2

- **Action name format is `{APP_ENUM}_{ACTION_NAME}`** — e.g., `DOCUSIGN_GET_ENVELOPE`, `INCIDENT_IO_CREATE_INCIDENT`. All uppercase with underscores.
- **Add cases inside the `ExternalAppActionNode` switch** — newer integrations use this pattern. Don't create legacy node types.
- **Don't forget `{APP_ENUM}_CALL_API`** — e.g., `INCIDENT_IO_CALL_API`. Every integration needs this mapping.

## Journey Delegates

- **Only needed if actions will be used in CMMN journey flows** — most integrations (Zoom, DocuSign, Workday) don't need this. Only IAM/HR integrations used in onboarding (Okta, Azure AD) have journey delegates.
- **Each delegate is its own class** — not methods on a shared class. Pattern: `{Service}{ActionName}.java` with `@Service("{Service}{ActionName}")` bean name.
- **Journey delegates use `JourneyUtil.getHrsdAction()` to get config** — completely different from Automations' `ExecutionContext` pattern. Don't try to reuse Automations code.
- **Must update `JobTaskMapService` status** — `TaskStatus.SUCCESS` on success, `TaskStatus.FAILED` with `ErrorType.EXTERNAL` (TPS error) or `ErrorType.SYSTEM` (unexpected) on failure.
- **Journey delegates also need an `ActionConfig` DTO in ESD** — e.g., `OktaAddUserTask` in `com.atomicwork.esd.dto`. This may require ESD-side changes too.

## Helper Classes

- **Only create when multiple actions share utility logic** — e.g., Okta's email→userID lookup used by deactivate, suspend, remove-from-group. Don't create helpers for single-use logic.
- **Place in same package as Actions class** — `common/.../actions/{service}/{Service}Helper.java`.

## Tests

- **Use `JsonToExecutionContextConverter.fromJson()` for test data** — don't construct `ExecutionContext` manually.
- **Test both success and ApiException cases per action** — minimum 2 tests per action method.
- **`appActionInputs` in test JSON must use the same field names as the Actions class constants.**
- **Test callApi method too** — mock `CallApiRequestBuilder` and `AppActionApi`.
