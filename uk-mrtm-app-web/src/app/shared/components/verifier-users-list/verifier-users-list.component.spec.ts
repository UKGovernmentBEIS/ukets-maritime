import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormArray } from '@angular/forms';
import { provideRouter } from '@angular/router';

import { of } from 'rxjs';

import { UserAuthorityInfoDTO } from '@mrtm/api';

import { BasePage } from '@netz/common/testing';

import { VerifierUsersListComponent } from '@shared/components/verifier-users-list/verifier-users-list.component';

describe('VerifierUsersListComponent', () => {
  let component: VerifierUsersListComponent;
  let fixture: ComponentFixture<VerifierUsersListComponent>;
  let page: Page;

  class Page extends BasePage<VerifierUsersListComponent> {
    get nameSortButton() {
      return this.query<HTMLButtonElement>('thead th button');
    }

    get names() {
      return this.queryAll<HTMLTableCellElement>('tbody > tr > td:first-child').map((cell) => cell.textContent.trim());
    }

    get statusSelects() {
      return this.queryAll<HTMLSelectElement>('tbody select[formcontrolname="authorityStatus"]');
    }
  }

  const authorities: UserAuthorityInfoDTO[] = [
    { userId: 'u1', firstName: 'Patrick', lastName: 'Star', roleCode: 'verifier', authorityStatus: 'ACTIVE' },
    { userId: 'u2', firstName: 'bob', lastName: 'Squarepants', roleCode: 'verifier', authorityStatus: 'DISABLED' },
    { userId: 'u3', firstName: 'Sandy', lastName: 'Cheeks', roleCode: 'verifier_admin', authorityStatus: 'ACTIVE' },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [VerifierUsersListComponent],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(VerifierUsersListComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('authorities', of(authorities));
    fixture.componentRef.setInput('editable', true);
    page = new Page(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display the users in the received order until sorted', () => {
    expect(page.names).toEqual(['Patrick Star', 'bob Squarepants', 'Sandy Cheeks']);
  });

  it('should sort by name ascending and then descending', () => {
    page.nameSortButton.click();
    fixture.detectChanges();

    expect(page.names).toEqual(['bob Squarepants', 'Patrick Star', 'Sandy Cheeks']);

    page.nameSortButton.click();
    fixture.detectChanges();

    expect(page.names).toEqual(['Sandy Cheeks', 'Patrick Star', 'bob Squarepants']);
  });

  it('should keep the form controls aligned with the sorted rows', () => {
    const verifierUsers = component.form.get('verifierUsers') as FormArray;
    verifierUsers.at(0).patchValue({ authorityStatus: 'DISABLED' });
    verifierUsers.at(0).markAsDirty();

    page.nameSortButton.click();
    fixture.detectChanges();

    expect(verifierUsers.value.map(({ userId }) => userId)).toEqual(['u2', 'u1', 'u3']);
    expect(verifierUsers.at(1).value).toEqual({ userId: 'u1', authorityStatus: 'DISABLED', roleCode: 'verifier' });
    expect(verifierUsers.at(1).dirty).toBe(true);
  });
});
