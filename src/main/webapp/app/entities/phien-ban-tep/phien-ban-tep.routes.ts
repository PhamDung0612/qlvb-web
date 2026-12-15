import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import PhienBanTepResolve from './route/phien-ban-tep-routing-resolve.service';

const phienBanTepRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/phien-ban-tep').then(m => m.PhienBanTep),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/phien-ban-tep-detail').then(m => m.PhienBanTepDetail),
    resolve: {
      phienBanTep: PhienBanTepResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/phien-ban-tep-update').then(m => m.PhienBanTepUpdate),
    resolve: {
      phienBanTep: PhienBanTepResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/phien-ban-tep-update').then(m => m.PhienBanTepUpdate),
    resolve: {
      phienBanTep: PhienBanTepResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default phienBanTepRoute;
