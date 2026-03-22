-- Template: Action migration for app_action_entity
-- Reference: V89_1765910394__add_zoom_actions.sql
-- Replace all {placeholders} with values from the research doc

INSERT INTO app_action_entity (
    id,
    created_at,
    updated_at,
    app_id,
    action,
    meta,
    request_form,
    response_form,
    nango_action_identifier,
    action_field_filter_settings,
    module,
    action_function_name,
    deleted
) VALUES (
    (SELECT COALESCE(MAX(id), 0) + 1 FROM app_action_entity),
    now(),
    now(),
    (SELECT id FROM app_marketplace_entity WHERE apps = {apps_enum_int_value}),
    {action_enum_int_value},
    '{"description": "{clear description of what this action does}", "display_name": "{Action Display Name}"}',
    -- requestForm: JSON array of input fields (see request-form-field-rules.md)
    '[
      {
        "type": "DROPDOWN",
        "default": true,
        "display_name": "{Field Display Name}",
        "reference_key": "{snake_case_param_name}",
        "can_edit": true,
        "required_field": {true/false from API docs},
        "hint": "{clear description for workflow builder users}",
        "hint_html": "{same as hint}",
        "order": 1,
        "placeholder": "{helpful placeholder text}",
        "data_type": "{STRING/INTEGER/BOOLEAN}",
        "regex_to_apply": null,
        "parent_reference_key": null,
        "advanced_settings": {
          "is_sensitive": false
        },
        "additional_input_params": [
          {
            "input_type": "OPTION_BASED",
            "display_name": "Select from list",
            "options_uri": "/api/integrations/{service}/{resource}?integration_id=${integration_id}"
          },
          {
            "input_type": "STANDARD_BASED",
            "display_name": "Insert data",
            "options_uri": "/api/workspaces/${workspace_id}/request-automations/${type}/placeholders?context=PLACEHOLDER_OPTIONS"
          }
        ],
        "default_selection": null
      }
    ]',
    -- responseForm: JSON array of output fields (what the action returns)
    -- These become available as variables in subsequent workflow steps
    '[
      {
        "type": "SHORT_TEXT",
        "display_name": "{Output Field Name}",
        "reference_key": "{snake_case_output_name}",
        "data_type": "{STRING/INTEGER/BOOLEAN}",
        "order": 1
      }
    ]',
    NULL,
    '{}',
    1,
    '{actionFunctionName}',
    false
);
