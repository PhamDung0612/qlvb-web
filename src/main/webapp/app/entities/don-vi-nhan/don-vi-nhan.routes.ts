import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import DonViNhanResolve from './route/don-vi-nhan-routing-resolve.service';

const donViNhanRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/don-vi-nhan').then(m => m.DonViNhan),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/don-vi-nhan-detail').then(m => m.DonViNhanDetail),
    resolve: {
      donViNhan: DonViNhanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/don-vi-nhan-update').then(m => m.DonViNhanUpdate),
    resolve: {
      donViNhan: DonViNhanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/don-vi-nhan-update').then(m => m.DonViNhanUpdate),
    resolve: {
      donViNhan: DonViNhanResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default donViNhanRoute;
