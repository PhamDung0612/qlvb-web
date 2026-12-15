import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority } from 'app/shared/jhipster/constants';

import { errorRoute } from './layouts/error/error.route';

const routes: Routes = [
  {
    path: '',
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./qlvb/qlvb.routes'),
  },
  {
    path: 'admin',
    data: {
      authorities: [Authority.ADMIN],
    },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./admin/admin.routes'),
  },
  {
    path: 'account',
    loadChildren: () => import('./account/account.route'),
  },
  {
    path: 'login',
    loadComponent: () => import('./login/login'),
    title: 'login.title',
  },
  {
    // màn CRUD quản trị (sinh từ JDL) chỉ cho quản trị hệ thống
    path: '',
    loadChildren: () => import('./entities/entity.routes'),
    canActivate: [UserRouteAccessService],
    data: { authorities: [Authority.ADMIN] },
  },
  ...errorRoute,
];

export default routes;
