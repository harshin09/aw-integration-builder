# Auth Type Selection Rules

Many services support multiple auth methods. Follow these rules in priority order.

## Rule 1: Marketplace-First

If the service has a marketplace or partner app program, use the auth method required for listing. This is non-negotiable.

| Service Example | Marketplace | Required Auth |
|---|---|---|
| Rippling | Rippling App Shop | OAuth2 |
| Salesforce | AppExchange | OAuth2 |
| Atlassian (Jira/Confluence) | Atlassian Marketplace | OAuth2 |
| Slack | Slack App Directory | OAuth2 |
| ServiceNow | ServiceNow Store | OAuth2 |
| Zoom | Zoom App Marketplace | OAuth2 |

Search for: "{ServiceName} marketplace", "{ServiceName} partner app program", "{ServiceName} app directory"

## Rule 2: Latest Version Only

Never use a deprecated auth method, even if it still works. Common deprecation patterns:
- Basic Auth → OAuth2 (Atlassian, GitHub)
- API keys → OAuth2 (for better security/scoping)
- Legacy tokens → OAuth2 with scopes

Search for: "{ServiceName} API authentication deprecated", "{ServiceName} sunset basic auth"

## Rule 3: OAuth2 Over API Key When Both Available

- Choose **OAuth2** if Atomicwork manages the connection centrally (one app, many tenants)
- Choose **API_KEY** only if each customer must generate their own key in their admin dashboard and no marketplace listing is needed

## Rule 4: Latest API Version

Always use the latest stable API version. Do NOT use:
- Deprecated endpoints (even if functional)
- Beta/preview endpoints (unless no stable alternative — flag as risk)
- Legacy v1 when v2/v3 exists

Search for: "{ServiceName} API changelog", "{ServiceName} API versioning"

## TPS Auth Types

| TPS AuthType | ID | When To Use |
|---|---|---|
| `API_KEY` | 1 | Customer generates a static key. No marketplace requirement. |
| `BASIC_AUTH` | 2 | Username + password. **Only if no other option exists.** |
| `OAUTH2` | 3 | OAuth 2.0 authorization code grant, JSON token response. **Default for marketplace apps.** |
| `FORM_BASED_OAUTH2` | 4 | OAuth 2.0 but token endpoint expects form-encoded body. |
| `MTLS` | 5 | Mutual TLS with client certificates. Rare (e.g., ADP). |
