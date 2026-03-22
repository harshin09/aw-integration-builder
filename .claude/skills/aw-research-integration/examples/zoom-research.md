# Zoom Integration Research

## Summary
- **Service**: Zoom
- **API Base URL**: https://api.zoom.us/v2
- **API Docs**: https://developers.zoom.us/docs/api/
- **Auth Type**: OAUTH2
- **Java SDK**: No — use raw HTTP
- **Webhooks**: Yes — meeting.started, meeting.ended, user.created, user.updated
- **Rate Limits**: 100 req/min per access token (rate-limited per user)
- **Pagination**: Page number based (page_size + page_number params)
- **Similar Existing Integration**: Zoom (this is the reference itself)

## Auth Decision

| Question | Answer |
|---|---|
| Auth methods available | OAuth2, Server-to-Server OAuth, JWT (deprecated) |
| Has marketplace/partner program? | Yes — Zoom App Marketplace |
| Marketplace-required auth | OAuth2 (authorization code grant) |
| Deprecated auth methods | JWT (sunset June 2023) |
| Latest API version | v2 |
| **Selected auth type** | **OAUTH2** |
| **Reason** | **Required for Zoom App Marketplace listing. JWT is deprecated.** |

## Authentication Details

| Field | Value |
|---|---|
| Authorization URL | https://zoom.us/oauth/authorize |
| Token URL | https://zoom.us/oauth/token |
| Scopes | user:read:list_users:admin, meeting:write:meeting:admin, meeting:read:list_meetings:admin, cloud_recording:read:list_recording_files:admin, contact:read:list_contacts:admin |
| Grant Type | authorization_code |
| Request Body Type | FORM_ENCODED |
| Supports Refresh | Yes |
| Token Expiry | 3600 seconds (1 hour) |

### SSM Keys Required
- `apps.zoom.clientId`
- `apps.zoom.clientSecret`

### Manual Setup Steps
1. Go to https://marketplace.zoom.us/develop/create → Create OAuth App
2. Set redirect URI to `https://{domain}/oauth/callback`
3. Add required scopes listed above
4. Copy Client ID and Client Secret to SSM

## Actions

### listUsers
- **Purpose**: List all users in a Zoom account for user sync
- **HTTP Method**: GET
- **Endpoint**: /users
- **Query Params**: page_size (int, default 30), page_number (int, default 1), status (string: active/inactive/pending)
- **Response Body**:
```json
{
  "page_count": 1,
  "page_number": 1,
  "page_size": 30,
  "total_records": 1,
  "users": [
    {
      "id": "abcD3fGhI",
      "first_name": "John",
      "last_name": "Doe",
      "email": "john@example.com",
      "type": 1,
      "status": "active"
    }
  ]
}
```
- **Pagination**: Page number (page_number param, total_records in response)
- **Rate Limit**: 100 req/min

### createMeeting
- **Purpose**: Create a Zoom meeting for a user from workflow automation
- **HTTP Method**: POST
- **Endpoint**: /users/{userId}/meetings
- **Headers**: Content-Type: application/json
- **Request Body**:
```json
{
  "topic": "Meeting topic",
  "type": 2,
  "start_time": "2024-01-01T10:00:00Z",
  "duration": 60,
  "timezone": "America/New_York",
  "settings": {
    "join_before_host": true,
    "mute_upon_entry": true
  }
}
```
- **Response Body**:
```json
{
  "id": 123456789,
  "topic": "Meeting topic",
  "start_url": "https://zoom.us/s/...",
  "join_url": "https://zoom.us/j/...",
  "password": "abc123"
}
```
- **Pagination**: N/A
- **Rate Limit**: 100 req/min

### callApi (auto-included)
- Standard TPS generic HTTP call pattern — no research needed
- Reference ZoomProxyImpl or any existing ProxyImpl.callApi() method

## Risks & Notes
- Zoom's token endpoint uses FORM_ENCODED body, not JSON — must use FORM_BASED_OAUTH2 or handle encoding in the client
- Rate limits are per-access-token, not per-app — each tenant has its own limit
- Meeting IDs can be either numeric or UUID format — endpoints accept both
