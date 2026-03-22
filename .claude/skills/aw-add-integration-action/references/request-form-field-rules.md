# Request Form Field Rules

Every input field in a workflow action has **exactly 2 input options** for the user:

1. **OPTION_BASED** — "Select from list" → dropdown populated by a TPS API endpoint
2. **STANDARD_BASED** — "Insert data" → user picks from Atomicwork's own fields/placeholders

## Field Types

| Type | When To Use | Example |
|---|---|---|
| `DROPDOWN` | Field where the user selects from a list (most common) | User, group, team, status |
| `NESTED_DROPDOWN` | Field whose options depend on another field's selection (parent→child). Uses `parent_reference_key` and `child_reference_key` | Select user → then select their meeting |
| `MULTI_DROPDOWN` | Field where user can select **multiple values** from a list | Invite multiple email addresses to a meeting |
| `SHORT_TEXT` | Free text input (URLs, IDs, short strings) | Worker ID, API endpoint URL |
| `LONG_TEXT` | Multi-line text input (descriptions, body content, JSON) | Request body, agenda, description |
| `NUMBER` | Numeric input (page size, duration, count) | Page size, meeting duration |
| `DATE` | Date picker field (YYYY-MM-DD format) | Leave date, start date |

## OPTION_BASED — Where Do the List Options Come From?

The `options_uri` points to a **TPS API endpoint** that returns the list. This endpoint must already exist.

**Examples:**

| Field | options_uri | What it returns |
|---|---|---|
| User Email (Zoom) | `/api/integrations/zoom/contacts?integration_id=${integration_id}` | List of Zoom users |
| Group (Okta) | `/api/integrations/okta/groups?integration_id=${integration_id}` | List of Okta groups |
| Repository (GitHub) | `/api/integrations/github/repositories?integration_id=${integration_id}` | List of GitHub repos |
| Team (Linear) | `/api/integrations/linear/teams?integration_id=${integration_id}` | List of Linear teams |

**If the endpoint doesn't exist yet**, it needs to be built as a separate action first.

For small fixed lists (e.g., meeting types: live/scheduled/upcoming), use inline `options` array instead of `options_uri`:
```json
"options": [
  {"label": "Live", "value": "live"},
  {"label": "Scheduled", "value": "scheduled"}
]
```

## STANDARD_BASED — Always the Same

This option is identical for every field. Always use:
```json
{
  "input_type": "STANDARD_BASED",
  "display_name": "Insert data",
  "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
}
```

## NESTED_DROPDOWN — Parent/Child Dependencies

When one dropdown depends on another (e.g., "select a user" → "select their meeting"):

**Parent field:**
```json
{
  "type": "NESTED_DROPDOWN",
  "reference_key": "user_email",
  "child_reference_key": "meeting_id",
  ...
}
```

**Child field:**
```json
{
  "type": "NESTED_DROPDOWN",
  "reference_key": "meeting_id",
  "parent_reference_key": "user_email",
  "additional_input_params": [{
    "input_type": "OPTION_BASED",
    "options_uri": "/api/integrations/{service}/meetings?integration_id=${integration_id}&user_email=${user_email}",
    "is_paginated": true
  }]
}
```

## MULTI_DROPDOWN — Multiple Selections

When a field allows selecting **multiple values** (e.g., invite several people to a meeting):

```json
{
  "type": "MULTI_DROPDOWN",
  "display_name": "Meeting Invitees",
  "reference_key": "meeting_invitees_emails",
  "data_type": "STRING",
  "additional_input_params": [
    {
      "input_type": "OPTION_BASED",
      "display_name": "Select from list",
      "options_uri": "/api/integrations/{service}/users?integration_id=${integration_id}",
      "is_paginated": true
    },
    {
      "input_type": "STANDARD_BASED",
      "display_name": "Insert data",
      "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
    }
  ]
}
```

The value sent to the proxy is a `List<String>` instead of a single `String`.

## DATE — Date Picker

For date inputs, use `DATE` type. The value is always `YYYY-MM-DD` format:

