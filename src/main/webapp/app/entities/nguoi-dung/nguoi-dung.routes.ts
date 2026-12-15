import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import NguoiDungResolve from './route/nguoi-dung-routing-resolve.service';

const nguoiDungRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/nguoi-dung').then(m => m.NguoiDung),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/nguoi-dung-detail').then(m => m.NguoiDungDetail),
    resolve: {
      nguoiDung: NguoiDungResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/nguoi-dung-update').then(m => m.NguoiDungUpdate),
    resolve: {
      nguoiDung: NguoiDungResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/nguoi-dung-update').then(m => m.NguoiDungUpdate),
    resolve: {
      nguoiDung: NguoiDungResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default nguoiDungRoute;
