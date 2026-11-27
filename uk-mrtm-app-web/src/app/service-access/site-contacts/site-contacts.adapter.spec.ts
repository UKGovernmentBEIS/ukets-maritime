import { TestBed } from '@angular/core/testing';

import { of } from 'rxjs';

import {
  CaSiteContactsService,
  RegulatorAuthoritiesService,
  VBSiteContactsService,
  VerifierAuthoritiesService,
} from '@mrtm/api';

import { MockType } from '@netz/common/testing';

import {
  RegulatorSiteContactsAdapter,
  VerifierSiteContactsAdapter,
} from '@service-access/site-contacts/site-contacts.adapter';

describe('SiteContactsAdapter', () => {
  const caSiteContactsService: MockType<CaSiteContactsService> = {
    getCaSiteContacts: vi.fn().mockReturnValue(of({ contacts: [], editable: true, totalItems: 0 })),
  };
  const vbSiteContactsService: MockType<VBSiteContactsService> = {
    getVbSiteContacts: vi.fn().mockReturnValue(of({ contacts: [], editable: true, totalItems: 0 })),
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        RegulatorSiteContactsAdapter,
        VerifierSiteContactsAdapter,
        { provide: CaSiteContactsService, useValue: caSiteContactsService },
        { provide: VBSiteContactsService, useValue: vbSiteContactsService },
        { provide: RegulatorAuthoritiesService, useValue: {} },
        { provide: VerifierAuthoritiesService, useValue: {} },
      ],
    });
  });

  it('should pass the search criteria to the regulator site contacts service', () => {
    TestBed.inject(RegulatorSiteContactsAdapter)
      .loadContacts(1, 20, { businessId: 'MA0001', userId: 'SITE_CONTACTS_UNASSIGNED' })
      .subscribe();

    expect(caSiteContactsService.getCaSiteContacts).toHaveBeenCalledWith(1, 20, {
      businessId: 'MA0001',
      userId: 'SITE_CONTACTS_UNASSIGNED',
    });
  });

  it('should pass the search criteria to the verifier site contacts service', () => {
    TestBed.inject(VerifierSiteContactsAdapter).loadContacts(0, 50, { userId: 'ax6asd' }).subscribe();

    expect(vbSiteContactsService.getVbSiteContacts).toHaveBeenCalledWith(0, 50, { userId: 'ax6asd' });
  });

  it('should use the same columns for regulators and verifiers', () => {
    const fields = ['accountName', 'imoNumber', 'accountStatus', 'user'];

    expect(TestBed.inject(RegulatorSiteContactsAdapter).columns.map(({ field }) => field)).toEqual(fields);
    expect(TestBed.inject(VerifierSiteContactsAdapter).columns.map(({ field }) => field)).toEqual(fields);
  });
});
