import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { BasePage } from '@netz/common/testing';

import { DataSupplierUnappointSuccessComponent } from '@accounts/containers/data-supplier/data-supplier-unappoint-success';

describe('DataSupplierUnappointSuccessComponent', () => {
  let component: DataSupplierUnappointSuccessComponent;
  let fixture: ComponentFixture<DataSupplierUnappointSuccessComponent>;
  let page: BasePage<DataSupplierUnappointSuccessComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DataSupplierUnappointSuccessComponent],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(DataSupplierUnappointSuccessComponent);
    component = fixture.componentInstance;
    page = new BasePage(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display the confirmation panel and next steps', () => {
    expect(page.heading1.textContent.trim()).toEqual('Data supplier successfully removed');
    expect(page.query<HTMLHeadingElement>('h3').textContent.trim()).toEqual('What happens next');
    expect(page.paragraph.textContent.trim()).toEqual(
      'You can appoint a data supplier in the users and contacts section of your account.',
    );
  });

  it('should display the return link to the users section', () => {
    const link = page.query<HTMLAnchorElement>('a');

    expect(link.textContent.trim()).toEqual('Return to: Users, contacts and verifiers page');
    expect(link.getAttribute('href')).toEqual('/#users');
  });
});
