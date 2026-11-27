import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomReportsCategoryDefinitionsComponent } from '@mi-reports/custom-reports/custom-reports-category-definitions/custom-reports-category-definitions.component';

describe('CustomReportsCategoryDefinitionsComponent', () => {
  let fixture: ComponentFixture<CustomReportsCategoryDefinitionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CustomReportsCategoryDefinitionsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(CustomReportsCategoryDefinitionsComponent);
    await fixture.whenStable();
  });

  it('should display the heading and all category definitions', () => {
    const element: HTMLElement = fixture.nativeElement;

    expect(element.querySelector('h1').textContent.trim()).toEqual('Category definitions');
    expect(Array.from(element.querySelectorAll('h3')).map((h) => h.textContent.trim())).toEqual([
      'Workflow submission status',
      'Financial',
      'Management',
      'Compliance',
      'Reconciliation',
      'Users and contacts',
    ]);
  });
});
