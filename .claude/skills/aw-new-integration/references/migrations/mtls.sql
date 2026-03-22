-- Template: App entity migration for MTLS
-- Reference: ADP integration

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
                "name": "client_id",
                "type": "string",
                "label": "Client ID",
                "required": true
            },
            {
                "name": "client_secret",
                "type": "password",
                "label": "Client Secret",
                "required": true
            },
            {
                "name": "certificate",
                "type": "textarea",
                "label": "Certificate (PEM)",
                "required": true,
                "description": "Paste your client certificate in PEM format"
            },
            {
                "name": "private_key",
                "type": "textarea",
                "label": "Private Key (PEM)",
                "required": true,
                "description": "Paste your private key in PEM format"
            },
            {
                "name": "ca_certificate",
                "type": "textarea",
                "label": "CA Certificate (PEM)",
                "required": true,
                "description": "Paste the CA certificate in PEM format"
            },
            {
                "name": "token_url",
                "type": "string",
                "label": "Token URL",
                "required": true
            },
            {
                "name": "base_url",
                "type": "string",
                "label": "API Base URL",
                "required": true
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
    5
);
