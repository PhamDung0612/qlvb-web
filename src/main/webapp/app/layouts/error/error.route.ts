import { Routes } from '@angular/router';

// nạp sẵn (không lazy): lúc mất mạng vẫn hiện được trang báo mất kết nối
import ErrorPage from './error';

export const errorRoute: Routes = [
  {
    path: 'error',
    component: ErrorPage,
    title: 'error.title',
  },
  {
    path: 'accessdenied',
    component: ErrorPage,
    data: {
      errorMessage: 'error.http.403',
    },
    title: 'error.title',
  },
  {
    path: '404',
    component: ErrorPage,
    data: {
      errorMessage: 'error.http.404',
    },
    title: 'error.title',
  },
  {
    path: '**',
    redirectTo: '/404',
  },
];
