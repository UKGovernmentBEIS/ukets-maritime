import { ChangeDetectionStrategy, Component, DestroyRef, inject } from '@angular/core';

import { PanelComponent } from '@netz/govuk-components';

import { ServiceFeedbackLinkService } from '@shared/services';

@Component({
  selector: 'mrtm-feedback-sent',
  imports: [PanelComponent],
  standalone: true,
  templateUrl: './feedback-sent.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FeedbackSentComponent {
  constructor() {
    inject(ServiceFeedbackLinkService).hideUntilDestroyed(inject(DestroyRef));
  }
}
