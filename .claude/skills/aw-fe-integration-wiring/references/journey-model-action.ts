// Template: Journey Model Action Types
// Reference: src/data/journey/types/journey-model-action/okta.ts
// Extends action interface + AutomatableModelAction

import {
  {Service}CreateIncidentAction,
  {Service}UpdateIncidentAction,
} from '../../../actions/types';
import { AutomatableModelAction, JourneyModelActionType } from './base';

export interface JourneyModel{Service}CreateIncidentAction
  extends {Service}CreateIncidentAction,
    AutomatableModelAction {
  type: JourneyModelActionType.{Service}CreateIncident;
}

export interface JourneyModel{Service}UpdateIncidentAction
  extends {Service}UpdateIncidentAction,
    AutomatableModelAction {
  type: JourneyModelActionType.{Service}UpdateIncident;
}

export type JourneyModel{Service}Action =
  | JourneyModel{Service}CreateIncidentAction
  | JourneyModel{Service}UpdateIncidentAction;

// Also add to:
// 1. JourneyModelActionType enum in base.ts
// 2. Union type export in index.ts
