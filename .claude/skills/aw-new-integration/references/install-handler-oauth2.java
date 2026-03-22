// Template: OAuth2 Install Handler
// Reference: ZoomHandler.java, LinearHandler.java, WorkdayHandler.java
// Purpose: Handles OAuth authorization URL generation, token exchange, and token refresh
// Register in: AppInstallHandlerFactory.java switch statement

package com.atomicwork.thirdpartyappintegration.core.client.handler.install.impl;

import com.atomicwork.thirdpartyappintegration.core.client.config.{Service}ClientConfig;
import com.atomicwork.thirdpartyappintegration.core.client.handler.install.IAppInstallHandler;
import com.atomicwork.thirdpartyappintegration.core.client.webhook.IHttpClient;
import com.atomicwork.thirdpartyappintegration.core.exception.DependentServiceException;
import com.atomicwork.thirdpartyappintegration.core.exception.InvalidConfigException;
import com.atomicwork.thirdpartyappintegration.core.misc.ObjectMapperWrapper;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizAppInstallSettingsRequest;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizAppInstallSettingsResponse;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizAppInstallValidateRequest;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizWebhookContext;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizWebhookFormEncodedBody;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizWebhookRequestType;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.BizWebhookResponse;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class {Service}Handler implements IAppInstallHandler<{Service}ClientConfig> {

  // OAuth URLs from research doc
  private static final String OAUTH_TOKEN_URL = "{tokenUrl from research doc}";
  private static final String OAUTH_AUTHORIZATION_URL = "{authorizationUrl from research doc}";

  // Scopes from research doc
  private static final Set<String> scopes = Set.of({scopes from research doc});

  @Value("${apps.{service}.clientId}")
  private String clientId;

  @Value("${apps.{service}.clientSecret}")
  private String clientSecret;

  private final ObjectMapperWrapper objectMapperWrapper;
  private final IHttpClient httpClient;

  // Build auth headers for token endpoint
  // Most OAuth2 services use Basic auth (clientId:clientSecret base64 encoded)
  private Map<String, Object> getBasicAuthHeaders() {
    String credentials = clientId + ":" + clientSecret;
    String encodedCredentials =
        java.util.Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    return Map.of(
        "Content-Type", "application/x-www-form-urlencoded",
        "Authorization", "Basic " + encodedCredentials);
  }

  @Override
  public BizAppInstallSettingsResponse installAppSettings(
      BizAppInstallSettingsRequest request) throws Exception {
    // Build OAuth authorization URL with scopes, redirect URI, state
    String scopeString = String.join(" ", scopes);
    String url = String.format(
        "%s?client_id=%s&response_type=%s&redirect_uri=%s&state=%s&scope=%s",
        OAUTH_AUTHORIZATION_URL,
        URLEncoder.encode(clientId, StandardCharsets.UTF_8),
        URLEncoder.encode("code", StandardCharsets.UTF_8),
        URLEncoder.encode(request.getRedirectUrl(), StandardCharsets.UTF_8),
        URLEncoder.encode(request.getState(), StandardCharsets.UTF_8),
        URLEncoder.encode(scopeString, StandardCharsets.UTF_8));
    return new BizAppInstallSettingsResponse(url);
  }

  @Override
  public {Service}ClientConfig getToken(BizAppInstallValidateRequest request) throws Exception {
    // Exchange authorization code for access token
    // Adapt the token request body to match the service's expected format
    // Reference: ZoomHandler.getToken() for the exact pattern
  }

  @Override
  public {Service}ClientConfig refreshToken({Service}ClientConfig clientConfig) throws IOException {
    // Refresh expired access token using refresh_token
    // Reference: ZoomHandler.refreshToken() for the exact pattern
  }

  @Override
  public boolean isTokenExpired({Service}ClientConfig clientConfig) {
    Objects.requireNonNull(clientConfig, "clientConfig must not be null");
    // 5 minutes buffer before expiry
    return (clientConfig.getExpiresAt() - (System.currentTimeMillis() / 1000)) < 300;
  }

  @Override
  public String getIdentifier({Service}ClientConfig clientConfig) {
    // Return a unique identifier for this integration instance
    // Some services encode this in the JWT, others use account ID
    return clientConfig.getIdentifier();
  }

  @Override
  public boolean isCacheEnabled() {
    return true;
  }

  @Override
  public Long getExpiresAt({Service}ClientConfig clientConfig) {
    return clientConfig.getExpiresAt();
  }
}
