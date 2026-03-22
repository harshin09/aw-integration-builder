# ESD Integration Controller Pattern

**File:** `esd-web-app/src/main/java/com/atomicwork/esd/controllers/integration/apps/{Service}Controller.java`

## Pattern

```java
package com.atomicwork.esd.controllers.integration.apps;

// Reference: ZoomController.java (simple), OktaAppController.java (complex)

@RestController
@RequestMapping("/api")
public class {Service}Controller implements {Service}Api {

    private final IAtomic{Service}Service {service}Service;

    public {Service}Controller(IAtomic{Service}Service {service}Service) {
        this.{service}Service = {service}Service;
    }

    @Override
    public ResponseEntity<{ResponseType}> listUsers(
            Long xIntegrationID,
            Optional<String> searchKey) {
        return ResponseEntity.ok(
            {service}Service.listUsers(xIntegrationID, searchKey.orElse(null)));
    }
}
```

## When This Is Needed

Only when the integration needs **REST endpoints in ESD** that the frontend calls. Common reasons:
- Dropdown helpers for workflow actions (`options_uri` in requestForm)
- Integration-specific pages in the frontend (settings, sync config)
- Data display (asset lists, user sync status)

## Key Rules

- Controller implements the generated OpenAPI interface (auto-generated from the ESD OpenAPI spec, not TPS)
- `@RequestMapping("/api")` — all ESD integration controllers use `/api` base path
- Delegate all logic to the service layer — controllers should be thin
- Use `TenantContext.getTenantId()` if the service method needs tenant ID
- Return `ResponseEntity.ok()` for 200, `ResponseEntity.status(HttpStatus.CREATED).body()` for 201

## ESD OpenAPI Spec

If adding a new controller, you also need to add an OpenAPI spec in ESD:
- **File:** `esd-app/src/main/resources/openApi/{service}-helper.yaml` (or similar)
- Defines the endpoints the controller implements
- Auto-generates the interface the controller implements

Check existing specs in that directory for the exact naming convention.
