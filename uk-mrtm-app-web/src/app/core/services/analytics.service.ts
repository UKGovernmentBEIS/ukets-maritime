import { DOCUMENT, inject, Service } from '@angular/core';

import { ConfigStore } from '@netz/common/config';

@Service()
export class AnalyticsService {
  private readonly configStore = inject(ConfigStore);
  private readonly document = inject(DOCUMENT);
  private currentScript: HTMLScriptElement;

  enableGoogleTagManager() {
    const gtmContainerId = this.configStore.state?.analytics?.gtmContainerId;
    if (!gtmContainerId) {
      console.warn('No google tag manager container id found. Environment will not log google analytics.');
      return;
    }

    if (this.currentScript) {
      console.warn('GTM script already loaded in DOM - Aborting...');
    }

    console.log('Logging to Google Analytics - [GTM Container ID]:', gtmContainerId);

    (window as any).dataLayer = (window as any).dataLayer || [];
    (window as any).dataLayer.push({
      'gtm.start': new Date().getTime(),
      event: 'gtm.js',
    });

    const gtmScript = this.document.createElement('script');
    gtmScript.async = true;
    gtmScript.src = `https://www.googletagmanager.com/gtm.js?id=${gtmContainerId}`;
    const firstHeadChild = this.document.head.childNodes[0];
    this.document.head.insertBefore(gtmScript, firstHeadChild);
    this.currentScript = gtmScript;
  }

  removeGoogleTagManager() {
    this.document.head.removeChild(this.currentScript);
    delete (window as any).dataLayer;
    this.currentScript = null;
  }
}
