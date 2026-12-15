import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import SoVanBanResolve from './route/so-van-ban-routing-resolve.service';

const soVanBanRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/so-van-ban').then(m => m.SoVanBan),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/so-van-ban-detail').then(m => m.SoVanBanDetail),
    resolve: {
      soVanBan: SoVanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/so-van-ban-update').then(m => m.SoVanBanUpdate),
    resolve: {
      soVanBan: SoVanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/so-van-ban-update').then(m => m.SoVanBanUpdate),
    resolve: {
      soVanBan: SoVanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default soVanBanRoute;
