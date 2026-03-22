// Template: WE ThirdParty Client Config
// Reference: DocuSignThirdpartyClientConfig.java, ZoomThirdpartyClientConfig.java
// Creates Spring beans for TPS OpenAPI-generated API clients

package com.atomicwork.automations.configurations;

import com.atomicwork.awloggingutils.interceptors.JerseyRequestTracingInterceptor;
import com.atomicwork.thirdpartyappintegration.client.{service}.api.{Resource}Api;
import com.atomicwork.workflowengine.configurations.ConfigProperties;
import com.atomicwork.workflowengine.outboundTracker.interceptor.nativeIntegration.JerseyExecutionTracingInterceptor;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.apache.connector.ApacheConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class {Service}ThirdpartyClientConfig {

  private final ConfigProperties configProp;

  public {Service}ThirdpartyClientConfig(ConfigProperties configProp) {
    this.configProp = configProp;
  }

  @Bean
  public {Resource}Api get{Resource}Api() {
    {Resource}Api api = new {Resource}Api();
    String url = configProp.getConfigValue("tps.host");
    String finalUrl = String.format("%s/{service}", url);

    ClientConfig clientConfig = new ClientConfig();
    clientConfig.connectorProvider(new ApacheConnectorProvider());

    Client client = ClientBuilder.newClient(clientConfig);
    client.register(JerseyRequestTracingInterceptor.class);
    client.register(JerseyExecutionTracingInterceptor.class);

    api.getApiClient().setHttpClient(client);
    api.getApiClient().setBasePath(finalUrl);
    return api;
  }
}
