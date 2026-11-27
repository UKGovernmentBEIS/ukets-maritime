import { Routes } from '@angular/router';

export const DATA_SUPPLIER_ROUTES: Routes = [
  {
    path: 'appoint',
    title: 'Appoint a data supplier',
    loadComponent: () =>
      import('@accounts/containers/data-supplier/data-supplier-appoint').then((c) => c.DataSupplierAppointComponent),
  },
  {
    path: 'replace',
    title: 'Replace or remove a data supplier',
    loadComponent: () =>
      import('@accounts/containers/data-supplier/data-supplier-appoint').then((c) => c.DataSupplierAppointComponent),
  },
  {
    path: 'appoint-success',
    title: 'You have successfully appointed a data supplier',
    loadComponent: () =>
      import('@accounts/containers/data-supplier/data-supplier-appoint-success').then(
        (c) => c.DataSupplierAppointSuccessComponent,
      ),
  },
  {
    path: 'unappoint-success',
    title: 'Data supplier successfully removed',
    loadComponent: () =>
      import('@accounts/containers/data-supplier/data-supplier-unappoint-success').then(
        (c) => c.DataSupplierUnappointSuccessComponent,
      ),
  },
];
