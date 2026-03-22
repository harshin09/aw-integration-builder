# Example: Okta WE Wiring (Maximal — Automations + Journeys)

Okta has 12 actions + callApi. Uses both Automations and Journeys. Has helper class and journey delegates.

## Files Created/Modified

### Automations (BPMN)
| File | What |
|---|---|
| `automations/.../configurations/OktaThirdpartyClientConfig.java` (new) | Beans: UserApi, GroupApi, LogsApi, AppActionApi |
| `common/.../actions/okta/OktaActions.java` (new) | 12 @RegisterFunction methods + oktaCallApi |
| `common/.../actions/okta/OktaHelper.java` (new) | Shared email→userID lookup utility |
| `automations/.../delegates/OktaActionsExecutor.java` (new) | 12 execute methods + executeCallApi |
| `ActionHelperV2.java` (modified) | 13 case entries (12 actions + CALL_API) |

### Journeys (CMMN)
| File | What |
|---|---|
| `journeys/.../thirdpartyClients/OktaThirdpartyClientConfig.java` (new) | Beans: UserApi, GroupApi (journeys context) |
| `journeys/.../workflowDelegates/journeys/OktaAddUser.java` (new) | Journey delegate for add user |
| `journeys/.../workflowDelegates/journeys/OktaAddUserToGroup.java` (new) | Journey delegate for add to group |
| `journeys/.../workflowDelegates/journeys/OktaDeactivateUser.java` (new) | Journey delegate for deactivate |
| `journeys/.../workflowDelegates/journeys/OktaRemoveUserFromGroup.java` (new) | Journey delegate for remove from group |
| `journeys/.../workflowDelegates/journeys/OktaSuspendUser.java` (new) | Journey delegate for suspend |
| `journeys/.../workflowDelegates/journeys/oktaUtils/OktaHelper.java` (new) | Separate helper copy for journeys |

### pom.xml (all three)
| File | Version |
|---|---|
| `common/pom.xml` | tps-okta-client 2.2.2-SNAPSHOT |
| `automations/pom.xml` | tps-okta-client 2.2.2-SNAPSHOT |
| `journeys/pom.xml` | tps-okta-client 2.1.6-SNAPSHOT (can diverge) |

### Tests
| File | Count |
|---|---|
| `common/.../actions/okta/OktaActionsTest.java` | Tests per action |

## Key Differences from DocuSign (Simple)

| Aspect | DocuSign (simple) | Okta (full) |
|---|---|---|
| Journeys delegates | None | 5 delegate classes |
| Journeys client config | None | Separate config file |
| Helper class | None | OktaHelper (email→ID) |
| callApi | Not present (older) | oktaCallApi with CallApiRequestBuilder |
| Actions count | 3 | 12 + callApi |
| pom.xml versions | Consistent | Can diverge between modules |
