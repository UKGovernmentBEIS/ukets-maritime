import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';

import { of, throwError } from 'rxjs';

import { DocumentPreviewService, RequestTaskItemDTO } from '@mrtm/api';

import { AuthStore } from '@netz/common/auth';
import { ConfigStore } from '@netz/common/config';
import { RequestTaskStore } from '@netz/common/store';
import { ActivatedRouteStub, BasePage, mockClass } from '@netz/common/testing';

import { Mock } from 'vitest';

import { FeedbackBannerStore } from '../feedback-banner';
import { RelatedAsyncDocumentsComponent } from './related-async-documents.component';
import { PreviewAsyncDocument } from './related-async-documents.providers';

describe('RelatedAsyncDocumentsComponent', () => {
  let component: RelatedAsyncDocumentsComponent;
  let fixture: ComponentFixture<RelatedAsyncDocumentsComponent>;
  let store: AuthStore;
  let requestTaskStore: RequestTaskStore;
  let feedbackBannerStore: FeedbackBannerStore;
  let documentPreviewService: DocumentPreviewService;
  let page: Page;

  const mockRequestTaskItem: RequestTaskItemDTO = {
    requestTask: {
      id: 1337,
      assigneeUserId: '7b91199c-4770-4d4b-a0ed-d6d9667de157',
      payload: {
        previewFiles: {
          OFFICIAL_NOTICE: {
            status: 'IN_PROGRESS',
          },
          EMP: {
            file: { uuid: '22222222-2222-4222-a222-222222222222', name: 'UK-E-MA-00033 v6.pdf' },
            status: 'COMPLETED',
            createdDate: '2023-01-01T00:00:00Z',
          },
        },
        finalDocumentsGenerationInProgress: true,
        finalDocumentsGenerationSuccessful: false,
      } as any,
    },
  };
  const mockPreviewAsyncDocuments: PreviewAsyncDocument[] = [
    {
      requestGeneratedFileType: 'OFFICIAL_NOTICE',
      labelText: 'Create letter preview file',
      loadingText: 'Creating letter preview file',
      displayedFileName: 'Letter_preview.pdf',
      visibleInRelatedActions: true,
      visibleInNotify: true,
    },
    {
      requestGeneratedFileType: 'EMP',
      labelText: 'Create emissions monitoring plan file',
      loadingText: 'Creating emissions monitoring plan file',
      displayedFileName: 'emissions_monitoring_plan_preview.pdf',
      visibleInRelatedActions: true,
      visibleInNotify: true,
    },
  ];

  class Page extends BasePage<RelatedAsyncDocumentsComponent> {
    get links() {
      return this.queryAll<HTMLElement>('li a, li span, li button');
    }

    get loadingSpinner() {
      return this.query('netz-loading-spinner');
    }

    get insetText() {
      return this.query<HTMLDivElement>('.govuk-inset-text');
    }

    get updateStatusButton() {
      return this.query<HTMLButtonElement>('button.link-button');
    }
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'file-download/:uuid', redirectTo: '' }]),
        {
          provide: ActivatedRoute,
          useValue: new ActivatedRouteStub(),
        },
        {
          provide: DocumentPreviewService,
          useValue: mockClass(DocumentPreviewService),
        },
      ],
    }).overrideComponent(RelatedAsyncDocumentsComponent, {
      set: { host: { 'test-id': 'component-spec' } },
    });

    store = TestBed.inject(AuthStore);
    store.setUserState({ userId: 'test-user-id' });

    requestTaskStore = TestBed.inject(RequestTaskStore);
    requestTaskStore.setRequestTaskItem(mockRequestTaskItem);

    TestBed.inject(ConfigStore).setState({
      properties: { documentPreviewPollingInterval: '30000', documentPreviewMaxPollAttempts: '60' },
    });

    feedbackBannerStore = TestBed.inject(FeedbackBannerStore);
    documentPreviewService = TestBed.inject(DocumentPreviewService);
    // default state has an IN_PROGRESS file, so every created component auto-starts polling;
    // give the status poll a benign response so stray timers never call .pipe on undefined
    (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(of(null));

    fixture = TestBed.createComponent(RelatedAsyncDocumentsComponent);
    fixture.componentRef.setInput('previewDocuments', mockPreviewAsyncDocuments);
    fixture.componentRef.setInput('taskId', mockRequestTaskItem.requestTask.id);
    fixture.componentRef.setInput('fileDownloadPrePath', []);
    component = fixture.componentInstance;
    page = new Page(fixture);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('should create', () => {
    fixture.detectChanges();
    expect(component).toBeTruthy();
  });

  it('should display all HTML elements', () => {
    fixture.detectChanges();
    expect(page.links.map((el) => el.textContent?.trim())).toEqual([
      'Creating letter preview file...',
      'emissions_monitoring_plan_preview.pdf',
      'Created on 1 Jan 2023, 12:00am',
      'Update',
    ]);
  });

  it('should display loading state', () => {
    requestTaskStore.setPreviewFiles({
      EMP: {
        status: 'IN_PROGRESS',
      } as any,
    });
    fixture.detectChanges();

    expect(page.loadingSpinner).toBeTruthy();
    expect(page.links.map((el) => el.textContent?.trim())).toEqual([
      'Create letter preview file',
      'Creating emissions monitoring plan file...',
    ]);
  });

  it('should handle document generation success and polling', () => {
    vi.useFakeTimers();
    fixture.detectChanges();
    (documentPreviewService.triggerAsyncDocumentGeneration as Mock).mockReturnValue(of({}));
    (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(
      of({
        previewFiles: {
          OFFICIAL_NOTICE: {
            status: 'COMPLETED',
            file: { uuid: '11111111-1111-4111-a111-111111111111', name: 'emp_variation_approved.pdf' },
            createdDate: '2023-01-01T00:00:00Z',
          },
          EMP: {
            file: { uuid: '22222222-2222-4222-a222-222222222222', name: 'UK-E-MA-00033 v6.pdf' },
            status: 'COMPLETED',
            createdDate: '2023-01-01T00:00:00Z',
          },
        },
      }),
    );

    const generateBtn = page.links[3];
    generateBtn.click();
    vi.advanceTimersByTime(0);

    expect(documentPreviewService.triggerAsyncDocumentGeneration).toHaveBeenCalledWith(1337, {
      decisionNotification: { operators: [], externalContacts: [], signatory: 'test-user-id' },
      documentType: 'EMP',
    });
    expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledWith(1337);

    fixture.detectChanges();
    expect(page.links.map((el) => el.textContent?.trim())).toEqual([
      'Letter_preview.pdf',
      'Created on 1 Jan 2023, 12:00am',
      'Update',
      'emissions_monitoring_plan_preview.pdf',
      'Created on 1 Jan 2023, 12:00am',
      'Update',
    ]);
  });

  it('should handle document generation failure', () => {
    fixture.detectChanges();
    const setInvalidFormSpy = vi.spyOn(feedbackBannerStore, 'setInvalidForm');
    (documentPreviewService.triggerAsyncDocumentGeneration as Mock).mockReturnValue(
      throwError(() => new Error('Error')),
    );

    const generateBtn = page.links[3];
    generateBtn.click();

    expect(setInvalidFormSpy).toHaveBeenCalled();
  });

  it('should set business errors in constructor', () => {
    requestTaskStore.setPayload({
      finalDocumentsGenerationInProgress: false,
      finalDocumentsGenerationSuccessful: false,
    } as any);

    const setInvalidFormSpy = vi.spyOn(feedbackBannerStore, 'setInvalidForm');

    fixture = TestBed.createComponent(RelatedAsyncDocumentsComponent);
    fixture.componentRef.setInput('previewDocuments', mockPreviewAsyncDocuments);
    fixture.componentRef.setInput('taskId', mockRequestTaskItem.requestTask.id);
    fixture.detectChanges();

    expect(setInvalidFormSpy).toHaveBeenCalled();
  });

  it('should set request errors when a preview file has FAILED status', () => {
    const setInvalidFormSpy = vi.spyOn(feedbackBannerStore, 'setInvalidForm');
    requestTaskStore.setPayload({
      ...mockRequestTaskItem.requestTask.payload,
      previewFiles: { OFFICIAL_NOTICE: { status: 'FAILED' } },
      finalDocumentsGenerationInProgress: undefined,
      finalDocumentsGenerationSuccessful: undefined,
    } as any);
    fixture.detectChanges();

    expect(setInvalidFormSpy).toHaveBeenCalled();
    const form = setInvalidFormSpy.mock.calls[0][0];
    expect(form.errors).toEqual({
      DOCUMENTS_REQUEST_ERROR: 'There was a problem preparing the files. Select to create the file again',
    });
  });

  it('should set request errors when polling returns a FAILED preview file', () => {
    vi.useFakeTimers();
    fixture.detectChanges();
    const setInvalidFormSpy = vi.spyOn(feedbackBannerStore, 'setInvalidForm');
    (documentPreviewService.triggerAsyncDocumentGeneration as Mock).mockReturnValue(of({}));
    (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(
      of({
        previewFiles: {
          OFFICIAL_NOTICE: { status: 'FAILED' },
        },
      }),
    );

    const generateBtn = page.links[3];
    generateBtn.click();
    vi.advanceTimersByTime(0);
    fixture.detectChanges();

    expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledWith(1337);
    expect(setInvalidFormSpy).toHaveBeenCalled();
    const form = setInvalidFormSpy.mock.calls.at(-1)[0];
    expect(form.errors).toEqual({
      DOCUMENTS_REQUEST_ERROR: 'There was a problem preparing the files. Select to create the file again',
    });
  });

  it('should handle polling until completion', () => {
    vi.useFakeTimers();
    fixture.detectChanges();
    (documentPreviewService.triggerAsyncDocumentGeneration as Mock).mockReturnValue(of({}));
    (documentPreviewService.getDocumentPreviewStatus as Mock)
      .mockReturnValueOnce(
        of({
          previewFiles: {
            OFFICIAL_NOTICE: { status: 'IN_PROGRESS' },
          },
        }),
      )
      .mockReturnValueOnce(
        of({
          previewFiles: {
            OFFICIAL_NOTICE: {
              status: 'COMPLETED',
              file: { uuid: '11111111-1111-4111-a111-111111111111', name: 'emp_variation_approved.pdf' },
              createdDate: '2023-01-01T00:00:00Z',
            },
          },
        }),
      );

    const generateBtn = page.links[3];
    generateBtn.click();
    vi.advanceTimersByTime(0);

    expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(1);

    vi.advanceTimersByTime(30000); // next poll

    expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(2);

    fixture.detectChanges();
    expect(page.links[0].textContent?.trim()).toEqual('Letter_preview.pdf');
  });

  describe('when generation outlasts the polling window', () => {
    const inProgressResponse = {
      previewFiles: { OFFICIAL_NOTICE: { status: 'IN_PROGRESS' } },
    };

    beforeEach(() => {
      vi.useFakeTimers();
      (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(of(inProgressResponse));
      fixture.detectChanges();
      vi.advanceTimersByTime(59 * 30000); // all 60 poll attempts
      fixture.detectChanges();
    });

    it('should replace the files with the timeout message and a refresh preview link', () => {
      expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(60);
      expect(page.insetText.textContent).toContain('Refresh the document preview to show the latest version.');
      expect(page.updateStatusButton.textContent.trim()).toEqual('Refresh preview');
      expect(page.links).toEqual([]);
    });

    it('should stop polling once timed out', () => {
      vi.advanceTimersByTime(5 * 30000);

      expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(60);
    });

    it('should check the status again and show the files when update status is selected', () => {
      (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(
        of({
          previewFiles: {
            OFFICIAL_NOTICE: {
              status: 'COMPLETED',
              file: { uuid: '11111111-1111-4111-a111-111111111111', name: 'emp_variation_approved.pdf' },
              createdDate: '2023-01-01T00:00:00Z',
            },
          },
        }),
      );

      page.updateStatusButton.click();
      vi.advanceTimersByTime(0);
      fixture.detectChanges();

      expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(61);
      expect(page.insetText).toBeNull();
      expect(page.links[0].textContent.trim()).toEqual('Letter_preview.pdf');
    });
  });

  describe('when polling is configured', () => {
    const inProgressResponse = {
      previewFiles: { OFFICIAL_NOTICE: { status: 'IN_PROGRESS' } },
    };

    beforeEach(() => {
      vi.useFakeTimers();
      (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(of(inProgressResponse));
    });

    it('should poll using the configured interval and max attempts', () => {
      TestBed.inject(ConfigStore).setState({
        properties: { documentPreviewPollingInterval: '1000', documentPreviewMaxPollAttempts: '3' },
      });
      fixture.detectChanges();

      vi.advanceTimersByTime(1000);
      expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(2);

      vi.advanceTimersByTime(5 * 1000);
      fixture.detectChanges();
      expect(documentPreviewService.getDocumentPreviewStatus).toHaveBeenCalledTimes(3);
      expect(page.insetText.textContent).toContain('Refresh the document preview to show the latest version.');
    });
  });

  it('should not show the timeout message when polling stops on a request error', () => {
    vi.useFakeTimers();
    (documentPreviewService.getDocumentPreviewStatus as Mock).mockReturnValue(throwError(() => new Error('Error')));
    fixture.detectChanges();
    vi.advanceTimersByTime(0);
    fixture.detectChanges();

    expect(page.insetText).toBeNull();
  });
});
