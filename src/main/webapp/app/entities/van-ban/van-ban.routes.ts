import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import VanBanResolve from './route/van-ban-routing-resolve.service';

const vanBanRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/van-ban').then(m => m.VanBan),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/van-ban-detail').then(m => m.VanBanDetail),
    resolve: {
      vanBan: VanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/van-ban-update').then(m => m.VanBanUpdate),
    resolve: {
      vanBan: VanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/van-ban-update').then(m => m.VanBanUpdate),
    resolve: {
      vanBan: VanBanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default vanBanRoute;
