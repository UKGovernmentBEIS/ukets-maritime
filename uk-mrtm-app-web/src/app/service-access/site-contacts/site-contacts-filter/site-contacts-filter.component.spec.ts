import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { MaritimeAccountsService } from '@mrtm/api';

import { ActivatedRouteStub, asyncData, MockType } from '@netz/common/testing';

import { initialSiteContactsFiltersState, SiteContactsFilters } from '@service-access/site-contacts/+store';
import {
  EMPTY_FILTER_VALUE,
  SiteContactsFilterComponent,
  sortByFirstName,
  toSiteContactsSearchCriteria,
} from '@service-access/site-contacts/site-contacts-filter/site-contacts-filter.component';

describe('SiteContactsFilterComponent', () => {
  let component: SiteContactsFilterComponent;
  let fixture: ComponentFixture<SiteContactsFilterComponent>;
  let emitted: SiteContactsFilters[];

  const maritimeAccountsService: MockType<MaritimeAccountsService> = {
    getMrtmAccountsInfoByUser: vi.fn().mockReturnValue(
      asyncData([
        { id: 2, name: 'Operator 2', businessId: 'MA0002' },
        { id: 1, name: 'Operator 1', businessId: 'MA0001', imoNumber: '1234567' },
      ]),
    ),
  };

  const assigneeOptions = [
    { text: 'All regulators', value: null },
    { text: 'Bob Squarepants', value: 'ax6asd' },
    { text: 'Patrick Star', value: 'bsdfg3' },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SiteContactsFilterComponent],
      providers: [
        { provide: ActivatedRoute, useValue: new ActivatedRouteStub() },
        { provide: MaritimeAccountsService, useValue: maritimeAccountsService },
      ],
    }).compileComponents();
  });

  const createComponent = (filters: SiteContactsFilters = initialSiteContactsFiltersState) => {
    fixture = TestBed.createComponent(SiteContactsFilterComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('filters', filters);
    fixture.componentRef.setInput('assigneeOptions', assigneeOptions);
    fixture.componentRef.setInput('assigneeLabel', 'Search by regulator');
    emitted = [];
    component.filters.subscribe((value) => emitted.push(value));
    fixture.detectChanges();
  };

  it('should create', () => {
    createComponent();

    expect(component).toBeTruthy();
  });

  it('should build account suggestions including the IMO number, sorted by text', async () => {
    createComponent();
    await fixture.whenStable();

    expect(component['accountsSuggestions']()).toEqual([
      { data: 'MA0001', text: 'Operator 1 (ID: MA0001, IMO: 1234567)' },
      { data: 'MA0002', text: 'Operator 2 (ID: MA0002)' },
    ]);
  });

  it('should emit the selected account and assignee on submit', () => {
    createComponent();

    component.formGroup.setValue({
      filterByAccount: { data: 'MA0002', text: 'Operator 2 (ID: MA0002)' },
      filterByAssignee: 'bsdfg3',
    });

    component.onSubmit();

    expect(emitted).toEqual([
      {
        businessId: { data: 'MA0002', text: 'Operator 2 (ID: MA0002)' },
        userId: 'bsdfg3',
      },
    ]);
  });

  it('should emit an empty filter when submitting without a selection', () => {
    createComponent();

    component.onSubmit();

    expect(emitted).toEqual([{ businessId: null, userId: null }]);
  });

  it('should reset the form and emit an empty filter on clear', () => {
    createComponent({
      businessId: { data: 'MA0001', text: 'Operator 1 (ID: MA0001)' },
      userId: 'ax6asd',
    });

    component.onClearFiltersClick();

    expect(component.formGroup.value).toEqual({
      filterByAccount: EMPTY_FILTER_VALUE,
      filterByAssignee: null,
    });
    expect(emitted).toEqual([initialSiteContactsFiltersState]);
  });

  it('should initialize the form from the given filters', () => {
    createComponent({
      businessId: { data: 'MA0001', text: 'Operator 1 (ID: MA0001)' },
      userId: 'ax6asd',
    });

    expect(component.formGroup.value).toEqual({
      filterByAccount: { data: 'MA0001', text: 'Operator 1 (ID: MA0001)' },
      filterByAssignee: 'ax6asd',
    });
  });
});

describe('toSiteContactsSearchCriteria', () => {
  it('should map only the applied filters', () => {
    expect(toSiteContactsSearchCriteria(initialSiteContactsFiltersState)).toEqual({});
    expect(
      toSiteContactsSearchCriteria({
        businessId: { data: 'MA0001', text: 'Operator 1' },
        userId: 'ax6asd',
      }),
    ).toEqual({ businessId: 'MA0001', userId: 'ax6asd' });
  });
});

describe('sortByFirstName', () => {
  it('should sort A-Z by first name, then by last name', () => {
    expect(
      sortByFirstName([
        { firstName: 'patrick', lastName: 'Star' },
        { firstName: 'Bob', lastName: 'Zebra' },
        { firstName: 'Bob', lastName: 'Apple' },
      ]),
    ).toEqual([
      { firstName: 'Bob', lastName: 'Apple' },
      { firstName: 'Bob', lastName: 'Zebra' },
      { firstName: 'patrick', lastName: 'Star' },
    ]);
  });
});
