import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ChucVuResolve from './route/chuc-vu-routing-resolve.service';

const chucVuRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/chuc-vu').then(m => m.ChucVu),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/chuc-vu-detail').then(m => m.ChucVuDetail),
    resolve: {
      chucVu: ChucVuResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/chuc-vu-update').then(m => m.ChucVuUpdate),
    resolve: {
      chucVu: ChucVuResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/chuc-vu-update').then(m => m.ChucVuUpdate),
    resolve: {
      chucVu: ChucVuResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default chucVuRoute;
