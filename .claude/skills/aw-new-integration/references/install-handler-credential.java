// Template: Credential-Based Install Handler (API_KEY / BASIC_AUTH)
// Reference: OktaHandler.java, JamfHandler.java, KandjiHandler.java
// Purpose: Validates credentials by making a test API call (ping)
// Register in: CredBasedAuthHandlerFactory.java switch statement

package com.atomicwork.thirdpartyappintegration.core.client.handler.basic.impl;

import static com.atomicwork.thirdpartyappintegration.core.constant.ResponseErrorCode.DEPENDENT_SERVICE_FAILURE;
import static com.atomicwork.thirdpartyappintegration.core.constant.ResponseErrorCode.INVALID_INPUT;

import com.atomicwork.thirdpartyappintegration.core.client.ClientProviderFactory;
import com.atomicwork.thirdpartyappintegration.core.client.config.ClientConfigConverter;
import com.atomicwork.thirdpartyappintegration.core.client.config.{Service}ClientConfig;
import com.atomicwork.thirdpartyappintegration.core.client.handler.basic.ICredBasedAuthHandler;
import com.atomicwork.thirdpartyappintegration.core.constant.ResponseErrorCode;
import com.atomicwork.thirdpartyappintegration.core.exception.BaseException;
import com.atomicwork.thirdpartyappintegration.core.exception.IgnorableBaseException;
import com.atomicwork.thirdpartyappintegration.core.model.entity.enums.Apps;
import com.atomicwork.thirdpartyappintegration.core.model.pojo.AppMarketPlaceTrimmedInfo;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class {Service}Handler implements ICredBasedAuthHandler<{Service}ClientConfig> {

  private final ClientProviderFactory clientProviderFactory;
  private final ClientConfigConverter clientConfigConverter;

  public {Service}Handler(
      ClientProviderFactory clientProviderFactory, ClientConfigConverter clientConfigConverter) {
    this.clientProviderFactory = clientProviderFactory;
    this.clientConfigConverter = clientConfigConverter;
  }

  @Override
  public void ping(Map<String, Object> config, AppMarketPlaceTrimmedInfo trimmedAppInfo) {
    try {
      {Service}ClientConfig clientConfig =
          ({Service}ClientConfig) clientConfigConverter.convert(config, trimmedAppInfo);

      // Get the client and make a lightweight test API call
      // Choose the simplest read-only endpoint (e.g., list users with limit=1)
      var client = clientProviderFactory.get(Apps.{SERVICE_ENUM}).get(clientConfig);
      // TODO: Make a test API call to validate credentials
      // Example: client.listSomething(limit=1)

    } catch (Exception ex) {
      // For 4xx client-side errors → invalid credentials
      throw new IgnorableBaseException(
          HttpStatus.BAD_REQUEST,
          ResponseErrorCode.INVALID_INPUT,
          "Invalid {ServiceName} credentials. Please verify your API key/token and instance URL.");
    }
  }
}
