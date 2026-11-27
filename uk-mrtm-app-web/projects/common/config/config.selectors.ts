import { createSelector, StateSelector } from '@netz/common/store';

import { ConfigPropertiesName, ConfigState, FeatureName } from './config.state';

export const selectIsFeatureEnabled = (feature: FeatureName): StateSelector<ConfigState, boolean> =>
  createSelector((state) => state.features?.[feature]);

export const selectConfigProperty = (property: ConfigPropertiesName): StateSelector<ConfigState, string> =>
  createSelector((state) => state.properties?.[property]);

export const selectGtmContainerId: StateSelector<ConfigState, string> = createSelector(
  (state) => state.analytics?.gtmContainerId,
);
