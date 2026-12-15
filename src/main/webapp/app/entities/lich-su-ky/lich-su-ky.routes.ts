import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import LichSuKyResolve from './route/lich-su-ky-routing-resolve.service';

const lichSuKyRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/lich-su-ky').then(m => m.LichSuKy),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/lich-su-ky-detail').then(m => m.LichSuKyDetail),
    resolve: {
      lichSuKy: LichSuKyResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/lich-su-ky-update').then(m => m.LichSuKyUpdate),
    resolve: {
      lichSuKy: LichSuKyResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/lich-su-ky-update').then(m => m.LichSuKyUpdate),
    resolve: {
      lichSuKy: LichSuKyResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default lichSuKyRoute;
