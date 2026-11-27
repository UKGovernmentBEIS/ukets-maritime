import { inject, Service } from '@angular/core';

import { map, Observable, tap } from 'rxjs';

import { UIConfigurationService } from '@mrtm/api';

import { selectConfigProperty, selectGtmContainerId, selectIsFeatureEnabled } from './config.selectors';
import { ConfigPropertiesName, ConfigState, FeatureName } from './config.state';
import { ConfigStore } from './config.store';

@Service()
export class ConfigService {
  private readonly store = inject(ConfigStore);
  private readonly configurationService = inject(UIConfigurationService);

  initConfigState(): Observable<ConfigState> {
    return this.configurationService.getUIFlags().pipe(
      tap((props) => this.store.setState({ ...props } as ConfigState)),
      map(() => this.store.state),
    );
  }

  isFeatureEnabled(feature: FeatureName): Observable<boolean> {
    return this.store.rxSelect(selectIsFeatureEnabled(feature));
  }

  getConfigProperty(property: ConfigPropertiesName): Observable<string> {
    return this.store.rxSelect(selectConfigProperty(property));
  }

  getGtmContainerId(): Observable<string> {
    return this.store.rxSelect(selectGtmContainerId);
  }
}
