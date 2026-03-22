# {ServiceName} Integration Research

## Summary
- **Service**: {ServiceName}
- **API Base URL**: https://api.example.com
- **API Docs**: {link to official docs}
- **Auth Type**: {API_KEY | BASIC_AUTH | OAUTH2 | FORM_BASED_OAUTH2 | MTLS}
- **Java SDK**: {Yes (groupId:artifactId:version) | No — use raw HTTP}
- **Webhooks**: {Yes — event types | No}
- **Rate Limits**: {summary}
- **Pagination**: {cursor | offset | page | none}
- **Similar Existing Integration**: {name} (use as code reference)

## Auth Decision

| Question | Answer |
|---|---|
| Auth methods available | {list all supported methods} |
| Has marketplace/partner program? | Yes/No — {name of program} |
| Marketplace-required auth | {method or N/A} |
| Deprecated auth methods | {list or none} |
| Latest API version | v{X} |
| **Selected auth type** | **{chosen type}** |
| **Reason** | **{why this was chosen over alternatives}** |

## Authentication Details

### For OAUTH2 / FORM_BASED_OAUTH2:
| Field | Value |
|---|---|
| Authorization URL | https://... |
| Token URL | https://... |
| Scopes | scope1, scope2 |
| Grant Type | authorization_code |
| Request Body Type | JSON / FORM_ENCODED |
| Supports Refresh | Yes/No |
| Token Expiry | {seconds or N/A} |

### For API_KEY / BASIC_AUTH:
| Field | Value |
|---|---|
| Header Name | Authorization / X-API-Key / custom |
| Format | Bearer {token} / Basic {base64} / {raw key} |
| Customer Provides | API key from {where in their dashboard} |

### For MTLS:
| Field | Value |
|---|---|
| Certificate Type | PEM / PKCS12 |
| Token URL | https://... |
| Additional Fields | {list} |

### SSM Keys Required
{List exact SSM key names, or "None — credentials provided per-tenant at install time"}

### Manual Setup Steps
1. {Step 1}
2. {Step 2}

## Actions

### {actionName}
- **Purpose**: {what this action does in Atomicwork workflows}
- **HTTP Method**: {GET/POST/PUT/PATCH/DELETE}
- **Endpoint**: {full path}
- **Headers**: {required headers beyond Authorization}
- **Query Params**: {list with types}
- **Request Body**:
```json
{exact JSON shape}
```
- **Response Body**:
```json
{exact JSON shape}
```
- **Pagination**: {details or N/A}
- **Rate Limit**: {specific to this endpoint or general}

### callApi (auto-included)
- Standard TPS generic HTTP call pattern — no research needed
- Reference any existing ProxyImpl.callApi() method

## Risks & Notes
- {API quirks, deprecation warnings, beta endpoints}
- {Rate limit concerns}
- {Known issues}
