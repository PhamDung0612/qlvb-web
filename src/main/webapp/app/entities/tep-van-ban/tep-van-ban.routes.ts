import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import TepVanBanResolve from './route/tep-van-ban-routing-resolve.service';

const tepVanBanRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/tep-van-ban').then(m => m.TepVanBan),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/tep-van-ban-detail').then(m => m.TepVanBanDetail),
    resolve: {
      tepVanBan: TepVanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/tep-van-ban-update').then(m => m.TepVanBanUpdate),
    resolve: {
      tepVanBan: TepVanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/tep-van-ban-update').then(m => m.TepVanBanUpdate),
    resolve: {
      tepVanBan: TepVanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default tepVanBanRoute;
