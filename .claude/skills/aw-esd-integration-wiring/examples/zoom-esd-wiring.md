# Example: Zoom ESD Wiring (Minimal)

Zoom is the simplest ESD integration — no pre/post install hooks, no app sync, just dropdown helpers.

## Files Created/Modified

| File | What | Why |
|---|---|---|
| `ThirdPartyZoomConfig.java` (new) | 2 beans: ContactsApi, MeetingsApi | Zoom has 2 TPS API clients |
| `IAtomicZoomService.java` (new) | Interface: listContacts(), listUserMeetings() | Dropdown helpers for workflow actions |
| `AtomicZoomServiceImpl.java` (new) | Calls TPS ContactsApi/MeetingsApi | Implements the interface |
| `ZoomController.java` (new) | REST endpoints: GET /contacts, GET /meetings | Frontend calls these for dropdowns |
| `PreInstallActions.java` | **No changes** | Zoom needs no pre-install setup |
| `PostInstallActions.java` | **No changes** | Zoom needs no post-install setup |

## Total: 4 new files, 0 modified files

This is the minimum viable ESD wiring. Compare with Okta which has 80+ files — but that includes IAM, user sync, webhooks, skills, and entitlement management built over many months.

## Why Zoom Needs ESD Wiring at All

Zoom's workflow actions have dropdown fields:
- "Create Meeting" → **User Email** dropdown fetches from `/api/integrations/zoom/contacts`
- "List Meeting Registrants" → **Meeting** dropdown fetches from `/api/integrations/zoom/meetings`

These ESD endpoints call TPS, which calls Zoom's API. Without ESD wiring, the dropdowns would 404.
