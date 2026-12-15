import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import NguoiKyResolve from './route/nguoi-ky-routing-resolve.service';

const nguoiKyRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/nguoi-ky').then(m => m.NguoiKy),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/nguoi-ky-detail').then(m => m.NguoiKyDetail),
    resolve: {
      nguoiKy: NguoiKyResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/nguoi-ky-update').then(m => m.NguoiKyUpdate),
    resolve: {
      nguoiKy: NguoiKyResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/nguoi-ky-update').then(m => m.NguoiKyUpdate),
    resolve: {
      nguoiKy: NguoiKyResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default nguoiKyRoute;
