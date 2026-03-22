// Template: Flow Model Action Types
// Reference: src/data/template/types/flow-model-action/okta.ts
// Same pattern as journey types but with FlowModelActionType

import {
  {Service}CreateIncidentAction,
  {Service}UpdateIncidentAction,
} from '../../../actions/types';
import { AutomatableModelAction, FlowModelActionType } from './base';

export interface FlowModel{Service}CreateIncidentAction
  extends {Service}CreateIncidentAction,
    AutomatableModelAction {
  type: FlowModelActionType.{Service}CreateIncident;
}

export interface FlowModel{Service}UpdateIncidentAction
  extends {Service}UpdateIncidentAction,
    AutomatableModelAction {
  type: FlowModelActionType.{Service}UpdateIncident;
}

export type FlowModel{Service}Action =
  | FlowModel{Service}CreateIncidentAction
  | FlowModel{Service}UpdateIncidentAction;

// Also add to:
// 1. FlowModelActionType enum in base.ts
// 2. Union type export in index.ts
