import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';

import { of } from 'rxjs';

import { MiReportsService, RegulatorAuthoritiesService } from '@mrtm/api';

import { BasePage, MockType } from '@netz/common/testing';

import { RegulatorOutstandingRequestComponent } from '@mi-reports/components/regulator-outstanding-request/regulator-outstanding-request.component';
import { regulatorOutstandingRequestFormProvider } from '@mi-reports/components/regulator-outstanding-request/regulator-outstanding-request.form-provider';
import { MI_REPORT_FORM_GROUP } from '@mi-reports/core/mi-report.providers';

describe('RegulatorOutstandingRequestComponent', () => {
  @Component({
    imports: [ReactiveFormsModule, RegulatorOutstandingRequestComponent],
    standalone: true,
    template: `
      <form [formGroup]="formGroup()"><mrtm-regulator-outstanding-request /></form>
    `,
    providers: [regulatorOutstandingRequestFormProvider],
    changeDetection: ChangeDetectionStrategy.OnPush,
  })
  class TestComponent {
    readonly formGroup = inject(MI_REPORT_FORM_GROUP);
  }

  class Page extends BasePage<TestComponent> {
    get allInputs() {
      return this.queryAll<HTMLInputElement>('input').map((el) => el.name);
    }
  }

  let component: TestComponent;
  let fixture: ComponentFixture<TestComponent>;
  let page: Page;
  const regulatorAuthoritiesService: MockType<RegulatorAuthoritiesService> = {
    getCaRegulators: vi.fn().mockReturnValue(
      of({
        caUsers: [
          { userId: '1reg', firstName: 'Zara', lastName: 'Smith', authorityStatus: 'ACTIVE' },
          { userId: '2reg', firstName: 'alfyn', lastName: 'Octo', authorityStatus: 'DISABLED' },
          { userId: '3reg', firstName: 'Bob', lastName: 'Jones', authorityStatus: 'ACTIVE' },
        ],
        editable: true,
      }),
    ),
  };

  const miReportsService: MockType<MiReportsService> = {
    getRegulatorRequestTaskTypes: vi
      .fn()
      .mockReturnValue(
        of([
          'ACCOUNT_CLOSURE_SUBMIT',
          'EMP_ISSUANCE_APPLICATION_REVIEW',
          'EMP_VARIATION_REGULATOR_LED_APPLICATION_SUBMIT',
          'EMP_NOTIFICATION_APPLICATION_PEER_REVIEW',
          'EMP_NOTIFICATION_FOLLOW_UP_APPLICATION_REVIEW',
          'EMP_VARIATION_REGULATOR_LED_APPLICATION_PEER_REVIEW',
          'EMP_VARIATION_APPLICATION_PEER_REVIEW',
          'EMP_VARIATION_APPLICATION_REVIEW',
          'EMP_ISSUANCE_APPLICATION_PEER_REVIEW',
          'EMP_NOTIFICATION_APPLICATION_REVIEW',
        ]),
      ),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestComponent],
      providers: [
        { provide: MiReportsService, useValue: miReportsService },
        { provide: RegulatorAuthoritiesService, useValue: regulatorAuthoritiesService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(TestComponent);
    page = new Page(fixture);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show all applicable inputs', () => {
    expect(page.query<HTMLDivElement>('div[formcontrolname=requestTaskTypes]')).toBeTruthy();
    expect(page.query<HTMLDivElement>('div[formcontrolname=userIds]')).toBeTruthy();
  });

  it('should sort the regulator options alphabetically by label', () => {
    const regulatorOutstandingRequest = fixture.debugElement.query(By.directive(RegulatorOutstandingRequestComponent))
      .componentInstance as RegulatorOutstandingRequestComponent;

    expect(regulatorOutstandingRequest.regulatorsOptions()).toEqual([
      { value: '2reg', label: 'alfyn Octo' },
      { value: '3reg', label: 'Bob Jones' },
      { value: '1reg', label: 'Zara Smith' },
    ]);
  });

  it('should sort the task types alphabetically by label', () => {
    const regulatorOutstandingRequest = fixture.debugElement.query(By.directive(RegulatorOutstandingRequestComponent))
      .componentInstance as RegulatorOutstandingRequestComponent;

    expect(regulatorOutstandingRequest.taskTypes().map((taskType) => taskType.label)).toEqual([
      'Close account',
      'Notification peer review',
      'Peer review emissions monitoring plan application',
      'Peer review emissions monitoring plan variation (Op. led.)',
      'Peer review emissions monitoring plan variation (Reg. led.)',
      'Review emissions monitoring plan application',
      'Review emissions monitoring plan variation',
      'Review notification follow-up',
      'Review notification of a change',
      'Vary the emissions monitoring plan',
    ]);
  });
});
