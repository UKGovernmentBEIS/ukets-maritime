import { inject, Injectable, InjectionToken } from '@angular/core';

import { map, Observable } from 'rxjs';

import {
  CaSiteContactsService,
  RegulatorAuthoritiesService,
  VBSiteContactsService,
  VerifierAuthoritiesService,
} from '@mrtm/api';

import { ErrorCodes } from '@netz/common/error';
import { GovukTableColumn } from '@netz/govuk-components';

import { initialState } from '@service-access/site-contacts/+store';

export interface SiteContactsContact {
  accountId?: number;
  accountName?: string;
  imoNumber?: string;
  accountStatus?: 'NEW' | 'LIVE' | 'CLOSED' | 'WITHDRAWN';
  userId?: string;
}

export interface SiteContactsPage {
  contacts?: SiteContactsContact[];
  editable?: boolean;
  totalItems?: number;
}

export interface SiteContactsSearchCriteria {
  businessId?: string;
  userId?: string;
}

export interface SiteContactsAssignee {
  userId?: string;
  firstName?: string;
  lastName?: string;
  authorityStatus?: string;
}

/**
 * The site contacts tab is shared between the regulator and the verifier
 * views of the service access page; everything role-specific — backend
 * services, columns, filtering, error codes and success messaging — comes
 * from the adapter the active route provides.
 */
export interface SiteContactsAdapter {
  readonly columns: GovukTableColumn[];
  readonly pageSize: number;
  readonly saveErrorCodes: ErrorCodes[];
  loadContacts(
    page: number,
    pageSize: number,
    searchCriteria: SiteContactsSearchCriteria,
  ): Observable<SiteContactsPage>;
  loadAssignees(): Observable<SiteContactsAssignee[]>;
  saveContacts(siteContacts: { accountId: number; userId: string }[]): Observable<unknown>;
  successMessages(updatedAccountNames: string[]): string[];
}

const SITE_CONTACTS_COLUMNS: GovukTableColumn[] = [
  { field: 'accountName', header: 'Operator name', isHeader: true, widthClass: 'app-column-width-30-per' },
  { field: 'imoNumber', header: 'IMO number' },
  { field: 'accountStatus', header: 'Account status' },
  { field: 'user', header: 'Assigned to' },
];

export const SITE_CONTACTS_ADAPTER = new InjectionToken<SiteContactsAdapter>('Site contacts adapter');

@Injectable()
export class RegulatorSiteContactsAdapter implements SiteContactsAdapter {
  private readonly siteContactsService = inject(CaSiteContactsService);
  private readonly regulatorAuthoritiesService = inject(RegulatorAuthoritiesService);

  readonly columns = SITE_CONTACTS_COLUMNS;
  readonly pageSize = initialState.paging.pageSize;
  readonly saveErrorCodes = [ErrorCodes.AUTHORITY1003, ErrorCodes.ACCOUNT1004];

  loadContacts(
    page: number,
    pageSize: number,
    searchCriteria: SiteContactsSearchCriteria,
  ): Observable<SiteContactsPage> {
    return this.siteContactsService.getCaSiteContacts(page, pageSize, searchCriteria);
  }

  loadAssignees(): Observable<SiteContactsAssignee[]> {
    return this.regulatorAuthoritiesService.getCaRegulators().pipe(map((state) => state.caUsers));
  }

  saveContacts(siteContacts: { accountId: number; userId: string }[]): Observable<unknown> {
    return this.siteContactsService.updateCaSiteContacts(siteContacts);
  }

  successMessages(updatedAccountNames: string[]): string[] {
    return updatedAccountNames.length ? ['Assigned to updated'] : [];
  }
}

@Injectable()
export class VerifierSiteContactsAdapter implements SiteContactsAdapter {
  private readonly siteContactsService = inject(VBSiteContactsService);
  private readonly verifierAuthoritiesService = inject(VerifierAuthoritiesService);

  readonly columns = SITE_CONTACTS_COLUMNS;
  readonly pageSize = 50;
  readonly saveErrorCodes = [
    ErrorCodes.AUTHORITY1003,
    ErrorCodes.ACCOUNT1004,
    ErrorCodes.ACCOUNT1005,
    ErrorCodes.AUTHORITY1006,
  ];

  loadContacts(
    page: number,
    pageSize: number,
    searchCriteria: SiteContactsSearchCriteria,
  ): Observable<SiteContactsPage> {
    return this.siteContactsService.getVbSiteContacts(page, pageSize, searchCriteria);
  }

  loadAssignees(): Observable<SiteContactsAssignee[]> {
    return this.verifierAuthoritiesService.getVerifierAuthorities().pipe(map((state) => state.authorities));
  }

  saveContacts(siteContacts: { accountId: number; userId: string }[]): Observable<unknown> {
    return this.siteContactsService.updateVbSiteContacts(siteContacts);
  }

  successMessages(updatedAccountNames: string[]): string[] {
    return updatedAccountNames.map((accountName) => `${accountName} updated`);
  }
}
