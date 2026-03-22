---
name: aw-build-integration
description: Use when building a new third-party integration end-to-end — guides you through research, TPS scaffold, ESD wiring, actions, WE wiring, frontend wiring, and deployment across all 4 repos
user-invocable: true
---

# Build Integration (Orchestrator)

One-command entry point to build a complete third-party integration across **4 repos** (TPS, ESD, workflow-engine, esd-frontend). Guides you through every phase with review gates.

## Input

```
/aw-build-integration {ServiceName} {action1,action2,action3}
```

**Example:**
```
/aw-build-integration Linear getTeams,createIssue,getIssue
```

- `callApi` is always auto-included
- Actions should be listed in **dependency order** — list actions before create actions

## Phases

7 phases, sequential. Each has a **review gate**.

### Phase 1: Research (TPS repo)
**Invokes:** `/aw-research-integration {ServiceName} {actions}`
**Produces:** Research doc at `docs/integration-research/{service-name}-research.md`
**Review gate:** Present summary (auth type, endpoints, SDK, SSM keys).

---

### Phase 2: TPS Connection (TPS repo)
**Invokes:** `/aw-new-integration {ServiceName}`
**Produces:** Enum, config, provider, factory, proxy, install handler, OpenAPI, migration, pom config, deploy templates

**Review gate:** List files + manual steps (OAuth registration, SSM keys, icon SVG).

---

### Phase 3: ESD Wiring (ESD repo)
**Invokes:** `/aw-esd-integration-wiring {ServiceName}`
**Produces:** Feature flag, trusted knowledge, config beans, service, controller, OpenAPI spec, pom updates, tests

**Review gate:** List files created. Connection is now complete end-to-end.

---

### Phase 4: Build Actions (TPS repo)
Loops through each action in order.

**Invokes:** `/aw-add-integration-action {ServiceName} {actionName}`
**Produces:** Proxy method, HTTP client method, OpenAPI endpoint, controller endpoint, action migration with requestForm/responseForm, unit test

**Review gate per action:** List files, show requestForm fields, verify API call logic.

After all actions done, `callApi` is verified.

---

### Phase 5: WE Wiring (workflow-engine repo)
**Invokes:** `/aw-we-integration-wiring {ServiceName} {actions}`
**Produces:** Actions class with @RegisterFunction + callApi, ActionExecutor, ThirdpartyClientConfig, ActionHelperV2 mapping, pom.xml deps (3 modules), tests

Optionally also produces Journeys delegates if actions are used in CMMN flows.

**Review gate:** List files. Verify ActionHelperV2 mappings match TPS action_function_name values.

---

### Phase 6: Frontend Wiring (esd-frontend repo)
**Invokes:** `/aw-fe-integration-wiring {ServiceName} {actions}`
**Produces:** Settings page, AllowedMarketplaceApps enum, action types, workflow node types

If custom action UI needed: form components, journey/flow model types, journey action drawers.

**Review gate:** List files. Most integrations only need settings + generic ExternalApp handler (~7 files).

---

### Phase 7: Final Checklist

```
PRE-DEPLOYMENT CHECKLIST:

  Code quality (4 repos):
  ☐ Format TPS: cd third-party-app-integration && ./mvnw com.spotify.fmt:fmt-maven-plugin:format
  ☐ Format ESD: cd esd && mvn com.spotify.fmt:fmt-maven-plugin:format
  ☐ Format WE: cd workflow-engine && mvn com.spotify.fmt:fmt-maven-plugin:format
  ☐ Lint Frontend: cd esd-frontend && yarn lint
  ☐ Run TPS tests: cd third-party-app-integration && ./mvnw test
  ☐ Run ESD tests: cd esd && mvn test -T100
  ☐ Run WE tests: cd workflow-engine && mvn test
  ☐ All API call logic written in ProxyImpl methods

  Configuration:
  ☐ SSM secrets added (if OAuth2/FORM_BASED_OAUTH2/MTLS)
  ☐ Icon SVG uploaded to CDN
  ☐ Feature flag defined in ESD
  ☐ TPS client JAR published (needed by WE + ESD)

POST-DEPLOYMENT CHECKLIST:

  Deploy (order matters):
  ☐ 1. Deploy TPS first
  ☐ 2. Deploy WE (depends on TPS at runtime)
  ☐ 3. Deploy ESD (depends on TPS at runtime)
  ☐ 4. Deploy Frontend
  ☐ 5. Enable feature flag for test tenant

  Test:
  ☐ Test OAuth flow / API key setup (connect the integration)
  ☐ Test each action in workflow builder
  ☐ Test callApi with a custom request
  ☐ Test dropdown options load correctly
  ☐ Test with a real workflow end-to-end
  ☐ Test settings page (connect/disconnect)
```

## How To Resume

Run the orchestrator again — it detects what's done:
- Research doc exists → skip Phase 1
- TPS enum in Apps.java → skip Phase 2
- ESD feature flag defined → skip Phase 3
- Actions in TPS Actions.java → skip completed actions in Phase 4
- WE Actions class exists → skip Phase 5
- Frontend AllowedMarketplaceApps entry → skip Phase 6

## Gotchas

See [gotchas.md](gotchas.md).
