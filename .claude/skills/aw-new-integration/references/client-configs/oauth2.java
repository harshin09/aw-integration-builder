// Template: OAuth2 / FORM_BASED_OAUTH2 ClientConfig
// Reference: LinearClientConfig.java, ZoomClientConfig.java
// Key: Extends InstallBaseClientConfig, uses @SuperBuilder

package com.atomicwork.thirdpartyappintegration.core.client.config;

import com.atomicwork.thirdpartyappintegration.dto.management.IAuthConfig;
import com.atomicwork.thirdpartyappintegration.dto.management.OAuth2Config;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class {Service}ClientConfig extends InstallBaseClientConfig implements IClientConfig {

  @JsonProperty("access_token")
  String accessToken;

  @JsonProperty("token_type")
  String tokenType;

  @JsonProperty("refresh_token")
  String refreshToken;

  @JsonProperty("expires_at")
  Long expiresAt;

  @Override
  public IAuthConfig getAuthConfig() {
    return OAuth2Config.builder().accessToken(this.accessToken).expiresAt(this.expiresAt).build();
  }
}
