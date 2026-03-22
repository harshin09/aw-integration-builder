// Template: Auth Header Provider for callApi
// Reference: OktaAuthHeaderProvider.java, SlackAuthHeaderProvider.java
// Purpose: Provides the correct Authorization header format for callApi requests
// Only needed when the service uses non-standard auth (not Bearer token)
// Register in: CredBasedAuthHandlerFactory.getAuthHeaderProvider() switch

package com.atomicwork.thirdpartyappintegration.core.service.integrations.callapi.providers;

import com.atomicwork.thirdpartyappintegration.core.client.config.IClientConfig;
import com.atomicwork.thirdpartyappintegration.core.service.integrations.callapi.IAuthHeaderProvider;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class {Service}AuthHeaderProvider implements IAuthHeaderProvider {

  @Override
  public Map<String, String> buildAuthHeaders(IClientConfig clientConfig) {
    // Adapt based on the service's auth format:

    // For API_KEY with custom header format (e.g., Okta uses "SSWS"):
    // var config = ({Service}ClientConfig) clientConfig;
    // return Map.of("Authorization", "SSWS " + config.getToken());

    // For Bearer token (standard OAuth2 — usually don't need a custom provider):
    // var config = ({Service}ClientConfig) clientConfig;
    // return Map.of("Authorization", "Bearer " + config.getAccessToken());

    // For Basic auth:
    // var config = ({Service}ClientConfig) clientConfig;
    // String encoded = Base64.getEncoder().encodeToString(
    //     (config.getUsername() + ":" + config.getPassword()).getBytes());
    // return Map.of("Authorization", "Basic " + encoded);
  }
}
