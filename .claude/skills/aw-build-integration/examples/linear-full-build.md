# Example: Building Linear Integration End-to-End

## Input
```
/aw-build-integration Linear getTeams,createIssue
```

## Phase 1: Research
```
Research complete for Linear:

  Auth Type: OAUTH2
  Actions: getTeams, createIssue, callApi (auto)
  SDK: No — use raw HTTP (Linear uses GraphQL wrapped in REST)
  SSM Keys: apps.linear.clientId, apps.linear.clientSecret
  Reference Integration: Zoom (OAuth2, raw HTTP)

  Full research doc: docs/integration-research/linear-research.md

  Does this look correct? (yes / edit)
```
User: **yes**

---

## Phase 2: TPS Connection
```
  Files created:
  ✓ Apps.java — added LINEAR(91)
  ✓ BizApps.java — added LINEAR
  ✓ EnumConverter.java — added mapping
  ✓ LinearClientConfig.java (OAuth2)
  ✓ LinearClientProvider.java (raw HTTP)
  ✓ ILinearHttpClient.java + LinearHttpClientImpl.java
  ✓ ClientProviderFactory.java — added switch case
  ✓ ClientConfigConverter.java — added mapping
  ✓ LinearHandler.java (OAuth install handler)
  ✓ AppInstallHandlerFactory.java — added case
  ✓ ILinearProxy.java (callApi + stubs)
  ✓ LinearProxyImpl.java (callApi implemented)
  ✓ linear.yaml (OpenAPI skeleton)
  ✓ LinearApiImpl.java (controller stub)
  ✓ pom.xml — OpenAPI generator config
  ✓ V91_1711100000__add_linear_entity.sql
  ✓ application.properties — apps.linear.clientId/clientSecret
  ✓ deploy/deployment.yaml + secrets.yaml — LINEAR_CLIENT_ID/SECRET

  MANUAL STEPS:
  ☐ Register OAuth app at https://linear.app/settings/api
  ☐ Set redirect URI
  ☐ Add to SSM: apps.linear.clientId, apps.linear.clientSecret
  ☐ Add linear.svg icon

  Done? (yes)
```
User: **yes**

---

## Phase 3: ESD Wiring
```
  Files created:
  ✓ ThirdPartyLinearConfig.java — TeamsApi bean
  ✓ IAtomicLinearService.java — listTeams()
  ✓ AtomicLinearServiceImpl.java
  ✓ LinearController.java — GET /api/integrations/linear/teams
  ✓ linear-server.yaml (ESD OpenAPI spec)
  ✓ esd-app/pom.xml — tps-linear-client dep + OpenAPI gen
  ✓ Features.java — LINEAR_FEATURE
  ✓ TrustedKnowledgeAppType.java — LINEAR(91)
  ✓ TrustedKnowledgeSynonymMap.java — "linear", "Linear"
  ✓ V267.1711100001__add_linear_trusted_knowledge.sql
  ✓ AtomicLinearServiceImplTest.java

  Connection complete: Frontend → ESD → TPS → Linear API
```
User: **yes**

---

## Phase 4: Build Actions

### Action 1/3: getTeams
```
  Files created/modified:
  ✓ Actions.java — LINEAR_GET_TEAMS(191)
  ✓ ILinearProxy.getTeams() method
  ✓ LinearProxyImpl.getTeams() — needs API call logic
  ✓ ILinearHttpClient.getTeams()
  ✓ LinearHttpClientImpl.getTeams() — needs implementation
  ✓ linear.yaml — GET /teams endpoint
  ✓ LinearApiImpl.getTeams() controller
  ✓ V91_1711100002__add_linear_get_teams_action.sql
  ✓ LinearProxyImplTest.testGetTeams()

  MANUAL: Write API call logic in LinearProxyImpl.getTeams()
  Reference: GET https://api.linear.app/v2/teams

  requestForm: no input fields (lists all teams)
  responseForm: [] (used for dropdowns, not workflow output)

  Done? (yes)
```

### Action 2/3: createIssue
```
  Files created/modified:
  ✓ Actions.java — LINEAR_CREATE_ISSUE(192)
  ✓ ILinearProxy.createIssue() method
  ✓ linear.yaml — POST /issues endpoint
  ...

  requestForm fields:
  1. team_id (DROPDOWN, required) — "Team to create the issue in"
     options_uri: /api/integrations/linear/teams?integration_id=${integration_id}
  2. title (SHORT_TEXT, required) — "Title of the issue"
  3. description (LONG_TEXT, optional) — "Detailed description of the issue (supports markdown)"
  4. priority (DROPDOWN, optional) — "Issue priority level"
     options: Urgent/High/Medium/Low/No Priority

  responseForm:
  1. id (STRING) — Issue ID
  2. url (STRING) — Issue URL in Linear

  Done? (yes)
```

### Action 3/3: callApi (auto-verified)
```
  ✓ callApi already implemented in Phase 2
  ✓ Function name: linearCallApi
  ✓ URL validation: ensures URL starts with Linear API base
```

---

## Phase 5: Final Checklist
```
  PRE-DEPLOYMENT:
  ☐ Format TPS code
  ☐ Format ESD code
  ☐ Run TPS tests
  ☐ Run ESD tests
  ☐ All API call logic written
  ☐ SSM secrets added
  ☐ Icon SVG added

  POST-DEPLOYMENT:
  ☐ Deploy TPS to m3
  ☐ Deploy ESD to m3
  ☐ Enable LINEAR_FEATURE for test tenant
  ☐ Test OAuth flow
  ☐ Test getTeams action
  ☐ Test createIssue action
  ☐ Test callApi
  ☐ Test full workflow

  Integration complete! 🎉
```