```json
{
  "type": "DATE",
  "display_name": "Leave Date",
  "reference_key": "date",
  "required_field": true,
  "hint": "Date for the time off request (format: YYYY-MM-DD)",
  "placeholder": "2026-01-15",
  "data_type": "STRING",
  "additional_input_params": [
    {
      "input_type": "STANDARD_BASED",
      "display_name": "Insert data",
      "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
    }
  ]
}
```

## Hint Text Rules

- **Read API docs for accuracy** but **write the hint for a non-technical workflow builder user**
- Include the format when relevant (e.g., "Date in ISO 8601 format (e.g., 2025-01-15T10:00:00Z)")
- Include valid range when relevant (e.g., "Number of results per page (default: 30, max: 300)")
- For dropdown fields, describe what the user is selecting (e.g., "Zoom user who will host this meeting")
- `hint` and `hint_html` should have the same content

## Required Fields

- `required_field: true` or `false` — taken directly from the external API docs
- If the API docs say a parameter is required, mark it `true`
- If optional, mark `false`

## Field Properties Reference

```json
{
  "type": "DROPDOWN",
  "default": true,
  "display_name": "Human-readable field name",
  "reference_key": "snake_case_api_param_name",
  "can_edit": true,
  "required_field": true,
  "hint": "Clear description for workflow builder users",
  "hint_html": "Same as hint",
  "order": 1,
  "placeholder": "Select or enter value",
  "data_type": "STRING",
  "regex_to_apply": null,
  "parent_reference_key": null,
  "advanced_settings": {
    "is_sensitive": false
  },
  "additional_input_params": [
    {
      "input_type": "OPTION_BASED",
      "display_name": "Select from list",
      "options_uri": "/api/integrations/{service}/{resource}?integration_id=${integration_id}"
    },
    {
      "input_type": "STANDARD_BASED",
      "display_name": "Insert data",
      "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
    }
  ],
  "default_selection": null
}
```

## data_type Values

| data_type | When |
|---|---|
| `STRING` | Text fields, dropdowns returning strings |
| `INTEGER` | Numeric fields (page_size, duration) |
| `BOOLEAN` | True/false toggles |

## Sensitive Fields

Set `"is_sensitive": true` in `advanced_settings` for fields containing passwords, tokens, or secrets.

---

## Response Form (responseForm)

The `responseForm` defines **what output fields** an action returns. These become available as variables in subsequent workflow steps. **Do not skip this** — if you return `[]`, downstream steps can't use the action's output.

### When to define responseForm fields

| Action Type | responseForm |
|---|---|
| **Create** actions (createMeeting, createIssue) | Return the created object's key fields (id, URL, status) |
| **Get/Detail** actions (getWorkerDetails) | Return all useful fields from the response (can be 20+ fields) |
| **List** actions (listUsers) | Usually `[]` — list data is used for dropdowns, not workflow outputs |
| **Delete/Update** actions | Usually `[]` or just a status field |
| **callApi** | Return `body` (STRING) and `statusCode` (INTEGER) |

### responseForm field structure

```json
[
  {
    "type": "SHORT_TEXT",
    "display_name": "Meeting Join URL",
    "reference_key": "join_url",
    "data_type": "STRING",
    "order": 1
  },
  {
    "type": "SHORT_TEXT",
    "display_name": "Meeting ID",
    "reference_key": "id",
    "data_type": "STRING",
    "order": 2
  },
  {
    "type": "NUMBER",
    "display_name": "Status Code",
    "reference_key": "statusCode",
    "data_type": "INTEGER",
    "order": 3
  }
]
```

### Real example: Zoom getMeetingRecordings (17 response fields)

This action returns recording details that the next workflow step might use (e.g., send the recording link via Slack):
- `share_url` (STRING) — shareable recording link
- `recording_count` (INTEGER) — number of recordings
- `total_size` (INTEGER) — total file size
- `download_access_token` (STRING) — token to download files
- `password` (STRING, sensitive) — recording password
- ... and 12 more fields

### Real example: Workday getWorkerDetails (22 response fields)

Returns employee data for downstream steps:
- `person_email`, `business_title`, `location_descriptor`, `country_iso_code`, etc.

**Rule of thumb:** If a subsequent workflow step might want to use a field from the action's response, include it in responseForm.
