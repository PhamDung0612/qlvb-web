import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import DonViResolve from './route/don-vi-routing-resolve.service';

const donViRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/don-vi').then(m => m.DonVi),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/don-vi-detail').then(m => m.DonViDetail),
    resolve: {
      donVi: DonViResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/don-vi-update').then(m => m.DonViUpdate),
    resolve: {
      donVi: DonViResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/don-vi-update').then(m => m.DonViUpdate),
    resolve: {
      donVi: DonViResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default donViRoute;
