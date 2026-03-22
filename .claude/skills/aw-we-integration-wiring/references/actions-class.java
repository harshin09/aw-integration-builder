// Template: WE Actions Class
// Reference: DocuSignActions.java, ZoomActions.java
// One method per TPS action, annotated with @RegisterFunction

package com.atomicwork.workflowengine.actions.{service};

import com.atomicwork.thirdpartyappintegration.client.{service}.ApiException;
import com.atomicwork.thirdpartyappintegration.client.{service}.api.{Resource}Api;
import com.atomicwork.thirdpartyappintegration.client.{service}.model.*;
import com.atomicwork.workflowengine.actions.common.RegisterFunction;
import com.atomicwork.workflowengine.constants.Datatype;
import com.atomicwork.workflowengine.helpers.FieldHandlerServiceV2;
import com.atomicwork.workflowengine.pojos.ExecutionContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class {Service}Actions {

  private final {Resource}Api {resource}Api;
  private final FieldHandlerServiceV2 fieldHandlerServiceV2;

  // Field name constants — must match requestForm reference_key values from TPS migrations
  private static final String FIELD_EXAMPLE = "example_field";

  @RegisterFunction(
      name = "{actionName}",
      description = "{action description}",
      app_name = "{APP_ENUM}")
  public {ResponseType} {service}{ActionName}(ExecutionContext context) throws ApiException {
    log.info("{Action description} was started for tenant {}", context.getTenantId());

    // Extract fields from workflow input
    String exampleField =
        fieldHandlerServiceV2.getFieldFromInputParams(
            context.getAppActionInputs(), FIELD_EXAMPLE, Datatype.STRING);

    try {
      long tenantId = context.getTenantId();
      Long integrationId = context.getIntegrationId();

      // Call TPS API — tenantId and integrationId map to X-Tenant-ID and X-Integration-ID headers
      {ResponseType} response = {resource}Api.{apiMethod}(tenantId, integrationId, ...);

      log.info("Successfully completed {actionName} for tenant {}", tenantId);
      return response;
    } catch (ApiException e) {
      log.error("Error executing {actionName}", e);
      throw e;
    } catch (Exception e) {
      log.error("Unexpected error executing {actionName}", e);
      throw new ApiException("Unexpected error: " + e.getMessage());
    }
  }
}
