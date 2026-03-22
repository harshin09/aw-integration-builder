# Example: DocuSign WE Wiring

DocuSign has 3 actions: getEnvelope, createEnvelope, updateEnvelope. Simple integration — single API client (EnvelopeApi).

## Files Created/Modified

| File | What | Why |
|---|---|---|
| `DocuSignThirdpartyClientConfig.java` (new) | 1 bean: EnvelopeApi | Single TPS API client |
| `DocuSignActions.java` (new) | 3 methods with @RegisterFunction | One per action |
| `DocuSignActionExecutor.java` (new) | 3 execute methods | Bridges Flowable → Actions |
| `ActionHelperV2.java` (modified) | 3 case entries | Maps action names → executor EL |
| `common/pom.xml` (modified) | tps-docusign-client dependency | Version 1.0.3-SNAPSHOT |
| `automations/pom.xml` (modified) | tps-docusign-client dependency | Same version |
| `journeys/pom.xml` (modified) | tps-docusign-client dependency | Same version |
| `DocuSignActionsTest.java` (new) | 8 tests | Success + error per action |

## ActionHelperV2 Mapping

```java
case "DOCUSIGN_GET_ENVELOPE" -> {
  return "${docuSignActionExecutor.executeGetEnvelope(execution)}";
}
case "DOCUSIGN_CREATE_ENVELOPE" -> {
  return "${docuSignActionExecutor.executeCreateEnvelope(execution)}";
}
case "DOCUSIGN_UPDATE_ENVELOPE" -> {
  return "${docuSignActionExecutor.executeUpdateEnvelope(execution)}";
}
```

## Key Patterns

- Action name format: `DOCUSIGN_GET_ENVELOPE` = `{APP_ENUM}_{ACTION_NAME}`
- Bean name: `@Service("docuSignActionExecutor")` matches `${docuSignActionExecutor...}` in EL
- All API calls pass `tenantId` and `integrationId` as first two params
- Field constants match TPS migration requestForm `reference_key` values
