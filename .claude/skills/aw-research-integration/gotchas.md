# Gotchas — Integration Research

These are common mistakes that cause problems in downstream skills. Check every one before finalizing a research doc.

## Auth Type Selection

- **Don't pick Basic Auth if OAuth2 is available.** Many services still document Basic Auth but are actively deprecating it (Atlassian, GitHub, Jira). Always search for "{Service} deprecate basic auth" or "{Service} sunset API key" before choosing.
- **Marketplace requirement overrides everything.** If the service has an app marketplace (Rippling App Shop, Salesforce AppExchange, Slack App Directory, Atlassian Marketplace), the marketplace dictates auth type — almost always OAuth2. Ignoring this means Atomicwork can never be listed.
- **OAuth2 vs FORM_BASED_OAUTH2 — check the token endpoint.** Some services document OAuth2 but their token endpoint only accepts `application/x-www-form-urlencoded` (not JSON). Getting this wrong causes silent auth failures. Look at the token endpoint docs carefully, or search "{Service} OAuth token endpoint content type".
- **Some services use different auth for different API versions.** For example, a service might use API keys for v1 but require OAuth2 for v2. Always use the latest stable version's auth method.

## Endpoint Research

- **Don't research deprecated endpoints.** Always check the API changelog or versioning page. Search "{Service} API v2" or "{Service} API latest version". If v1 endpoints work but v2 exists, use v2.
- **GraphQL vs REST — pick what TPS can handle.** TPS uses REST. If a service is GraphQL-only (like Linear), document the GraphQL queries but note that the ProxyImpl will need to wrap them in HTTP POST calls to the GraphQL endpoint.
- **Pagination style matters for the OpenAPI spec.** Get this right — cursor-based, offset, or page-number pagination each result in different query parameters and response shapes.
- **Don't assume response shapes from blog posts.** Only use official API reference docs. Third-party tutorials often show outdated response formats.

## SDK vs Raw HTTP

- **Prefer an official Java SDK if it's maintained.** Check the last release date on Maven Central. If the SDK hasn't been updated in 12+ months, it may not support the latest API version — flag this as a risk.
- **Some SDKs are wrappers around REST, some aren't.** If the SDK is a thin REST wrapper, raw HTTP might be simpler. If it handles auth token refresh, retries, and pagination — use it.

## Common Oversights

- **Forgetting to check rate limits per-endpoint.** Some services have different rate limits for read vs write operations. A "list users" endpoint might allow 100 req/min but "create user" only 10 req/min.
- **Missing required headers.** Some services require custom headers beyond Authorization (e.g., `X-Api-Version`, `Notion-Version`, `Accept: application/json`). Check the API docs for required headers.
- **Webhook event types.** If the service supports webhooks, list the specific event types relevant to the requested actions. Don't just say "supports webhooks" — say which events.
