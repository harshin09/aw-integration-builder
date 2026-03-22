---
name: aw-we-integration-wiring
description: Use after TPS actions are built — wires the workflow engine so both BPMN automations and CMMN journeys can execute TPS integration actions. Creates Actions class, Executor, Client configs, ActionHelperV2 mapping, callApi, Journeys delegates, and tests.
user-invocable: true
---

# WE Integration Wiring

Wire the workflow engine to execute TPS integration actions. Covers both **Automations** (BPMN) and **Journeys** (CMMN). Without this, actions exist in TPS but workflows can't trigger them.

## Input

```
/aw-we-integration-wiring {ServiceName} {action1,action2,...}
```

**Prerequisite:** TPS actions must be built — the TPS OpenAPI spec must have endpoints defined.

## What To Generate

### Automations (always)

1. **Automations Client Config** — `automations/.../configurations/{Service}ThirdpartyClientConfig.java`
   - Spring `@Bean` per TPS API class. Base path: `tps.host + "/{service}"`
   - See [references/client-config.java](references/client-config.java)

2. **Actions Class** — `common/.../actions/{service}/{Service}Actions.java`
   - One `@RegisterFunction` method per action + a `{service}CallApi` method (always included)
   - Extracts params via `FieldHandlerServiceV2`, calls TPS API client
   - `callApi` uses shared `CallApiRequestBuilder` + `AppActionApi` (from `tps-action-client`)
   - See [references/actions-class.java](references/actions-class.java) and [references/callapi-method.java](references/callapi-method.java)

3. **Action Executor** — `automations/.../delegates/{Service}ActionExecutor.java`
   - Bridges Flowable BPMN → Actions. One `execute{Action}()` per action + `executeCallApi()`
   - See [references/executor-class.java](references/executor-class.java)

4. **ActionHelperV2 Mapping** — modify `common/.../automation/ActionHelperV2.java`
   - Add `case "{APP_ENUM}_{ACTION_NAME}" ->` entries in `ExternalAppActionNode` switch
   - Include `{APP_ENUM}_CALL_API` entry

5. **Helper Class** (if needed) — `common/.../actions/{service}/{Service}Helper.java`
   - Only when actions share utility logic (e.g., email→ID lookup like Okta). Most integrations don't need this.

### Journeys (if actions will be used in journey flows)

6. **Journeys Client Config** — `journeys/.../thirdpartyClients/{Service}ThirdpartyClientConfig.java`
   - Same beans as Automations config but in journeys' Spring context
   - See [references/journeys-client-config.java](references/journeys-client-config.java)

7. **Journey Delegates** — `journeys/.../workflowDelegates/journeys/{Service}{Action}.java`
   - One class per action. Uses `JourneyUtil`, `FlowableUtil`, `JobTaskMapService`
   - Extracts config via `journeyUtil.getHrsdAction()`, calls TPS API, updates job status
   - See [references/journey-delegate.java](references/journey-delegate.java)

### Always

8. **pom.xml Dependencies** — `common/pom.xml`, `automations/pom.xml`, `journeys/pom.xml`
   - Add version property + dependency for `tps-{service}-client` in all three

9. **Actions Tests** — `common/src/test/.../actions/{service}/{Service}ActionsTest.java`
   - Success + ApiException per action. Uses `JsonToExecutionContextConverter`
   - See [references/actions-test.java](references/actions-test.java)

10. **Executor Tests** — `automations/src/test/.../delegates/{Service}ActionExecutorTest.java`
    - Tests each execute method: transforms context, calls action, stores output
    - 3 of 9 audited integrations have separate executor tests (Workday, Slack, JumpCloud)

## Deciding: Automations-only vs Automations + Journeys

- **Automations-only** (most integrations): Zoom, DocuSign, Workday, Linear, PagerDuty, JumpCloud — steps 1-5, 8-10
- **Automations + Journeys** (IAM/HR integrations used in onboarding): Okta, Azure AD, Slack — all steps 1-10

If unsure, start Automations-only. Journeys delegates can be added later.

## Gotchas

See [gotchas.md](gotchas.md).
