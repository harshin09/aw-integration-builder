# Auth Type → Reference Integration Map

When researching a new integration, find a similar existing one to use as a code reference for downstream skills.

| Auth Type | Reference Integration | Key Files to Study |
|---|---|---|
| OAUTH2 | **Zoom** | `ZoomClientConfig.java`, `ZoomClientProvider.java`, `ZoomProxyImpl.java` |
| OAUTH2 (with SDK) | **GitHub** | `GithubClientConfig.java`, `GithubClientProvider.java`, `GithubProxyImpl.java` |
| FORM_BASED_OAUTH2 | **DocuSign** | `DocuSignClientConfig.java`, `DocuSignProxyImpl.java` |
| API_KEY | **Okta** | `OktaClientConfig.java`, `OktaProxyImpl.java` |
| API_KEY (with baseUrl) | **Kandji** | `KandjiClientConfig.java`, `KandjiProxyImpl.java` |
| BASIC_AUTH | **OracleHCM** | `OracleHCMClientConfig.java`, `OracleHCMProxyImpl.java` |
| BASIC_AUTH | **Workday** | `WorkdayClientConfig.java`, `WorkdayProxyImpl.java` |
| MTLS | **ADP** | `ADPClientConfig.java`, `ADPProxyImpl.java` |
