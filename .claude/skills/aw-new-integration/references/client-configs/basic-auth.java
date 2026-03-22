// Template: BASIC_AUTH ClientConfig
// Reference: OracleHCMClientConfig.java
// Key: Uses @Data @Builder, does NOT extend InstallBaseClientConfig

package com.atomicwork.thirdpartyappintegration.core.client.config;

import com.atomicwork.thirdpartyappintegration.dto.management.BasicAuthConfig;
import com.atomicwork.thirdpartyappintegration.dto.management.IAuthConfig;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class {Service}ClientConfig implements IClientConfig {

  @JsonProperty("username")
  private String username;

  @JsonProperty("password")
  private String password;

  @JsonProperty("endpoint")
  private String endpoint;

  @Override
  public IAuthConfig getAuthConfig() {
    return BasicAuthConfig.builder().username(this.username).password(this.password).build();
  }
}
