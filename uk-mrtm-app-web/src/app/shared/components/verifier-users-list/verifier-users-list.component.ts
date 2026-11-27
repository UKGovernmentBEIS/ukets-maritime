import {
  ChangeDetectionStrategy,
  Component,
  computed,
  DestroyRef,
  inject,
  input,
  OnInit,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormArray, FormGroup, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Observable } from 'rxjs';

import { UserAuthorityInfoDTO, VerifierAuthorityUpdateDTO } from '@mrtm/api';

import { AuthStore, selectUserId, selectUserRoleType } from '@netz/common/auth';
import { PendingButtonDirective } from '@netz/common/directives';
import { UserFullNamePipe } from '@netz/common/pipes';
import {
  ButtonDirective,
  DetailsComponent,
  LinkDirective,
  SelectComponent,
  SortEvent,
  TableComponent,
} from '@netz/govuk-components';

import {
  VERIFIER_USERS_LIST_FORM,
  verifierUsersListFormProvider,
} from '@shared/components/verifier-users-list/verifier-users.form-provider';
import {
  VERIFIER_USER_STATUSES,
  VERIFIER_USER_STATUSES_ACCEPTED,
  VERIFIER_USER_TYPES,
  VERIFIER_USERS_LIST_COLUMNS,
} from '@shared/components/verifier-users-list/verifier-users-list.constants';
import { isNil } from '@shared/utils';

@Component({
  selector: 'mrtm-verifier-users-list',
  imports: [
    ButtonDirective,
    ReactiveFormsModule,
    TableComponent,
    LinkDirective,
    RouterLink,
    UserFullNamePipe,
    SelectComponent,
    PendingButtonDirective,
    DetailsComponent,
  ],
  standalone: true,
  templateUrl: './verifier-users-list.component.html',
  providers: [verifierUsersListFormProvider],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VerifierUsersListComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly formBuilder = inject(UntypedFormBuilder);
  private readonly formCreator =
    inject<(authorities: UserAuthorityInfoDTO[]) => UntypedFormGroup>(VERIFIER_USERS_LIST_FORM);
  private readonly authStore: AuthStore = inject(AuthStore);
  private readonly destroyRef: DestroyRef = inject(DestroyRef);

  readonly editVerifierSubpath = input<string>('/service-access/verifier-users');
  readonly verificationBodyId = input<number>();
  readonly editable = input<boolean>(false);
  readonly authorities = input.required<Observable<UserAuthorityInfoDTO[]>>();

  public form: UntypedFormGroup;
  public readonly verifierUserStatuses = VERIFIER_USER_STATUSES;
  public readonly verifierUsersAcceptedStatuses = VERIFIER_USER_STATUSES_ACCEPTED;
  public readonly verifierUserTypes = VERIFIER_USER_TYPES;
  public readonly tableColumns = VERIFIER_USERS_LIST_COLUMNS;
  public readonly readonlyTableColumns = VERIFIER_USERS_LIST_COLUMNS.slice(0, 2);
  readonly saveChanges = output<{
    authoritiesToUpdate: VerifierAuthorityUpdateDTO[];
    form: FormGroup;
  }>();
  readonly discardChanges = output<void>();
  public readonly addNewUserForm = this.formBuilder.group({
    roleCode: ['verifier'],
  });
  public readonly userRole = toSignal(this.authStore.rxSelect(selectUserRoleType));
  public readonly userId = toSignal(this.authStore.rxSelect(selectUserId));

  private readonly items = signal<UserAuthorityInfoDTO[]>([]);
  private readonly sortEvent = signal<SortEvent>(null);
  public readonly tableData = computed(() => this.sortItems(this.items(), this.sortEvent()));

  public ngOnInit(): void {
    this.authorities()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((items) => {
        if (isNil(this.form)) {
          this.form = this.formCreator(items);
        }

        this.items.set(items ?? []);
        this.form.reset({
          verifierUsers: this.tableData(),
        });
      });
  }

  public onSort(sortEvent: SortEvent): void {
    this.sortEvent.set(sortEvent);

    // Table rows are bound to the form array by index, so the controls must follow the new row order
    const verifierUsers = this.form.get('verifierUsers') as FormArray;
    const controls = this.tableData().map((item) =>
      verifierUsers.controls.find((control) => control.value.userId === item.userId),
    );
    controls.forEach((control, index) => verifierUsers.setControl(index, control, { emitEvent: false }));
  }

  private sortItems(items: UserAuthorityInfoDTO[], sortEvent: SortEvent): UserAuthorityInfoDTO[] {
    if (sortEvent?.column !== 'name') {
      return items;
    }

    const direction = sortEvent.direction === 'ascending' ? 1 : -1;
    const fullName = (user: UserAuthorityInfoDTO) => `${user.firstName ?? ''} ${user.lastName ?? ''}`.trim();

    return items
      .slice()
      .sort((a, b) => fullName(a).localeCompare(fullName(b), 'en-GB', { sensitivity: 'base' }) * direction);
  }

  public getTempDisabledStatuses(index: number) {
    if ((this.form.get('verifierUsers') as FormArray).at(index).pristine) {
      // When the status is set automatically to TEMP_DISABLED, replace the default DISABLED option with one of value
      // TEMP_DISABLED.
      const statuses = this.verifierUserStatuses.filter((status) => status.value !== 'DISABLED');
      statuses.push({ text: 'Disabled', value: 'TEMP_DISABLED' });
      return statuses;
    } else {
      // When the status is set manually, use the default verifier statuses.
      return this.verifierUserStatuses;
    }
  }

  public handleSubmit(): void {
    const verificationBodiesStatuses: VerifierAuthorityUpdateDTO[] = (
      this.form.get('verifierUsers').value as VerifierAuthorityUpdateDTO[]
    ).filter((verifier) => verifier.authorityStatus !== 'PENDING');
    if (!this.form.valid || !this.form.dirty || verificationBodiesStatuses.length === 0) {
      return;
    }

    this.saveChanges.emit({
      authoritiesToUpdate: verificationBodiesStatuses,
      form: this.form,
    });
  }

  public handleDiscardChanges(): void {
    if (!this.form.dirty) {
      return;
    }
    // TODO: The 'emit' function requires a mandatory void argument
    this.discardChanges.emit();
  }

  public addNewUser(): void {
    this.router.navigate(['/service-access/verifier-users/add', this.addNewUserForm.value.roleCode]);
  }
}
