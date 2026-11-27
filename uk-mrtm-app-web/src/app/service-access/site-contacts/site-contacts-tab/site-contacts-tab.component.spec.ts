import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter, Router } from '@angular/router';

import { throwError } from 'rxjs';

import {
  CaSiteContactsService,
  MaritimeAccountsService,
  MrtmAccountContactInfoResponse,
  RegulatorAuthoritiesService,
  RegulatorUsersAuthoritiesInfoDTO,
} from '@mrtm/api';

import { ErrorCodes } from '@netz/common/error';
import { ActivatedRouteStub, asyncData, BasePage, expectBusinessErrorToBe, MockType } from '@netz/common/testing';

import { initialSiteContactsFiltersState, SiteContactsStore } from '@service-access/site-contacts/+store';
import { savePartiallyNotFoundSiteContactError } from '@service-access/site-contacts/errors/business-error';
import {
  RegulatorSiteContactsAdapter,
  SITE_CONTACTS_ADAPTER,
} from '@service-access/site-contacts/site-contacts.adapter';
import { SiteContactsTabComponent } from '@service-access/site-contacts/site-contacts-tab/site-contacts-tab.component';
import { Mocked } from 'vitest';

describe('SiteContactsTabComponent', () => {
  let component: SiteContactsTabComponent;
  let fixture: ComponentFixture<SiteContactsTabComponent>;
  let page: Page;
  let activatedRoute: ActivatedRouteStub;
  let router: Router;

  class Page extends BasePage<SiteContactsTabComponent> {
    get accounts() {
      return this.queryAll<HTMLTableCellElement>('tbody > tr > th');
    }

    get imoNumbers() {
      return this.queryAll<HTMLTableCellElement>('tbody > tr > td').filter((_, index) => index % 3 === 0);
    }

    get statuses() {
      return this.queryAll<HTMLTableCellElement>('tbody > tr > td').filter((_, index) => index % 3 === 1);
    }

    get assignees() {
      return this.queryAll<HTMLTableCellElement>('tbody > tr > td').filter((_, index) => index % 3 === 2);
    }

    get noResultsMessage() {
      return this.query<HTMLTableCellElement>('tbody td.govuk-table__cell--empty--no-bottom-border');
    }

    get assigneeSelects() {
      return this.queryAll<HTMLSelectElement>('tbody select');
    }

    get assigneeSelectValues() {
      return this.assigneeSelects.map((select) => page.getInputValue(`#${select.id}`));
    }

    set assigneeSelectValues(values: string[]) {
      this.assigneeSelects.forEach((select, index) => this.setInputValue(`#${select.id}`, values[index]));
    }

    get saveButton() {
      return this.query<HTMLButtonElement>('button[netzPendingButton][type="submit"]');
    }
  }

  const regulators: RegulatorUsersAuthoritiesInfoDTO = {
    caUsers: [
      {
        userId: 'ax6asd',
        authorityCreationDate: '2021-02-16T14:03:01.000Z',
        authorityStatus: 'ACTIVE',
        firstName: 'Bob',
        lastName: 'Squarepants',
        jobTitle: 'Swimmer',
      },
      {
        userId: 'bsdfg3',
        authorityCreationDate: '2021-02-16T12:03:01.000Z',
        authorityStatus: 'ACTIVE',
        firstName: 'Patrick',
        lastName: 'Star',
        jobTitle: 'Funny guy',
      },
      {
        userId: 'bGFDFG',
        authorityCreationDate: '2021-02-13T11:33:01.000Z',
        authorityStatus: 'PENDING',
        firstName: 'Tes',
        lastName: 'Locke',
        jobTitle: 'Officer',
      },
    ],
    editable: true,
  };
  const siteContacts: MrtmAccountContactInfoResponse = {
    contacts: [
      {
        accountName: 'Test facility',
        accountId: 1,
        imoNumber: '1111111',
        accountStatus: 'LIVE',
        userId: regulators.caUsers[0].userId,
      },
      { accountName: 'Dev facility', accountId: 2, imoNumber: '2222222', accountStatus: 'NEW' },
    ],
    editable: true,
    totalItems: 2,
  };

  const siteContactsService: Mocked<Partial<CaSiteContactsService>> = {
    getCaSiteContacts: vi.fn().mockReturnValue(asyncData(siteContacts)),
    updateCaSiteContacts: vi.fn().mockReturnValue(asyncData(null)),
  };

  const regulatorAuthoritiesService: MockType<RegulatorAuthoritiesService> = {
    getCaRegulators: vi.fn().mockReturnValue(asyncData(regulators)),
  };

  const maritimeAccountsService: MockType<MaritimeAccountsService> = {
    getMrtmAccountsInfoByUser: vi.fn().mockReturnValue(
      asyncData([
        { id: 1, name: 'Test facility', businessId: 'B1' },
        { id: 2, name: 'Dev facility', businessId: 'B2' },
      ]),
    ),
  };

  beforeEach(async () => {
    activatedRoute = new ActivatedRouteStub();

    await TestBed.configureTestingModule({
      imports: [SiteContactsTabComponent],
      providers: [
        provideRouter([]),
        { provide: ActivatedRoute, useValue: activatedRoute },
        { provide: CaSiteContactsService, useValue: siteContactsService },
        { provide: RegulatorAuthoritiesService, useValue: regulatorAuthoritiesService },
        { provide: MaritimeAccountsService, useValue: maritimeAccountsService },
        { provide: SITE_CONTACTS_ADAPTER, useClass: RegulatorSiteContactsAdapter },
      ],
    }).compileComponents();
  });

  const createComponent = async () => {
    fixture = TestBed.createComponent(SiteContactsTabComponent);
    component = fixture.componentInstance;
    page = new Page(fixture);
    router = TestBed.inject(Router);
    fixture.detectChanges();
  };

  beforeEach(createComponent);

  afterEach(() => vi.clearAllMocks());

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load the data on init', async () => {
    await fixture.whenStable();
    fixture.detectChanges();

    expect(siteContactsService.getCaSiteContacts).toHaveBeenCalledTimes(1);
    expect(siteContactsService.getCaSiteContacts).toHaveBeenCalledWith(0, 20, {});
  });

  it('should display the list of accounts with their assignees', async () => {
    activatedRoute.setFragment('site-contacts');
    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.accounts.map((header) => header.textContent.trim())).toEqual(['Dev facility', 'Test facility']);
    expect(page.imoNumbers.map((cell) => cell.textContent.trim())).toEqual(['2222222', '1111111']);
    expect(page.statuses.map((cell) => cell.textContent.trim())).toEqual(['New', 'Live']);
    expect(page.assigneeSelectValues).toEqual([null, 'ax6asd']);
    expect(page.assigneeSelects.map((select) => select.selectedOptions[0].textContent.trim())).toEqual([
      'Unassigned',
      'Bob Squarepants',
    ]);
  });

  it('should save the updated assignees', async () => {
    activatedRoute.setFragment('site-contacts');
    await fixture.whenStable();
    fixture.detectChanges();

    page.assigneeSelectValues = ['bsdfg3', null];
    fixture.detectChanges();

    page.saveButton.click();
    fixture.detectChanges();

    expect(siteContactsService.updateCaSiteContacts).toHaveBeenCalledWith([
      { accountId: 2, userId: 'bsdfg3' },
      { accountId: 1, userId: null },
    ]);
  });

  it('should show error page in case the authority has been deleted meanwhile', async () => {
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    siteContactsService.updateCaSiteContacts.mockReturnValue(
      throwError(() => new HttpErrorResponse({ error: { code: ErrorCodes.AUTHORITY1003 }, status: 400 })),
    );
    activatedRoute.setFragment('site-contacts');

    await fixture.whenStable();
    fixture.detectChanges();

    page.assigneeSelectValues = ['bsdfg3', null];
    fixture.detectChanges();
    page.saveButton.click();

    fixture.detectChanges();

    await expectBusinessErrorToBe(savePartiallyNotFoundSiteContactError);
  });

  it('should show error page in case the user has been deleted meanwhile', async () => {
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    siteContactsService.updateCaSiteContacts.mockReturnValue(
      throwError(() => new HttpErrorResponse({ error: { code: ErrorCodes.ACCOUNT1004 }, status: 400 })),
    );
    activatedRoute.setFragment('site-contacts');

    await fixture.whenStable();
    fixture.detectChanges();

    page.assigneeSelectValues = ['bsdfg3', null];
    fixture.detectChanges();
    page.saveButton.click();

    fixture.detectChanges();

    await expectBusinessErrorToBe(savePartiallyNotFoundSiteContactError);
  });

  it('should display assignees as plain text if the user does not have permissions', async () => {
    // The data loads on creation, so the non-editable response must be queued
    // before the component is recreated
    siteContactsService.getCaSiteContacts.mockReturnValueOnce(asyncData({ ...siteContacts, editable: false }) as any);
    await createComponent();

    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.assignees.map((assignee) => assignee.textContent?.trim())).toEqual(['Unassigned', 'Bob Squarepants']);
  });

  it('should refetch the contacts with the selected businessId and restore them on clear', async () => {
    siteContactsService.getCaSiteContacts.mockImplementation(((
      _page: number,
      _size: number,
      searchCriteria: { businessId?: string },
    ) =>
      asyncData(
        searchCriteria?.businessId === 'B1'
          ? { ...siteContacts, contacts: [siteContacts.contacts[0]], totalItems: 1 }
          : siteContacts,
      )) as any);

    activatedRoute.setFragment('site-contacts');
    await fixture.whenStable();
    fixture.detectChanges();

    TestBed.inject(SiteContactsStore).setFilters({ businessId: { data: 'B1', text: 'Test facility (ID: B1)' } });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(siteContactsService.getCaSiteContacts).toHaveBeenLastCalledWith(0, 20, { businessId: 'B1' });
    expect(page.accounts.map((header) => header.textContent.trim())).toEqual(['Test facility']);
    expect(page.assigneeSelectValues).toEqual(['ax6asd']);

    TestBed.inject(SiteContactsStore).setFilters(initialSiteContactsFiltersState);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(siteContactsService.getCaSiteContacts).toHaveBeenLastCalledWith(0, 20, {});
    expect(page.accounts.map((header) => header.textContent.trim())).toEqual(['Dev facility', 'Test facility']);
  });

  it('should save only the filtered contacts when a filter is applied', async () => {
    siteContactsService.updateCaSiteContacts.mockReturnValue(asyncData(null) as any);
    siteContactsService.getCaSiteContacts.mockImplementation(((
      _page: number,
      _size: number,
      searchCriteria: { businessId?: string },
    ) =>
      asyncData(
        searchCriteria?.businessId === 'B2'
          ? { ...siteContacts, contacts: [siteContacts.contacts[1]], totalItems: 1 }
          : siteContacts,
      )) as any);

    activatedRoute.setFragment('site-contacts');
    await fixture.whenStable();
    fixture.detectChanges();

    TestBed.inject(SiteContactsStore).setFilters({ businessId: { data: 'B2', text: 'Dev facility (ID: B2)' } });
    await fixture.whenStable();
    fixture.detectChanges();

    page.assigneeSelectValues = ['bsdfg3'];
    fixture.detectChanges();

    page.saveButton.click();
    fixture.detectChanges();

    expect(siteContactsService.updateCaSiteContacts).toHaveBeenCalledWith([{ accountId: 2, userId: 'bsdfg3' }]);
  });

  it('should refetch the contacts with the selected assignee', async () => {
    activatedRoute.setFragment('site-contacts');
    await fixture.whenStable();
    fixture.detectChanges();

    TestBed.inject(SiteContactsStore).setFilters({
      businessId: null,
      userId: 'ax6asd',
    });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(siteContactsService.getCaSiteContacts).toHaveBeenLastCalledWith(0, 20, { userId: 'ax6asd' });
  });

  it('should display a message when there are no matching results', async () => {
    activatedRoute.setFragment('site-contacts');
    await fixture.whenStable();
    fixture.detectChanges();

    siteContactsService.getCaSiteContacts.mockReturnValueOnce(
      asyncData({ contacts: [], editable: true, totalItems: 0 }) as any,
    );
    TestBed.inject(SiteContactsStore).setFilters({
      businessId: null,
      userId: 'bsdfg3',
    });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.noResultsMessage.textContent.trim()).toEqual('There are no matching results.');
    expect(page.accounts).toHaveLength(0);
    expect(page.query('thead').textContent).toContain('Operator name');
  });

  it('should display only active regulators', async () => {
    activatedRoute.setFragment('site-contacts');

    await fixture.whenStable();
    fixture.detectChanges();

    expect(Array.from(page.assigneeSelects[0].options).map((option) => option.textContent.trim())).toEqual([
      'Unassigned',
      'Bob Squarepants',
      'Patrick Star',
    ]);
    expect(component['assigneeFilterOptions']()).toEqual([
      { text: 'All', value: null },
      { text: 'Unassigned', value: 'SITE_CONTACTS_UNASSIGNED' },
      { text: 'Bob Squarepants', value: 'ax6asd' },
      { text: 'Patrick Star', value: 'bsdfg3' },
    ]);
  });
});
