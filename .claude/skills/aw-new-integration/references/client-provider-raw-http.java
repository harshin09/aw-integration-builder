// Template: ClientProvider when no Java SDK — uses raw HTTP
// Reference: ZoomClientProvider.java
// Also requires creating I{Service}HttpClient interface and {Service}HttpClientImpl

package com.atomicwork.thirdpartyappintegration.core.client.impl;

import com.atomicwork.thirdpartyappintegration.core.client.IClientProvider;
import com.atomicwork.thirdpartyappintegration.core.client.config.{Service}ClientConfig;
import com.atomicwork.thirdpartyappintegration.core.client.serviceclient.I{Service}HttpClient;
import com.atomicwork.thirdpartyappintegration.core.client.serviceclient.impl.{Service}HttpClientImpl;
import com.atomicwork.thirdpartyappintegration.core.client.webhook.IHttpClient;
import com.atomicwork.thirdpartyappintegration.core.misc.ObjectMapperWrapper;
import org.glassfish.jersey.client.ClientConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class {Service}ClientProvider implements IClientProvider<I{Service}HttpClient, {Service}ClientConfig> {

  private final IHttpClient httpClient;
  private final ObjectMapperWrapper objectMapperWrapper;
  private final ClientConfig clientConfigWithProxy;

  public {Service}ClientProvider(
      @Qualifier("clientConfigWithProxy") ClientConfig clientConfigWithProxy,
      @Qualifier("okHttpClientImpl") IHttpClient httpClient,
      ObjectMapperWrapper objectMapperWrapper) {
    this.clientConfigWithProxy = clientConfigWithProxy;
    this.httpClient = httpClient;
    this.objectMapperWrapper = objectMapperWrapper;
  }

  @Override
  public I{Service}HttpClient get({Service}ClientConfig config) {
    return new {Service}HttpClientImpl(config, httpClient, clientConfigWithProxy, objectMapperWrapper);
  }
}
