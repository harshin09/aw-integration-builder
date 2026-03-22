// Template: ClientProvider when a Java SDK exists
// Reference: GithubClientProvider.java
// The SDK client class replaces the raw HTTP client

package com.atomicwork.thirdpartyappintegration.core.client.impl;

import com.atomicwork.thirdpartyappintegration.core.client.IClientProvider;
import com.atomicwork.thirdpartyappintegration.core.client.config.{Service}ClientConfig;
import org.springframework.stereotype.Component;

@Component
public class {Service}ClientProvider implements IClientProvider<{SdkClientClass}, {Service}ClientConfig> {

  // Inject any dependencies needed to create the SDK client (if any)

  @Override
  public {SdkClientClass} get({Service}ClientConfig config) {
    // Create and return SDK client using config credentials
    // Adapt this to the specific SDK's builder/factory pattern
  }
}
