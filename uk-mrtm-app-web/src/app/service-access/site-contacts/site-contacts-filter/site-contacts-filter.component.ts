import { ChangeDetectionStrategy, Component, computed, effect, inject, input, model } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';

import { map } from 'rxjs';

import { MaritimeAccountsService } from '@mrtm/api';

import { ButtonDirective, DetailsComponent, GovukSelectOption, SelectComponent } from '@netz/govuk-components';

import { initialSiteContactsFiltersState, SiteContactsFilters } from '@service-access/site-contacts/+store';
import { AutocompleteSelectComponent, AutocompleteSelectOption } from '@shared/components/autocomplete-select';
import { isEqual } from '@shared/utils';

export const EMPTY_FILTER_VALUE: AutocompleteSelectOption<string> = { text: '', data: null };

export function toSiteContactsSearchCriteria({ businessId, userId }: SiteContactsFilters): {
  businessId?: string;
  userId?: string;
} {
  return {
    ...(businessId?.data ? { businessId: businessId.data } : {}),
    ...(userId ? { userId } : {}),
  };
}

export function sortByFirstName<T extends { firstName?: string; lastName?: string }>(users: T[]): T[] {
  return users
    .slice()
    .sort(
      (a, b) =>
        (a.firstName ?? '').localeCompare(b.firstName ?? '', 'en-GB', { sensitivity: 'base' }) ||
        (a.lastName ?? '').localeCompare(b.lastName ?? '', 'en-GB', { sensitivity: 'base' }),
    );
}

const byText = (a: AutocompleteSelectOption, b: AutocompleteSelectOption) =>
  a.text.localeCompare(b.text, 'en-GB', { sensitivity: 'base' });

@Component({
  selector: 'mrtm-site-contacts-filter',
  imports: [ReactiveFormsModule, ButtonDirective, AutocompleteSelectComponent, DetailsComponent, SelectComponent],
  standalone: true,
  templateUrl: './site-contacts-filter.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SiteContactsFilterComponent {
  private readonly accountsService = inject(MaritimeAccountsService);
  private readonly fb = inject(UntypedFormBuilder);

  readonly filters = model.required<SiteContactsFilters>();
  readonly assigneeOptions = input.required<GovukSelectOption<string>[]>();
  readonly assigneeLabel = input<string>('Assigned to');

  protected readonly hasAppliedFilters = computed<boolean>(
    () => !isEqual(this.filters(), initialSiteContactsFiltersState),
  );
  private readonly relatedAccounts = toSignal(
    this.accountsService.getMrtmAccountsInfoByUser().pipe(
      map((accounts) =>
        accounts.map<AutocompleteSelectOption<string>>((account) => ({
          data: account.businessId,
          text: account.imoNumber
            ? `${account.name} (ID: ${account.businessId}, IMO: ${account.imoNumber})`
            : `${account.name} (ID: ${account.businessId})`,
        })),
      ),
    ),
    {
      initialValue: [],
    },
  );
  protected readonly accountsSuggestions = computed(() => (this.relatedAccounts() ?? []).slice().sort(byText));

  readonly formGroup: UntypedFormGroup = this.fb.group(
    {
      filterByAccount: this.fb.control(EMPTY_FILTER_VALUE),
      filterByAssignee: this.fb.control(null),
    },
    { updateOn: 'change' },
  );

  constructor() {
    effect(() => {
      const { businessId, userId } = this.filters();

      this.formGroup.reset({
        filterByAccount: businessId ?? EMPTY_FILTER_VALUE,
        filterByAssignee: userId ?? null,
      });
    });
  }

  onClearFiltersClick(): void {
    this.formGroup.reset({ filterByAccount: EMPTY_FILTER_VALUE, filterByAssignee: null });
    this.filters.set(initialSiteContactsFiltersState);
  }

  onSubmit(): void {
    const { filterByAccount, filterByAssignee } = this.formGroup.value;

    this.filters.set({
      businessId: filterByAccount?.data ? filterByAccount : null,
      userId: filterByAssignee ?? null,
    });
  }
}
