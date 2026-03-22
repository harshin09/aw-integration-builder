-- Template: App entity migration for API_KEY
-- Reference: existing API_KEY integrations (Okta, Kandji)
-- fields array defines what the user fills in during install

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
                "name": "token",
                "type": "string",
                "label": "API Key",
                "required": true,
                "description": "Enter your {ServiceName} API key"
            },
            {
                "name": "base_url",
                "type": "string",
                "label": "Base URL",
                "required": true,
                "description": "Enter your {ServiceName} instance URL (e.g., https://your-domain.example.com)"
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
    1
);
