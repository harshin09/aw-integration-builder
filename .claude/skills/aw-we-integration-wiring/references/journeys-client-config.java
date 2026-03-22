// Template: Journeys ThirdParty Client Config
// Reference: OktaThirdpartyClientConfig.java (in journeys module)
// Same beans as Automations config but in journeys' Spring context
// Journeys has its own ConfigProperties, not the automations one

package com.flowable.journeys.thirdpartyClients;

import com.atomicwork.thirdpartyappintegration.client.{service}.api.{Resource}Api;
import com.flowable.journeys.configurations.ConfigProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class {Service}ThirdpartyClientConfig {

  @Autowired ConfigProperties configProp;

  @Bean
  public {Resource}Api get{Service}{Resource}Api() {
    {Resource}Api api = new {Resource}Api();
    String url = configProp.getConfigValue("tps.host");
    String finalUrl = url + "/{service}";
    api.getApiClient().setBasePath(finalUrl);
    return api;
  }
}
