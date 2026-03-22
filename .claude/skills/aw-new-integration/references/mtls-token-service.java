// Template: MTLS Token Service
// Reference: ADPTokenService.java
// Purpose: Acquires OAuth tokens using mutual TLS (client certificates)
// Only needed for MTLS auth type

package com.atomicwork.thirdpartyappintegration.core.service.integrations.{service};

import com.atomicwork.thirdpartyappintegration.core.client.config.{Service}ClientConfig;
import com.atomicwork.thirdpartyappintegration.core.exception.DependentServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class {Service}TokenService {

  private final {Service}SSLContextBuilder sslContextBuilder;

  public {Service}TokenService({Service}SSLContextBuilder sslContextBuilder) {
    this.sslContextBuilder = sslContextBuilder;
  }

  /**
   * Acquires an OAuth access token using MTLS client certificate authentication.
   *
   * Flow:
   * 1. Build SSLContext from client cert + private key
   * 2. Create HTTPS client with the SSLContext
   * 3. POST to token endpoint with grant_type=client_credentials
   * 4. Parse response for access_token and expires_in
   * 5. Cache token in config with expiry timestamp
   */
  public {Service}ClientConfig acquireToken({Service}ClientConfig config) {
    try {
      // Build SSL context from certificates
      javax.net.ssl.SSLContext sslContext = sslContextBuilder.buildSSLContext(config);

      // Create HTTPS client with MTLS
      // Use the SSLContext to make POST to config.getTokenUrl()
      // Body: grant_type=client_credentials&client_id=X&client_secret=Y
      // Content-Type: application/x-www-form-urlencoded

      // Parse response: { "access_token": "...", "expires_in": 3600 }
      // Set config.setAccessToken(token)
      // Set config.setExpiresAt(System.currentTimeMillis()/1000 + expiresIn)

      return config;
    } catch (Exception e) {
      log.error("Failed to acquire token for {ServiceName}: {}", e.getMessage(), e);
      throw new DependentServiceException("Token acquisition failed: " + e.getMessage());
    }
  }

  /**
   * Tests connectivity to the service using MTLS.
   * Makes a simple GET request to verify certificates are valid.
   */
  public void testConnection({Service}ClientConfig config) {
    try {
      javax.net.ssl.SSLContext sslContext = sslContextBuilder.buildSSLContext(config);
      // Make GET request to a lightweight endpoint
      // 4xx responses are acceptable (endpoint exists, auth works)
      // 5xx responses indicate service error
    } catch (Exception e) {
      log.error("Connection test failed for {ServiceName}: {}", e.getMessage(), e);
      throw new DependentServiceException("Connection test failed: " + e.getMessage());
    }
  }
}
