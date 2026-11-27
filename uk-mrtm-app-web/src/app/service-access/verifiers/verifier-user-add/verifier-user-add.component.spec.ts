import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';

import { ActivatedRouteStub, BasePage } from '@netz/common/testing';

import { VerifierUserAddComponent } from '@service-access/verifiers/verifier-user-add';

describe('VerifierUserAddComponent', () => {
  let fixture: ComponentFixture<VerifierUserAddComponent>;
  let page: Page;

  class Page extends BasePage<VerifierUserAddComponent> {
    get caption(): string {
      return this.query('.govuk-caption-l, .govuk-caption-xl, .govuk-caption-m')?.textContent.trim();
    }

    get emailHint(): string {
      return this.query('#email-hint')?.textContent.trim();
    }
  }

  const createComponent = (userType: string) => {
    TestBed.configureTestingModule({
      imports: [VerifierUserAddComponent],
      providers: [provideRouter([]), { provide: ActivatedRoute, useValue: new ActivatedRouteStub({ userType }) }],
    });

    fixture = TestBed.createComponent(VerifierUserAddComponent);
    page = new Page(fixture);
    fixture.detectChanges();
  };

  it('should display verifier user details content', () => {
    createComponent('verifier');

    expect(page.caption).toEqual('Add a new user');
    expect(page.heading1.textContent).toContain('Enter verifier user details');
    expect(page.listContents).toEqual([]);
    expect(page.paragraphs.map((p) => p.textContent.trim())).toEqual(
      expect.arrayContaining([
        'This user can verify operator annual emissions reports.',
        'They cannot manage other verifier users or site contacts.',
      ]),
    );
    expect(page.emailHint).toEqual('All system alerts, notices and official communications will be sent by email');
  });

  it('should display verifier admin user details content', () => {
    createComponent('verifier_admin');

    expect(page.caption).toEqual('Add a new user');
    expect(page.heading1.textContent).toContain('Enter verifier admin user details');
    expect(page.listContents).toEqual([
      'manage verifier users',
      'manage site contacts',
      'verify operator annual emissions reports',
    ]);
    expect(page.paragraphs.map((p) => p.textContent.trim())).not.toContain(
      'They cannot manage other verifier users or site contacts.',
    );
  });
});
