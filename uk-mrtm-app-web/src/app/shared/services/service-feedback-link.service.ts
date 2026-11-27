import { computed, DestroyRef, inject, Service, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { BusinessError, BusinessErrorService } from '@netz/common/error';

/**
 * Business error raised by a request feedback workflow. While it is displayed,
 * the standard service feedback link is hidden as well.
 */
export class RequestFeedbackBusinessError extends BusinessError {}

/**
 * Controls the visibility of the standard service feedback link in the phase banner,
 * which is hidden while a request feedback workflow is in progress.
 */
@Service()
export class ServiceFeedbackLinkService {
  private readonly businessErrorService = inject(BusinessErrorService);

  private readonly hideRequests = signal(0);
  private readonly businessError = toSignal(this.businessErrorService.error$);
  readonly isVisible = computed(
    () => this.hideRequests() === 0 && !(this.businessError() instanceof RequestFeedbackBusinessError),
  );

  hideUntilDestroyed(destroyRef: DestroyRef): void {
    this.hideRequests.update((count) => count + 1);
    destroyRef.onDestroy(() => this.hideRequests.update((count) => count - 1));
  }
}
