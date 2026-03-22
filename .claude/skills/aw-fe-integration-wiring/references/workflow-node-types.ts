// Template: Workflow Node Types
// Reference: src/data/workspace/workflow/types/workflow-node/okta.ts
// Defines how action nodes appear in the workflow builder

import { AutomatableModelAction } from '../base';

// Import action interfaces from data/actions/types
import {
  {Service}CreateIncidentAction,
  {Service}UpdateIncidentAction,
} from '../../../../actions/types';

// One interface per action — extends action type + AutomatableModelAction
export interface WorkflowNode{Service}CreateIncident
  extends {Service}CreateIncidentAction,
    AutomatableModelAction {
  type: '{APP_ENUM}_CREATE_INCIDENT';
}

export interface WorkflowNode{Service}UpdateIncident
  extends {Service}UpdateIncidentAction,
    AutomatableModelAction {
  type: '{APP_ENUM}_UPDATE_INCIDENT';
}

// Union type for all workflow nodes for this integration
export type WorkflowNode{Service}Action =
  | WorkflowNode{Service}CreateIncident
  | WorkflowNode{Service}UpdateIncident;
