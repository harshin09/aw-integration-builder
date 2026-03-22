// Template: WE Actions Test
// Reference: DocuSignActionsTest.java
// Tests each action: success + ApiException cases
// Uses JsonToExecutionContextConverter for test data

package com.atomicwork.workflowengine.actions.{service};

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.atomicwork.thirdpartyappintegration.client.{service}.ApiException;
import com.atomicwork.thirdpartyappintegration.client.{service}.api.{Resource}Api;
import com.atomicwork.thirdpartyappintegration.client.{service}.model.*;
import com.atomicwork.workflowengine.actions.test.utils.JsonToExecutionContextConverter;
import com.atomicwork.workflowengine.constants.Datatype;
import com.atomicwork.workflowengine.helpers.FieldHandlerServiceV2;
import com.atomicwork.workflowengine.pojos.ExecutionContext;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class {Service}ActionsTest {

  @Mock private {Resource}Api {resource}Api;
  @Mock private FieldHandlerServiceV2 fieldHandlerServiceV2;

  private {Service}Actions {service}Actions;

  @BeforeEach
  void setUp() {
    {service}Actions = new {Service}Actions({resource}Api, fieldHandlerServiceV2);
  }

  @Test
  void test{ActionName}_Success() throws IOException, ApiException {
    // JSON must use same field names as Actions class FIELD_* constants
    String jsonPayload = """
        {
          "automationId": "automation-123",
          "executionId": "execution-123",
          "currentActivityDefId": "activity-123",
          "tenantId": 1,
          "entityId": 2,
          "integrationId": 3,
          "app": "{service}",
          "appActionInputs": {
            "field_name": "field_value"
          }
        }""";

    ExecutionContext executionContext = JsonToExecutionContextConverter.fromJson(jsonPayload);

    // Mock field extraction
    when(fieldHandlerServiceV2.getFieldFromInputParams(
            any(), eq("field_name"), eq(Datatype.STRING)))
        .thenReturn("field_value");

    // Mock TPS API response
    {ResponseType} expectedResponse = new {ResponseType}();
    when({resource}Api.{apiMethod}(eq(1L), eq(3L), ...))
        .thenReturn(expectedResponse);

    // Execute
    {ResponseType} response = {service}Actions.{service}{ActionName}(executionContext);

    // Verify
    assertNotNull(response);
    verify({resource}Api, times(1)).{apiMethod}(eq(1L), eq(3L), ...);
  }

  @Test
  void test{ActionName}_ApiException() throws IOException, ApiException {
    // Same JSON payload setup...
    // Mock API to throw ApiException
    // Verify assertThrows(ApiException.class, ...)
  }
}
