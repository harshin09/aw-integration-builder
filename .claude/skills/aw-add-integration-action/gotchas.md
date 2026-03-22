# Gotchas — Add Integration Action

## Action Dependencies

- **Build list actions before create/update actions.** If `createIssue` has a "Team" dropdown that fetches from `/api/integrations/linear/teams`, the `listTeams` action (and its controller endpoint) must exist first. Otherwise the dropdown will 404 at runtime.
- **Check if the `options_uri` endpoint already exists** before generating the migration. Read the OpenAPI spec and controller to verify.

## Actions.java Enum

- **Format is `{SERVICE}_{ACTION_NAME}({id}, Apps.{SERVICE})`** — not just the action name. The enum value includes the service prefix.
- **The integer ID must be globally unique** across ALL integrations, not just this service. Check the highest existing ID in Actions.java.
- **The action function name in the migration must match the proxy method name** — `action_function_name` = `"listUsers"` must match `IProxy.listUsers()`.

## requestForm JSON

- **Every field must have both `OPTION_BASED` and `STANDARD_BASED` input params.** The only exception is pure text/number fields where there's no meaningful list to select from — those can have `STANDARD_BASED` only.
- **`reference_key` must match the OpenAPI parameter/field name exactly.** If the OpenAPI spec says `user_email`, the reference_key must be `user_email`, not `userEmail`.
- **`order` must be sequential starting from 1.** Gaps or duplicates cause UI rendering issues.
- **`hint` text should be clear for non-technical users.** Don't just copy API docs verbatim — rephrase for clarity. Include format examples for dates, valid ranges for numbers.
- **`required_field` must match the API docs.** If the external API says a param is required, this must be `true`. Getting this wrong causes runtime failures when users skip required fields.

## NESTED_DROPDOWN

- **Use `NESTED_DROPDOWN` when one field's options depend on another.** Example: "Select user" → "Select their meeting". The parent field has `child_reference_key`, the child has `parent_reference_key`.
- **The child's `options_uri` must include the parent's value as a query param.** Example: `options_uri: /api/integrations/zoom/meetings?integration_id=${integration_id}&user_email=${user_email}`.
- **Both parent and child must be type `NESTED_DROPDOWN`**, not just one of them.

## responseForm JSON

- **Don't forget the responseForm.** It defines what output variables are available to subsequent workflow steps. If the action returns a meeting URL, that needs to be in the responseForm so the next step can use it.
- **Use `[]` (empty array) only if the action truly returns nothing useful** (e.g., a delete action).

## OpenAPI Spec

- **Every endpoint MUST have `X-Tenant-ID` and `X-Integration-ID` header parameters.** ESD always sends these. Missing them causes 400 errors.
- **Response schemas define the auto-generated DTOs.** Make sure the response schema matches what the external API actually returns — mismatches cause deserialization failures.

## DTO Converter

- **Only create a converter when flat→nested transformation is needed.** If the OpenAPI DTOs map 1:1 to the external API, skip it.
- **Put converters in `core/model/adapter/converter/{service}/`** not in the proxy or controller package.

## ProxyImpl Method

- **Follow the exact error handling pattern** from existing methods: catch `IgnorableBaseException`, then `BaseException`, then generic `Exception`. Don't simplify this.
- **Log the integrationId in every log statement.** This is critical for debugging in multi-tenant environments.
- **Use `getHttpClient()` helper** (created by Skill #1) — don't inline the client resolution logic.

## When to Split into Helper Classes

- **Create a `{Service}ErrorHandler.java`** when the integration has complex error parsing (e.g., GitHub's API returns errors in different JSON formats depending on the endpoint). Put it in `core/service/integrations/{service}/helper/`. Reference: `GithubErrorHandler.java`.
- **Create a `{Service}CacheService.java`** when list endpoints are called frequently for dropdowns and the data doesn't change often. Use Spring's `@Cacheable` with TTL. Reference: `SlackConversationCacheService.java`.
- **Create a `{Service}{Action}Updater.java`** helper when an update action has many optional fields that need conditional handling (e.g., GitHub issue updates with title, body, state, assignees, labels, milestones). Reference: `GithubIssueUpdater.java`.
- **Rule of thumb: split when ProxyImpl exceeds ~300 lines.** Each action method should be ~30-50 lines. If a single method is growing beyond 100 lines, extract a helper.
- **Controller wrapped responses**: Some integrations need both a DTO response and a raw response body (via `IOutboundProcessor`). If the action is used in workflows that need the raw JSON, add a wrapped variant in the controller. Reference: Slack and Okta controllers.

## Unit Test

- **Mock the HTTP client, not the proxy.** Test that the proxy correctly delegates to the HTTP client.
- **Test both success and error paths.** At minimum: one test where the API call succeeds, one where it throws.
- **Don't forget JavaDoc** on test methods with Purpose and Verifies sections.

## callApi Action (Special Rules)

- **`action_function_name` must be service-specific** — use `{service}CallApi` (e.g., `oktaCallApi`, `zoomCallApi`), NOT just `callApi`. Plain `callApi` causes function name collisions across integrations. Okta had to ship a follow-up migration (V99) to rename this.
- **URL validation is mandatory for callApi.** The ProxyImpl must validate that the URL starts with the service's base URL (e.g., `oktaClientConfig.getOrgUrl()`). Without this, callApi can be abused to call arbitrary URLs — **security risk**.
- **Auth header is added by the proxy, not the caller.** The hint text in the migration should say "Authorization header is automatically added" so users don't try to pass it themselves.
- **If the service uses non-standard auth** (e.g., Okta uses `SSWS` instead of `Bearer`), the callApi method must add the correct header format directly, not rely on the generic pattern.

## Auto-Pagination in Proxy

- **Some actions need to fetch ALL pages internally.** Example: Workday's `getEligibleLeaveTypes` auto-iterates all pages (100 per page) and combines results into a single response. The user never sees pagination.
- **Use this pattern when the workflow builder needs the complete list** (e.g., dropdown options that can't be paginated). Don't expose pagination params to the user in these cases.
- **Be careful with large datasets.** If the external API could return thousands of results, add a safety limit or log a warning.

## Custom POJOs

- **External APIs sometimes use non-standard JSON field names.** Use `@JsonProperty` annotations with the exact field name from the API. Example: Workday uses `@JsonProperty("ISO_3166-1_Alpha-3_Code")` and `@JsonProperty("Location_ID")`.
- **Use `@JsonIgnoreProperties(ignoreUnknown = true)`** on all POJO classes. External APIs frequently add new fields — without this annotation, new fields break deserialization.
- **Use `@JsonInclude(JsonInclude.Include.NON_NULL)`** when optional nested objects should be omitted from the request body if not set (e.g., Workday's optional `reason` and `position` objects in apply leave).

## Migration SQL

- **Use `(SELECT COALESCE(MAX(id), 0) + 1 FROM app_action_entity)` for IDs.** Never hardcode.
- **The `action` column value must match the integer in `Actions.java`.**
- **Escape single quotes** in JSON strings — use `''` inside SQL.
- **`module` should be `1`** (workflow module) unless told otherwise.
