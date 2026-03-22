# TPS API Client Bean Registration Pattern

## When to add beans

Only if the integration needs ESD to call TPS endpoints **directly** (for dropdown helpers, data fetching). If the integration only uses generic APIs (IntegrationApi, CredentialApi), no new beans needed.

## Simple: Add to ThirdPartyAppConfig.java

For 1-2 API clients, add beans to the existing config file:

```java
// In ThirdPartyAppConfig.java

@Bean
public {Service}UsersApi get{Service}UsersApi() {
    {Service}UsersApi api = new {Service}UsersApi();
    ApiClient apiClient = api.getApiClient();
    apiClient.setBasePath(env.getProperty("tps.url") + "/{service}");
    apiClient.setConnectTimeout(Integer.parseInt(env.getProperty("tps.connection.timeout")));
    apiClient.setDebugging(Boolean.parseBoolean(env.getProperty("tps.debug")));
    apiClient.setHttpClient(
        ClientBuilder.newClient(
            new ClientConfig()
                .connectorProvider(new ApacheConnectorProvider())
                .register(new JerseyRequestTracingInterceptor())));
    return api;
}
```

## Complex: Create ThirdParty{Service}Config.java

For 3+ API clients, create a separate config class:

**File:** `esd-app/src/main/java/com/atomicwork/esd/configuration/ThirdParty{Service}Config.java`

```java
package com.atomicwork.esd.configuration;

// Reference: ThirdPartyZoomConfig.java

@Configuration
public class ThirdParty{Service}Config {

    @Autowired
    private Environment env;

    @Bean
    public {Service}UsersApi get{Service}UsersApi() {
        // same pattern as above, basePath = tps.url + "/{service}"
    }

    @Bean
    public {Service}GroupsApi get{Service}GroupsApi() {
        // same pattern
    }

    // ... more API client beans as needed
}
```

## Key Rules

- `basePath` is always `tps.url` + `/{service}` (matches TPS controller `@RequestMapping("/api/{service}")`)
- Always set connection timeout, debugging, and Jersey HTTP client with tracing
- API client classes are auto-generated from the TPS OpenAPI spec (added to ESD via Maven dependency)
- Bean names must be unique — use `get{Service}{Resource}Api()` pattern
