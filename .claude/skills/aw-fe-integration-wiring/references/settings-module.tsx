// Template: Settings Module Component
// Reference: src/components/modules/settings/apps/docusign/module.tsx

'use client';

import { FormattedMessage } from 'react-intl';
import { AsyncSwitcher } from 'components/atoms/async-switcher';
import {
  AllowedMarketplaceApps,
  MarketplaceApp,
  useGetMarketplaceAppById,
} from 'data/integration';
import { Settings{Service}InstallationPage } from './installation';

export const SettingsMarketplaceApp{Service}Module = () => {
  const marketplaceAppDetailQuery = useGetMarketplaceAppById(
    AllowedMarketplaceApps.{Service},
  );

  return (
    <AsyncSwitcher
      {...marketplaceAppDetailQuery}
      components={{
        Empty: (
          <FormattedMessage
            defaultMessage="Integration not found"
            id="9JASwO"
          />
        ),
      }}
    >
      {(data) => {
        return (
          <Settings{Service}InstallationPage app={data as MarketplaceApp} />
        );
      }}
    </AsyncSwitcher>
  );
};
