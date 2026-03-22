// Template: Settings App Page
// Reference: src/app/(app)/settings/apps/DOCUSIGN/page.tsx
// Route: /settings/apps/{APP_ENUM}

import { IsFeatureEnabled } from 'components/atoms/feature-flags';
import { IsAllowedPermission } from 'components/atoms/permission-gate';
import { SettingsMarketplaceApp{Service}Module } from 'components/modules/settings/apps/{service}';

const {Service}SettingsPage = () => (
  <IsFeatureEnabled feature="{APP_ENUM}_FEATURE">
    <IsAllowedPermission permission="MANAGE_APP_STORE">
      <SettingsMarketplaceApp{Service}Module />
    </IsAllowedPermission>
  </IsFeatureEnabled>
);

export default {Service}SettingsPage;
