# ESD OpenAPI Spec Pattern

## File Location

`esd-app/src/main/resources/openapi/v1/appIntegrations/management/{service}-server.yaml`

## Purpose

Defines the REST endpoints that the ESD controller implements. The OpenAPI generator creates:
- Controller interface (e.g., `ContactApi`, `MeetingApi`) — the controller implements this
- DTO classes — request/response models used by the controller

This is **separate from the TPS OpenAPI spec**. TPS has its own spec for TPS controllers. ESD has its own spec for ESD controllers.

## Template

```yaml
openapi: "3.0.2"
info:
  title: {ServiceName} Integration Helper APIs
  version: "1.0"

paths:
  /integrations/{service}/{resource}:
    get:
      tags:
        - {ServiceName}
      summary: List {resource} for dropdown
      description: "Returns {resource} from {ServiceName} for use in workflow action dropdowns"
      operationId: list{Resource}
      parameters:
        - in: query
          name: integration_id
          schema:
            type: integer
            format: int64
          required: true
          description: The integration instance ID
        - in: query
          name: search_key
          schema:
            type: string
          required: false
          description: Optional search filter
      responses:
        '200':
          description: Success
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/AtomicDropDownObjectResponse'
        '400':
          description: Bad Request
        '401':
          description: Unauthorized
        '500':
          description: Internal Server Error

components:
  schemas:
    AtomicDropDownObjectResponse:
      type: object
      properties:
        data:
          type: array
          items:
            $ref: '#/components/schemas/DropDownObject'
    DropDownObject:
      type: object
      properties:
        label:
          type: string
        value:
          type: string
```

## Reference

Look at `zoom-server.yaml` for a real example with paginated responses.

## Key Rules

- `integration_id` query param is **required** on every endpoint — ESD needs it to know which tenant's integration to call
- Response DTOs should use `AtomicDropDownObjectResponse` or `PaginatedAtomicDropDownObjectResponse` for dropdown helpers
- Check if shared schemas already exist in `schema.yaml` before creating new ones
