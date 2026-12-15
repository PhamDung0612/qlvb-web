import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import LuanChuyenResolve from './route/luan-chuyen-routing-resolve.service';

const luanChuyenRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/luan-chuyen').then(m => m.LuanChuyen),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/luan-chuyen-detail').then(m => m.LuanChuyenDetail),
    resolve: {
      luanChuyen: LuanChuyenResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/luan-chuyen-update').then(m => m.LuanChuyenUpdate),
    resolve: {
      luanChuyen: LuanChuyenResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/luan-chuyen-update').then(m => m.LuanChuyenUpdate),
    resolve: {
      luanChuyen: LuanChuyenResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default luanChuyenRoute;
