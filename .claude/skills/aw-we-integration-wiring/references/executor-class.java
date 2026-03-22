// Template: WE Action Executor
// Reference: DocuSignActionExecutor.java, ZoomActionExecutor.java
// Bridges Flowable BPMN DelegateExecution to Actions class

package com.atomicwork.automations.delegates;

import com.atomicwork.automations.utils.ExecutionContextTransformer;
import com.atomicwork.automations.utils.FlowableHelper;
import com.atomicwork.thirdpartyappintegration.client.{service}.ApiException;
import com.atomicwork.thirdpartyappintegration.client.{service}.model.{ResponseType};
import com.atomicwork.workflowengine.actions.{service}.{Service}Actions;
import com.atomicwork.workflowengine.pojos.ExecutionContext;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Service;

// Bean name must match the Spring EL expression in ActionHelperV2
@Service("{service}ActionExecutor")
@Slf4j
@AllArgsConstructor
public class {Service}ActionExecutor {
  private final ExecutionContextTransformer executionContextTransformer;
  private final FlowableHelper flowableHelper;
  private final {Service}Actions {service}Actions;

  public void execute{ActionName}(DelegateExecution execution) throws ApiException {
    ExecutionContext context = executionContextTransformer.getExecutionContext(execution);
    log.info(
        "{Action} was started for workflow {} action {} tenant {}",
        context.getAutomationId(),
        execution.getCurrentActivityId(),
        context.getTenantId());

    try {
      {ResponseType} response = {service}Actions.{service}{ActionName}(context);
      flowableHelper.storeOutputWithOriginalResponse(execution, response);
      log.info(
          "{Action} task was successful for action {} tenant {}",
          context.getCurrentActivityDefId(),
          context.getTenantId());
    } catch (ApiException e) {
      log.error("Error executing {actionName}", e);
      throw e;
    }
  }
}
