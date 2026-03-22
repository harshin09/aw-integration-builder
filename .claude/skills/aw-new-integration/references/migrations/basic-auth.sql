-- Template: App entity migration for BASIC_AUTH
-- Reference: existing BASIC_AUTH integrations (OracleHCM, Workday)

INSERT INTO app_marketplace_entity (
    id,
    created_at,
    updated_at,
    apps,
    meta,
    is_install_req,
    category,
    provider,
    is_internal_app,
    app_group,
    are_multiple_integrations_allowed,
    auth_type
) VALUES (
    (SELECT COALESCE(MAX(id), 0) + 1 FROM app_marketplace_entity),
    NOW(),
    NOW(),
    {apps_enum_int_value},
    '{
        "icon": "/images/{service}.svg",
        "fields": [
            {
                "name": "username",
                "type": "string",
                "label": "Username",
                "required": true,
                "description": "Enter your {ServiceName} username"
            },
            {
                "name": "password",
                "type": "password",
                "label": "Password",
                "required": true,
                "description": "Enter your {ServiceName} password"
            },
            {
                "name": "endpoint",
                "type": "string",
                "label": "Endpoint URL",
                "required": true,
                "description": "Enter your {ServiceName} API endpoint (e.g., https://your-instance.example.com)"
            }
        ],
        "category": "{category}",
        "keywords": "{comma-separated keywords}",
        "description": "{description}",
        "display_name": "{ServiceName}"
    }',
    true,
    {category_int},
    1,
    false,
    {app_group_int},
    false,
    2
);
