// Template: callApi method — add to every Actions class
// Reference: OktaActions.oktaCallApi()
// Uses shared CallApiRequestBuilder + AppActionApi from tps-action-client
// callApi is always auto-included for every integration

@RegisterFunction(
    name = "{service}CallApi",
    description = "Call {ServiceName} API with the given parameters",
    app_name = "{APP_ENUM}")
public com.atomicwork.thirdpartyappintegration.client.action.model.WebhookExecuteResponse
    {service}CallApi(ExecutionContext executionContext) throws Exception {
  // Build CallApiRequest using the common utility
  CallApiRequest request = callApiRequestBuilder.buildFromExecutionContext(executionContext);

  // Use AppActionApi.callApi endpoint
  return appActionApi.callApi(
      com.atomicwork.thirdpartyappintegration.client.action.model.AppName.fromValue("{APP_ENUM}"),
      executionContext.getTenantId(),
      request);
}

// Required imports and injected dependencies:
// - CallApiRequestBuilder callApiRequestBuilder (from common helpers)
// - AppActionApi appActionApi (from tps-action-client, bean defined in automations config)
