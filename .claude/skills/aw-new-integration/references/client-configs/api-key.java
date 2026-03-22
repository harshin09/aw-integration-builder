// Template: API_KEY ClientConfig
// Reference: OktaClientConfig.java
// Key: Uses @Value @Builder (immutable), does NOT extend InstallBaseClientConfig

package com.atomicwork.thirdpartyappintegration.core.client.config;

import com.atomicwork.thirdpartyappintegration.dto.management.ApiKeyConfig;
import com.atomicwork.thirdpartyappintegration.dto.management.IAuthConfig;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class {Service}ClientConfig implements IClientConfig {

  @JsonProperty("token")
  String token;

  @JsonProperty("base_url")
  String baseUrl;

  @Override
  public IAuthConfig getAuthConfig() {
    return ApiKeyConfig.builder().apiKey(this.token).build();
  }
}
