# Example: Adding "Create Meeting" action to Zoom

## Input
```
/aw-add-integration-action Zoom createMeeting
```

## Files Created/Modified

1. **Actions.java** — added `ZOOM_CREATE_MEETING(168, Apps.ZOOM)`
2. **IZoomProxy.java** — added `createMeeting(Long integrationId, String userEmail, MeetingCreateRequest request)` method
3. **ZoomProxyImpl.java** — added implementation with HTTP call, error handling, logging
4. **IZoomHttpClient.java** — added `createMeeting(String userEmail, ZoomMeetingCreateRequest request)` method
5. **ZoomHttpClientImpl.java** — added implementation calling Zoom API
6. **zoom.yaml** — added `POST /users/{userId}/meetings` endpoint
7. **ZoomMeetingsApiImpl.java** — added controller endpoint
8. **V89_1765910394__add_zoom_actions.sql** — added action entity with requestForm
9. **ZoomDTOConverter.java** — added `toZoomMeetingCreateRequest()` because Zoom API needs nested `settings` object
10. **ZoomMeetingCreateRequest.java** — custom POJO for Zoom's nested API format
11. **ZoomMeetingSettings.java** — custom POJO for settings sub-object
12. **ZoomProxyImplTest.java** — added `testCreateMeeting()` test

## requestForm for this action

```json
[
  {
    "type": "DROPDOWN",
    "display_name": "User Email",
    "reference_key": "user_email",
    "required_field": true,
    "hint": "Email address of the Zoom user who will host this meeting",
    "order": 1,
    "placeholder": "Select host user",
    "data_type": "STRING",
    "additional_input_params": [
      {
        "input_type": "OPTION_BASED",
        "display_name": "Select from list",
        "options_uri": "/api/integrations/zoom/contacts?integration_id=${integration_id}",
        "is_paginated": true
      },
      {
        "input_type": "STANDARD_BASED",
        "display_name": "Insert data",
        "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
      }
    ]
  },
  {
    "type": "SHORT_TEXT",
    "display_name": "Topic",
    "reference_key": "topic",
    "required_field": true,
    "hint": "Name or topic for the meeting (visible to all participants)",
    "order": 2,
    "placeholder": "Enter meeting topic",
    "data_type": "STRING",
    "additional_input_params": [
      {
        "input_type": "STANDARD_BASED",
        "display_name": "Insert data",
        "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
      }
    ]
  },
  {
    "type": "DROPDOWN",
    "display_name": "Meeting Type",
    "reference_key": "type",
    "required_field": false,
    "hint": "Type of meeting — Instant starts immediately, Scheduled for a future time",
    "order": 3,
    "placeholder": "Select meeting type",
    "data_type": "INTEGER",
    "additional_input_params": [
      {
        "input_type": "OPTION_BASED",
        "display_name": "Select from list",
        "options": [
          {"label": "Instant Meeting", "value": "1"},
          {"label": "Scheduled Meeting", "value": "2"},
          {"label": "Recurring (No Fixed Time)", "value": "3"},
          {"label": "Recurring (Fixed Time)", "value": "8"}
        ]
      },
      {
        "input_type": "STANDARD_BASED",
        "display_name": "Insert data",
        "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
      }
    ],
    "default_selection": "2"
  },
  {
    "type": "NUMBER",
    "display_name": "Duration",
    "reference_key": "duration",
    "required_field": false,
    "hint": "Meeting length in minutes (e.g., 30, 60, 90)",
    "order": 4,
    "placeholder": "60",
    "data_type": "INTEGER",
    "additional_input_params": [
      {
        "input_type": "STANDARD_BASED",
        "display_name": "Insert data",
        "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
      }
    ],
    "default_selection": "60"
  }
]
```

## Dependency Note

The "User Email" field uses `options_uri: /api/integrations/zoom/contacts`. This endpoint was built as part of the `searchCompanyContacts` action, which was built **before** `createMeeting`.
