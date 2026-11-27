import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, OnInit } from '@angular/core';
import { ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { BehaviorSubject, takeUntil } from 'rxjs';

import { ServiceReviewFeedbackPayload, UsersService } from '@mrtm/api';

import { PageHeadingComponent } from '@netz/common/components';
import { PendingButtonDirective } from '@netz/common/directives';
import { DestroySubject } from '@netz/common/services';
import {
  ButtonDirective,
  ErrorSummaryComponent,
  GovukValidators,
  RadioComponent,
  RadioOptionComponent,
  TextareaComponent,
} from '@netz/govuk-components';

import { ServiceFeedbackLinkService } from '@shared/services';

type Rate = ServiceReviewFeedbackPayload['creatingAccountRate'];
type RateWithoutNotApplicable = Exclude<Rate, 'NOT_APPLICABLE_NOT_USED_YET'>;

@Component({
  selector: 'mrtm-feedback',
  imports: [
    PageHeadingComponent,
    ButtonDirective,
    ErrorSummaryComponent,
    RadioComponent,
    RadioOptionComponent,
    TextareaComponent,
    AsyncPipe,
    ReactiveFormsModule,
    PendingButtonDirective,
  ],
  standalone: true,
  templateUrl: './feedback.component.html',
  providers: [DestroySubject],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FeedbackComponent implements OnInit {
  private readonly fb = inject(UntypedFormBuilder);
  private readonly usersService = inject(UsersService);
  private readonly destroy$ = inject(DestroySubject);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  constructor() {
    inject(ServiceFeedbackLinkService).hideUntilDestroyed(inject(DestroyRef));
  }

  isErrorSummaryDisplayed$ = new BehaviorSubject<boolean>(false);

  feedbackForm: UntypedFormGroup = this.fb.group({
    userRegistrationRate: [
      null,
      { validators: GovukValidators.required('Select a rating for user registration'), updateOn: 'change' },
    ],
    userRegistrationRateReason: [{ value: null, disabled: true }],

    onlineGuidanceRate: [
      null,
      {
        validators: GovukValidators.required('Select a rating for online guidance and communication'),
        updateOn: 'change',
      },
    ],
    onlineGuidanceRateReason: [{ value: null, disabled: true }],

    creatingAccountRate: [
      null,
      {
        validators: GovukValidators.required('Select a rating for claiming an account'),
        updateOn: 'change',
      },
    ],
    creatingAccountRateReason: [{ value: null, disabled: true }],

    onBoardingRate: [
      null,
      {
        validators: GovukValidators.required('Select a rating for on-boarding, identity and security checks'),
        updateOn: 'change',
      },
    ],
    onBoardingRateReason: [{ value: null, disabled: true }],

    tasksRate: [
      null,
      {
        validators: GovukValidators.required('Select a rating for viewing, searching and responding to tasks'),
        updateOn: 'change',
      },
    ],
    tasksRateReason: [{ value: null, disabled: true }],

    satisfactionRate: [
      null,
      {
        validators: GovukValidators.required('Select a rating for overall experience with this service so far'),
        updateOn: 'change',
      },
    ],
    satisfactionRateReason: [{ value: null, disabled: true }],

    improvementSuggestion: [null],
  });

  rateOptions: Rate[] = [
    'VERY_SATISFIED',
    'SATISFIED',
    'NEITHER_SATISFIED_NOR_DISSATISFIED',
    'DISSATISFIED',
    'VERY_DISSATISFIED',
    'NOT_APPLICABLE_NOT_USED_YET',
  ];

  rateOptionsWithoutNotApplicable: RateWithoutNotApplicable[] = [
    'VERY_SATISFIED',
    'SATISFIED',
    'NEITHER_SATISFIED_NOR_DISSATISFIED',
    'DISSATISFIED',
    'VERY_DISSATISFIED',
  ];

  private rateOptionsLabels: Record<Rate, string> = {
    VERY_SATISFIED: 'Very satisfied',
    SATISFIED: 'Satisfied',
    NEITHER_SATISFIED_NOR_DISSATISFIED: 'Neither satisfied or dissatisfied',
    DISSATISFIED: 'Dissatisfied',
    VERY_DISSATISFIED: 'Very dissatisfied',
    NOT_APPLICABLE_NOT_USED_YET: 'Not applicable or not used yet',
  };

  ngOnInit(): void {
    this.feedbackForm
      .get('userRegistrationRate')
      .valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe(() => this.feedbackForm.get('userRegistrationRateReason').enable());

    this.feedbackForm
      .get('onlineGuidanceRate')
      .valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe(() => this.feedbackForm.get('onlineGuidanceRateReason').enable());

    this.feedbackForm
      .get('creatingAccountRate')
      .valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe(() => this.feedbackForm.get('creatingAccountRateReason').enable());

    this.feedbackForm
      .get('onBoardingRate')
      .valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe(() => this.feedbackForm.get('onBoardingRateReason').enable());

    this.feedbackForm
      .get('tasksRate')
      .valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe(() => this.feedbackForm.get('tasksRateReason').enable());

    this.feedbackForm
      .get('satisfactionRate')
      .valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe(() => this.feedbackForm.get('satisfactionRateReason').enable());
  }

  onSubmit() {
    if (this.feedbackForm.valid) {
      this.usersService
        .provideUserFeedback({
          payloadType: 'SERVICE_REVIEW_PAYLOAD',
          ...this.feedbackForm.value,
        } as ServiceReviewFeedbackPayload)
        .subscribe(() => this.router.navigate(['sent'], { relativeTo: this.route }));
    } else {
      this.isErrorSummaryDisplayed$.next(true);
    }
  }

  rateOptionLabel(option: Rate): string {
    return this.rateOptionsLabels[option];
  }
}
