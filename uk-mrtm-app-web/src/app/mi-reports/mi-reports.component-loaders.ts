import { inject } from '@angular/core';
import { Route } from '@angular/router';

import { ConfigStore, selectConfigProperty } from '@netz/common/config';

export const loadMiReportMainComponent: Route['loadComponent'] = async () => {
  const configStore = inject(ConfigStore);
  const useLegacyMiReportsPage = configStore.select(selectConfigProperty('useLegacyMiReportsPage'))() === `true`;

  if (useLegacyMiReportsPage) {
    return (await import('@mi-reports/mi-reports.component')).MiReportsComponent;
  }

  return (await import('@mi-reports/mi-reports-container')).MiReportsContainerComponent;
};
