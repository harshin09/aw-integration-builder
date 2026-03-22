---
name: aw-research-integration
description: Use when starting a new third-party integration — researches external API docs, identifies the correct auth type for marketplace listing, and produces a structured spec that feeds into /aw-new-integration
user-invocable: true
---

# Integration Research

Research a third-party service's public API and produce a structured spec for building a TPS integration.

## Input

```
/aw-research-integration {ServiceName} {action1,action2,action3}
```

`callApi` is always auto-included — don't specify it.

## What To Research

For the given service, find:
1. **Official API docs** — base URL, API reference, auth guide
2. **Correct auth type** — follow the rules in [references/auth-selection-rules.md](references/auth-selection-rules.md)
3. **Endpoint details** for each requested action — method, path, request/response shapes, headers
4. **Rate limits, pagination style, webhook support**
5. **Java SDK** — check Maven Central for an official SDK
6. **Marketplace/partner program** — this dictates auth type (see auth selection rules)

## Before Writing Output

- Read `Apps.java` to confirm this service doesn't already exist. If it does, stop and tell the user.
- Identify a **similar existing integration** to use as code reference (see [references/auth-type-reference-map.md](references/auth-type-reference-map.md))

## Output

Create `docs/integration-research/{service-name}-research.md` following the template in [references/research-output-template.md](references/research-output-template.md).

See [examples/zoom-research.md](examples/zoom-research.md) for a completed example.

Present a summary and wait for user confirmation before proceeding.

## Gotchas

See [gotchas.md](gotchas.md) for common research mistakes that break downstream skills.
