// Template: Action Type Definitions
// Reference: src/data/actions/types/okta.ts
// One interface per action — fields match TPS requestForm reference_key values

// Example for an integration with createIncident and updateIncident actions:

export interface {Service}CreateIncidentAction {
  name: string;
  summary: string;
  severity_id: string;
  visibility: string;
}

export interface {Service}UpdateIncidentAction {
  incident_id: string;
  name: string;
  summary: string;
  severity_id: string;
}

// Notes:
// - Field names must match TPS migration requestForm reference_key values
// - Only define fields the frontend needs type-safe access to
// - Export from data/actions/types/index.ts
