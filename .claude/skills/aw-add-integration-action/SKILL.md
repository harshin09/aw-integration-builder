---
name: aw-add-integration-action
description: Use when adding a workflow action (e.g., listUsers, createIssue) to an existing TPS integration — creates proxy method, controller endpoint, OpenAPI path, action migration with UI form fields, and unit test
user-invocable: true
---

# Add Integration Action

Add a single workflow action to an existing integration. Run this once per action.

## Input

```
/aw-add-integration-action {ServiceName} {actionName}
```

**Example:**
```
/aw-add-integration-action Zoom createMeeting
```

**Prerequisite:** The integration must already be scaffolded via `/aw-new-integration`. If it doesn't exist, tell the user to run that first.

## What To Generate

Read the research doc at `docs/integration-research/{service-name}-research.md` for the action's endpoint details, then generate:

### 1. Actions Enum Entry
- **File:** `core/model/entity/enums/Actions.java`
- Add `{SERVICE}_{ACTION_NAME}({nextId}, Apps.{SERVICE_ENUM})`
- Find the highest existing action ID, use next available

### 2. Proxy Method
- **File:** `core/service/integrations/{service}/I{Service}Proxy.java` — add method signature with JavaDoc
- **File:** `core/service/integrations/{service}/{Service}ProxyImpl.java` — add implementation with HTTP call logic stub, error handling pattern, and logging

### 3. HTTP Client Method (if raw HTTP, no SDK)
- **File:** `core/client/serviceclient/I{Service}HttpClient.java` — add method
- **File:** `core/client/serviceclient/impl/{Service}HttpClientImpl.java` — add implementation that calls the external API

### 4. OpenAPI Endpoint
- **File:** `src/main/resources/openApi/integrations/v1/{service}.yaml` — add path with request/response schemas, `X-Tenant-ID` and `X-Integration-ID` headers

### 5. Controller Endpoint
- **File:** `controller/integrations/{service}/{Service}ApiImpl.java` — add endpoint method implementing the generated interface

### 6. Action Migration
- **File:** `src/main/resources/db/migration/V{x}_{ts}__add_{service}_{action}_action.sql`
- Insert `app_action_entity` with `requestForm` and `responseForm` JSON
- Follow the field rules in [references/request-form-field-rules.md](references/request-form-field-rules.md)
- See [references/action-migration-template.sql](references/action-migration-template.sql)

### 7. DTO Converter (if needed)
- **File:** `core/model/adapter/converter/{service}/{Service}DTOConverter.java`
- Only needed when the external API expects nested structures but the OpenAPI spec uses flat fields
- See [references/dto-converter-pattern.md](references/dto-converter-pattern.md)

### 8. Custom POJOs (if needed)
- **File:** `core/model/pojo/{service}/{Service}{Action}Request.java` (or Response)
- Only needed when you need intermediate models between the controller DTO and the external API format

### 9. Unit Test
- **File:** Add test method to existing `{Service}ProxyImplTest.java`
- Mock the HTTP client, verify the proxy method calls it correctly
- Test success path and error path

## Action Build Order Matters

Some actions depend on others for their dropdown lists. Build **list actions before create/update actions**.

```
listUsers     → needed by createMeeting (dropdown: "which user hosts the meeting?")
listGroups    → needed by addUserToGroup (dropdown: "which group?")
listTeams     → needed by createIssue (dropdown: "which team?")
```

If an action's dropdown field needs an `options_uri` that doesn't exist yet, flag it:

```
⚠️  Field "user_email" needs endpoint: GET /api/integrations/{service}/users
    This endpoint doesn't exist yet. Build "listUsers" action first.
```

## Output

Present a summary of all files created/modified, flag any dependency issues, and ask the user to:
1. Write the API call logic in the ProxyImpl method (the unique part)
2. Review the requestForm field definitions
3. Run the test

Then suggest the next action to build, or `/aw-integration-tests` if all actions are done.

## Gotchas

See [gotchas.md](gotchas.md) for common action mistakes.
