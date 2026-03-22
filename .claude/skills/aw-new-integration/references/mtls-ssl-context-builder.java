// Template: MTLS SSL Context Builder
// Reference: ADPSSLContextBuilder.java
// Purpose: Builds Java SSLContext from PEM-encoded certificates and private keys
// Only needed for MTLS auth type

package com.atomicwork.thirdpartyappintegration.core.service.integrations.{service};

import com.atomicwork.thirdpartyappintegration.core.client.config.{Service}ClientConfig;
import com.atomicwork.thirdpartyappintegration.core.util.SSLKeyUtils;
import javax.net.ssl.SSLContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class {Service}SSLContextBuilder {

  private static final String TLS_VERSION = "TLSv1.2";
  private static final String CERTIFICATE_TYPE = "X.509";
  private static final String KEYSTORE_TYPE = "PKCS12";

  /**
   * Builds SSLContext for mutual TLS from PEM-encoded credentials.
   *
   * Steps:
   * 1. Parse PEM certificate → X509Certificate
   * 2. Parse PEM private key → PrivateKey (supports PKCS#8 and PKCS#1)
   * 3. Create KeyStore with client cert + private key
   * 4. Optionally create TrustStore with CA certificate
   * 5. Initialize SSLContext with KeyManager and TrustManager
   *
   * Uses SSLKeyUtils (shared utility in core/util/) for PEM parsing.
   */
  public SSLContext buildSSLContext({Service}ClientConfig config) {
    try {
      // Validate required fields
      if (config.getCertificate() == null || config.getPrivateKey() == null) {
        throw new IllegalArgumentException("Certificate and private key are required for MTLS");
      }

      // Parse certificate and private key from PEM format
      java.security.cert.Certificate cert = SSLKeyUtils.parseCertificate(config.getCertificate());
      java.security.PrivateKey privateKey = SSLKeyUtils.parsePrivateKey(config.getPrivateKey());

      // Create KeyStore with client cert + private key
      java.security.KeyStore keyStore = java.security.KeyStore.getInstance(KEYSTORE_TYPE);
      keyStore.load(null, null);
      keyStore.setKeyEntry("client", privateKey, new char[0],
          new java.security.cert.Certificate[]{cert});

      // Create KeyManager
      javax.net.ssl.KeyManagerFactory kmf =
          javax.net.ssl.KeyManagerFactory.getInstance(javax.net.ssl.KeyManagerFactory.getDefaultAlgorithm());
      kmf.init(keyStore, new char[0]);

      // Optionally create TrustStore with CA certificate
      javax.net.ssl.TrustManager[] trustManagers = null;
      if (config.getCaCertificate() != null && !config.getCaCertificate().isBlank()) {
        java.security.cert.Certificate caCert = SSLKeyUtils.parseCertificate(config.getCaCertificate());
        java.security.KeyStore trustStore = java.security.KeyStore.getInstance(KEYSTORE_TYPE);
        trustStore.load(null, null);
        trustStore.setCertificateEntry("ca", caCert);
        javax.net.ssl.TrustManagerFactory tmf =
            javax.net.ssl.TrustManagerFactory.getInstance(javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);
        trustManagers = tmf.getTrustManagers();
      }

      // Initialize SSLContext
      SSLContext sslContext = SSLContext.getInstance(TLS_VERSION);
      sslContext.init(kmf.getKeyManagers(), trustManagers, new java.security.SecureRandom());
      return sslContext;

    } catch (Exception e) {
      log.error("Failed to build SSL context for {ServiceName}: {}", e.getMessage(), e);
      throw new RuntimeException("SSL context build failed: " + e.getMessage(), e);
    }
  }
}
