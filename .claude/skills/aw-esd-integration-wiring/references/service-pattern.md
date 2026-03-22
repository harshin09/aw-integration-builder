# ESD Integration Service Pattern

## Interface

**File:** `esd-app/src/main/java/com/atomicwork/esd/integration/apps/IAtomic{Service}Service.java`

```java
package com.atomicwork.esd.integration.apps;

// Define methods for what the frontend/workflows need
// Typically: dropdown helpers (list users, list groups, list teams)

public interface IAtomic{Service}Service {

    // Example: List users for dropdown in workflow action
    {ResponseType} listUsers(Long integrationId, String searchKey);

    // Example: List groups for dropdown
    {ResponseType} listGroups(Long integrationId);
}
```

## Implementation

**File:** `esd-app/src/main/java/com/atomicwork/esd/integration/apps/impl/Atomic{Service}ServiceImpl.java`

```java
package com.atomicwork.esd.integration.apps.impl;

// Reference: AtomicZoomServiceImpl.java (simple), AtomicOktaServiceImpl.java (complex)

@Service
@AllArgsConstructor
public class Atomic{Service}ServiceImpl implements IAtomic{Service}Service {

    // Inject TPS API clients (registered as beans in ThirdPartyAppConfig)
    private final {Service}UsersApi usersApi;
    private final {Service}GroupsApi groupsApi;

    @Override
    public {ResponseType} listUsers(Long integrationId, String searchKey) {
        // Call TPS API client
        // Transform TPS response DTO → ESD response DTO
        // Handle errors
    }
}
```

## When This Is Needed

| Scenario | Need Service? | Why |
|---|---|---|
| Integration has dropdown fields in workflow actions | **Yes** | Frontend calls ESD endpoint to populate dropdowns |
| Integration only has free-text inputs | **No** | No dropdown helpers needed |
| Integration syncs users/assets | **Yes** | ESD needs to manage sync lifecycle |
| Integration is connection-only (no actions yet) | **No** | Add later when actions are built |

## Zoom Example (Minimal)

```java
@Service
@AllArgsConstructor
public class AtomicZoomServiceImpl implements IAtomicZoomService {
    private final ContactsApi contactsApi;
    private final MeetingsApi meetingsApi;

    @Override
    public ContactListResponse listContacts(Long integrationId, Optional<String> searchKey) {
        return contactsApi.searchCompanyContacts(
            TenantContext.getTenantId(), integrationId, searchKey, Optional.empty());
    }
}
```

## Okta Example (Complex)

Has 10+ methods: listGroups, listUsers, getUser, getUserSchema, listGroupUsers, getFieldMappings, etc. Only build this level of complexity when the integration genuinely needs it.
