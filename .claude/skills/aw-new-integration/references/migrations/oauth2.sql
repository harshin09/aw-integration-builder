-- Template: App entity migration for OAUTH2 / FORM_BASED_OAUTH2
-- Reference: V89_1765908001__add_zoom_entity.sql
-- Replace all {placeholders} with values from the research doc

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
        "fields": [],
        "category": "{category}",
        "keywords": "{comma-separated keywords}",
        "description": "{description}",
        "display_name": "{ServiceName}",
        "description_branded": "{description}.",
        "oauth": {
            "clientId": "apps.{service}.clientId",
            "clientSecret": "apps.{service}.clientSecret",
            "authorizationUrl": "{from research doc}",
            "tokenUrl": "{from research doc}",
            "scopes": "{space-separated scopes}",
            "grantType": "authorization_code",
            "requestBodyType": "{JSON or FORM_ENCODED}",
            "responseBodyType": "JSON",
            "supportsRefresh": {true or false},
            "tokenExpiryBufferSeconds": 300
        }
    }',
    true,
    {category_int},
    1,
    false,
    {app_group_int},
    false,
    {3 for OAUTH2, 4 for FORM_BASED_OAUTH2}
);
