// Template: MTLS ClientConfig
// Reference: ADPClientConfig.java
// Key: Uses @Data @Builder, includes certificate fields, returns MTLSAuthConfig

package com.atomicwork.thirdpartyappintegration.core.client.config;

import com.atomicwork.thirdpartyappintegration.dto.management.IAuthConfig;
import com.atomicwork.thirdpartyappintegration.dto.management.MTLSAuthConfig;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class {Service}ClientConfig implements IClientConfig {

  @JsonProperty("client_id")
  private String clientId;

  @JsonProperty("client_secret")
  private String clientSecret;

  @JsonProperty("certificate")
  private String certificate;

  @JsonProperty("private_key")
  private String privateKey;

  @JsonProperty("ca_certificate")
  private String caCertificate;

  @JsonProperty("token_url")
  private String tokenUrl;

  @JsonProperty("base_url")
  private String baseUrl;

  @JsonProperty("access_token")
  private String accessToken;

  @JsonProperty("expires_at")
  private Long expiresAt;

  @Override
  public IAuthConfig getAuthConfig() {
    return MTLSAuthConfig.builder()
        .accessToken(this.accessToken)
        .expiresAt(this.expiresAt)
        .baseUrl(this.baseUrl)
        .build();
  }
}
