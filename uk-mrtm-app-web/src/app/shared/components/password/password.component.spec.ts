import { Component, inject as inject_1 } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';

import { of } from 'rxjs';

import { ForgotPasswordService } from '@mrtm/api';

import { BasePage, changeInputValue } from '@netz/common/testing';

import { PasswordComponent } from '@shared/components';
import { PASSWORD_FORM, passwordFormProvider } from '@shared/providers/password.form-provider';
import { MockInstance } from 'vitest';

describe('PasswordComponent', () => {
  let component: PasswordComponent;
  let fixture: ComponentFixture<TestComponent>;
  let page: Page;
  let validatePasswordSpy: MockInstance<ForgotPasswordService['validatePassword']>;

  @Component({
    imports: [ReactiveFormsModule, PasswordComponent],
    standalone: true,
    template: `
      <form [formGroup]="form">
        <mrtm-password />
        <button type="submit">Submit</button>
      </form>
    `,
    providers: [passwordFormProvider],
  })
  class TestComponent {
    readonly form = inject_1<FormGroup>(PASSWORD_FORM);
  }

  class Page extends BasePage<TestComponent> {
    get password() {
      return this.query<HTMLInputElement>('#password');
    }

    set passwordValue(value: string) {
      changeInputValue(this.fixture, '#password', value);
    }

    set repeatedPasswordValue(value: string) {
      changeInputValue(this.fixture, '#validatePassword', value);
    }

    get submitButton() {
      return this.query<HTMLButtonElement>('button[type="submit"]');
    }

    get inputErrors() {
      return this.queryAll('.govuk-error-message .govuk-\\!-display-block').map((anchor) => anchor.textContent.trim());
    }
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [ForgotPasswordService],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TestComponent);
    component = fixture.debugElement.query(By.directive(PasswordComponent)).componentInstance;
    page = new Page(fixture);
    validatePasswordSpy = vi
      .spyOn(TestBed.inject(ForgotPasswordService), 'validatePassword')
      .mockReturnValue(of({ valid: true }) as any);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should require the password', () => {
    page.passwordValue = '';
    page.repeatedPasswordValue = '';

    expect(page.inputErrors).toEqual([]);
    expect(component.formGroupDirective.form.get('password').errors.required).toBeTruthy();
    expect(component.formGroupDirective.form.get('password').errors.required).toEqual('Please enter your password');

    page.submitButton.click();
    fixture.detectChanges();

    expect(page.inputErrors).toEqual(['Error: Please enter your password', 'Error: Re-enter your password']);
  });

  it('should not accept a password shorter than the minimum length', () => {
    validatePasswordSpy.mockReturnValue(
      of({
        valid: false,
        errors: [{ code: 'INVALID_MIN_LENGTH', message: 'Password must be at least 12 characters.' }],
      }) as any,
    );

    page.passwordValue = '12345678';
    page.repeatedPasswordValue = '12345678';
    page.submitButton.click();
    fixture.detectChanges();

    expect(validatePasswordSpy).toHaveBeenCalledWith({ password: '12345678' });
    expect(page.inputErrors).toEqual(['Error: Password must be 12 characters or more']);
  });

  it('should require the passwords to match', () => {
    page.passwordValue = 'ThisIsAStrongP@ssw0rd';
    page.repeatedPasswordValue = 'ThisIsAStrongP@ssw0rd1';

    page.submitButton.click();
    fixture.detectChanges();

    expect(component.formGroupDirective.form.errors.notEquivalent).toEqual(
      'Password and re-typed password do not match. Please enter both passwords again',
    );
    expect(page.inputErrors).toEqual([]);
  });

  it('should not accept a blacklisted password', () => {
    validatePasswordSpy.mockReturnValue(
      of({
        valid: false,
        errors: [
          {
            code: 'BLACKLISTED',
            message: 'Password contains a commonly used or prohibited word or pattern.',
          },
        ],
      }) as any,
    );

    page.passwordValue = 'ThisIsAStrongP@ssw0rd';
    page.repeatedPasswordValue = 'ThisIsAStrongP@ssw0rd';
    page.submitButton.click();
    fixture.detectChanges();

    expect(validatePasswordSpy).toHaveBeenCalledWith({ password: 'ThisIsAStrongP@ssw0rd' });
    expect(page.inputErrors).toEqual(['Error: Password contains a commonly used or prohibited word or pattern.']);
  });
});
