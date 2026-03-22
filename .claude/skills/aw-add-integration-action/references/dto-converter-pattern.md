# DTO Converter Pattern

## When You Need It

A DTO converter is needed when the **external API expects a different structure** than what the OpenAPI spec defines. This commonly happens when:

- The external API uses **nested JSON** but the workflow builder sends **flat fields**
- A field needs to be **transformed** (e.g., enum value to string, comma-separated to array)
- Multiple flat fields need to be **combined into a nested object**

## When You Don't Need It

If the OpenAPI request/response DTOs map 1:1 to the external API format, skip the converter.

## Example: Zoom Meeting Create

The workflow builder sends flat fields:
```json
{
  "topic": "Meeting topic",
  "type": 2,
  "join_before_host": true,
  "mute_upon_entry": true
}
```

But the Zoom API expects nested settings:
```json
{
  "topic": "Meeting topic",
  "type": 2,
  "settings": {
    "join_before_host": true,
    "mute_upon_entry": true
  }
}
```

The converter bridges this gap.

## File Location

`core/model/adapter/converter/{service}/{Service}DTOConverter.java`

## Pattern

```java
package com.atomicwork.thirdpartyappintegration.core.model.adapter.converter.{service};

public class {Service}DTOConverter {

  // Static utility methods — no Spring bean needed
  public static {Service}ApiRequest toApiRequest({Service}ControllerRequest controllerRequest) {
    return {Service}ApiRequest.builder()
        .field1(controllerRequest.getField1())
        .nestedObject(NestedObject.builder()
            .nestedField(controllerRequest.getFlatField())
            .build())
        .build();
  }
}
```

## When To Create Custom POJOs

If the external API's request/response structure is complex and can't be represented by the auto-generated DTOs, create POJOs in `core/model/pojo/{service}/`:

- `{Service}{Action}Request.java` — intermediate request model
- `{Service}{Action}Response.java` — intermediate response model

These are used inside the ProxyImpl to build the external API call, then the response is converted back to the controller DTO.
