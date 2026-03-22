// Template: Journey Delegate
// Reference: OktaAddUser.java, OktaDeactivateUser.java
// One class per action that needs to work in Journeys (CMMN)
// Different pattern from Automations — uses JourneyUtil, FlowableUtil, JobTaskMapService

package com.flowable.journeys.workflowDelegates.journeys;

import com.atomicwork.esd.dto.ActionConfig;
import com.atomicwork.thirdpartyappintegration.client.{service}.ApiException;
import com.atomicwork.thirdpartyappintegration.client.{service}.api.{Resource}Api;
import com.flowable.journeys.models.ErrorType;
import com.flowable.journeys.models.TaskStatus;
import com.flowable.journeys.models.WorkflowJob;
import com.flowable.journeys.services.JobTaskMapService;
import com.flowable.journeys.utils.FlowableUtil;
import com.flowable.journeys.utils.JourneyUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.cmmn.api.runtime.CaseInstance;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Bean name is used in CMMN process definitions to reference this delegate
@Service("{Service}{ActionName}")
@Slf4j
@AllArgsConstructor
public class {Service}{ActionName} {

  @Autowired private JourneyUtil journeyUtil;
  @Autowired private FlowableUtil flowableUtil;
  @Autowired private {Resource}Api {resource}Api;
  @Autowired private JobTaskMapService jobTaskMapService;

  public void execute(DelegateExecution execution) throws ApiException {
    String journeyConfigId = execution.getCurrentFlowElement().getDocumentation();
    String currentActivityDefId = execution.getCurrentFlowElement().getId();
    String tenantId = execution.getTenantId();
    log.info(
        "{Service} {actionName} was started for journey {} action {} tenant {}",
        journeyConfigId,
        execution.getCurrentActivityId(),
        tenantId);

    CaseInstance caseInstance = flowableUtil.getCaseInstance(execution, tenantId);
    Long entityId = journeyUtil.getEntityIdFromCase(caseInstance);
    WorkflowJob workflowJob =
        journeyUtil.getPojoFromCurrentTaskAndCase(execution, caseInstance, tenantId);
    jobTaskMapService.saveMap(workflowJob);
    ActionConfig actionConfig =
        journeyUtil.getHrsdAction(
            journeyConfigId, caseInstance.getId(), tenantId, currentActivityDefId, entityId);

    try {
      // Extract fields from actionConfig and call TPS API
      // Pattern varies per action — see Okta examples

      log.info(
          "{Service} {actionName} was successful for action {} tenant {}",
          currentActivityDefId,
          tenantId);
      jobTaskMapService.updateStatus(execution.getId(), TaskStatus.SUCCESS);
    } catch (ApiException e) {
      log.error("{Service} {actionName} failed: TPS Exception", e);
      jobTaskMapService.updateStatus(
          execution.getId(), TaskStatus.FAILED, e.getResponseBody(), ErrorType.EXTERNAL);
      throw e;
    } catch (Exception e) {
      log.error("{Service} {actionName} failed: unexpected error", e);
      jobTaskMapService.updateStatus(
          execution.getId(), TaskStatus.FAILED, e.getMessage(), ErrorType.SYSTEM);
      throw e;
    }
  }
}
