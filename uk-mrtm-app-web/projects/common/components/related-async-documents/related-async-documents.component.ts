import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  inject,
  input,
  Signal,
  signal,
  untracked,
} from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { UntypedFormGroup } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { catchError, combineLatest, of, Subject, switchMap, take, takeWhile, tap, timer } from 'rxjs';

import {
  DecisionNotification,
  DocumentPreviewService,
  RequestDetailsDTO,
  RequestTaskDTO,
  RequestTaskPreviewFileInfoDTO,
} from '@mrtm/api';

import { AuthStore, selectUserId } from '@netz/common/auth';
import { ConfigStore, selectConfigProperty } from '@netz/common/config';
import { GovukDatePipe } from '@netz/common/pipes';
import { requestTaskQuery, RequestTaskStore } from '@netz/common/store';
import { LinkDirective } from '@netz/govuk-components';

import { FeedbackBannerStore } from '../feedback-banner';
import { LoadingSpinnerComponent } from '../loading-spinner';
import { PreviewAsyncDocument } from './related-async-documents.providers';

type TaskPreviewFile = PreviewAsyncDocument & RequestTaskPreviewFileInfoDTO;

@Component({
  selector: 'netz-related-async-documents',
  imports: [LinkDirective, RouterLink, GovukDatePipe, LoadingSpinnerComponent],
  standalone: true,
  templateUrl: './related-async-documents.component.html',
  styleUrl: './related-async-documents.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RelatedAsyncDocumentsComponent {
  private readonly authStore: AuthStore = inject(AuthStore);
  private readonly documentPreviewService: DocumentPreviewService = inject(DocumentPreviewService);
  private readonly requestTaskStore: RequestTaskStore = inject(RequestTaskStore);
  private readonly notificationBannerStore = inject(FeedbackBannerStore);
  private readonly configStore = inject(ConfigStore);

  readonly fileDownloadPrePath = input<Array<string>>([]);
  readonly previewDocuments = input.required<PreviewAsyncDocument[]>();
  readonly taskId = input.required<RequestTaskDTO['id'] | RequestDetailsDTO['id']>();
  readonly decisionNotification = input<DecisionNotification>();

  /**
   * Set when polling runs out of attempts while a file is still IN_PROGRESS. Generation is queued on the
   * backend, so it may still finish later; the user can then check its status again on demand.
   */
  readonly generationTimedOut = signal(false);
  private readonly statePreviewFiles = this.requestTaskStore.select(requestTaskQuery.selectPreviewFiles);
  private readonly pollingInterval = this.configStore.select(selectConfigProperty('documentPreviewPollingInterval'));
  private readonly maxPollAttempts = this.configStore.select(selectConfigProperty('documentPreviewMaxPollAttempts'));
  private readonly refreshTrigger$ = new Subject();
  /**
   * If refreshTrigger$ === 1, it initiates a polling mechanism using a timer.
   * If refreshTrigger$ === 0, it propagates the error state without further processing.
   */
  readonly requestPayload = toSignal(
    combineLatest([toObservable(this.taskId), this.refreshTrigger$]).pipe(
      switchMap(([id, trigger]) => (trigger === 1 ? this.pollTaskItem(id as number) : of(null))),
    ),
  );
  readonly taskPreviewFiles: Signal<TaskPreviewFile[]> = computed(() => {
    const previewFiles = this.statePreviewFiles();

    return this.previewDocuments()
      ? this.previewDocuments().map((data) => ({ ...data, ...previewFiles?.[data.requestGeneratedFileType] }))
      : [];
  });
  private readonly hasInProgressFiles = computed(() => {
    const previewFiles = this.statePreviewFiles();
    return !!previewFiles && Object.values(previewFiles).some((file) => file?.status === 'IN_PROGRESS');
  });
  private readonly hasFailedFiles = computed(() => {
    const previewFiles = this.statePreviewFiles();
    return !!previewFiles && Object.values(previewFiles).some((file) => file?.status === 'FAILED');
  });
  private readonly formGroup: UntypedFormGroup = new UntypedFormGroup({});

  /**
   * Initializes document generation monitoring for the current task.
   *
   * Resumes polling when files are already in progress, such as after a page refresh,
   * and registers a reactive effect that updates business or request errors when
   * document generation fails or file-level failures are detected.
   */
  constructor() {
    if (this.hasInProgressFiles()) {
      this.refreshTrigger$.next(1);
    }

    effect(() => {
      const hasFailedFiles = this.hasFailedFiles();
      const docGenSuccessful = this.requestTaskStore.select(
        requestTaskQuery.selectFinalDocumentsGenerationSuccessful,
      )();

      if (docGenSuccessful === false) {
        untracked(() => this.setBusinessErrors());
      } else if (hasFailedFiles) {
        untracked(() => this.setRequestErrors());
      }
    });
  }

  /**
   * Processes the given preview document and triggers appropriate refresh events,
   * Mark the file as in progress so its spinner shows before the first response arrives
   */
  generatePreviewFile(previewDocument: PreviewAsyncDocument): void {
    this.clearFormErrors();
    const previousPreviewFiles = this.statePreviewFiles();
    this.requestTaskStore.setPreviewFiles({
      ...previousPreviewFiles,
      [previewDocument.requestGeneratedFileType]: {
        ...previousPreviewFiles?.[previewDocument.requestGeneratedFileType],
        status: 'IN_PROGRESS',
      },
    });

    this.processRequestTaskAction(previewDocument).subscribe((data) => {
      if (data) {
        this.refreshTrigger$.next(1);
      } else {
        this.requestTaskStore.setPreviewFiles(previousPreviewFiles);
        this.refreshTrigger$.next(0);
      }
    });
  }

  /**
   * Resumes polling after a timeout, starting with an immediate status check
   */
  refreshGenerationStatus(): void {
    this.generationTimedOut.set(false);
    this.refreshTrigger$.next(1);
  }

  /**
   * Initiates polling to fetch task item information by ID at a set interval until a specific condition is met.
   */
  private pollTaskItem(id: number) {
    let stillInProgress = false;

    return timer(0, Number(this.pollingInterval())).pipe(
      take(Number(this.maxPollAttempts())),
      switchMap(() =>
        this.documentPreviewService.getDocumentPreviewStatus(id as number).pipe(
          catchError(() => {
            this.setRequestErrors();
            return of(null);
          }),
        ),
      ),
      takeWhile((response) => {
        if (response) {
          this.clearFormErrors();
          this.requestTaskStore.setPreviewFiles(response?.previewFiles);
          this.requestTaskStore.setFinalDocumentsGenerationInProgress(response?.finalDocumentsGenerationInProgress);
          this.requestTaskStore.setFinalDocumentsGenerationSuccessful(response?.finalDocumentsGenerationSuccessful);

          stillInProgress = this.hasInProgressFiles();
          return stillInProgress;
        }
        stillInProgress = false;
        return false;
      }, true),
      tap({
        complete: () => {
          if (stillInProgress) {
            this.generationTimedOut.set(true);
          }
        },
      }),
    );
  }

  private processRequestTaskAction(previewDocument: PreviewAsyncDocument) {
    return this.documentPreviewService
      .triggerAsyncDocumentGeneration(Number(this.taskId()), {
        decisionNotification: {
          operators: this.decisionNotification()?.operators ?? [],
          externalContacts: this.decisionNotification()?.externalContacts ?? [],
          signatory: this.decisionNotification()?.signatory ?? this.authStore.select(selectUserId)(),
        },
        documentType: previewDocument.requestGeneratedFileType,
      })
      .pipe(
        catchError(() => {
          this.setRequestErrors();
          return of(null);
        }),
        take(1),
      );
  }

  private setBusinessErrors() {
    this.formGroup.setErrors({
      DOCUMENTS_BUSINESS_ERROR:
        "There was a problem with completing the task. Select 'Notify operator of decision' to try again",
    });
    this.notificationBannerStore.setInvalidForm(this.formGroup);
  }

  private setRequestErrors() {
    this.formGroup.setErrors({
      DOCUMENTS_REQUEST_ERROR: 'There was a problem preparing the files. Select to create the file again',
    });
    this.notificationBannerStore.setInvalidForm(this.formGroup);
  }

  private clearFormErrors() {
    this.formGroup.reset();
    this.notificationBannerStore.reset();
  }
}
