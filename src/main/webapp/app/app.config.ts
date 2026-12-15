import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, LOCALE_ID, inject } from '@angular/core';
import { Title } from '@angular/platform-browser';
import {
  NavigationError,
  Router,
  RouterFeatures,
  TitleStrategy,
  provideRouter,
  withComponentInputBinding,
  withDebugTracing,
  withNavigationErrorHandler,
} from '@angular/router';
import { provideServiceWorker } from '@angular/service-worker';

import { NgbDateAdapter } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { environment } from 'environments/environment';

import { authExpiredInterceptor } from 'app/core/interceptor/auth-expired.interceptor';
import { authInterceptor } from 'app/core/interceptor/auth.interceptor';
import { errorHandlerInterceptor } from 'app/core/interceptor/error-handler.interceptor';
import { notificationInterceptor } from 'app/core/interceptor/notification.interceptor';

import './config/dayjs';
import { provideTranslation } from 'app/shared/language/translation.provider';

import { AppPageTitleStrategy } from './app-page-title-strategy';
import { hienMatKetNoi } from './mat-ket-noi';
import routes from './app.routes';
import { NgbDateDayjsAdapter } from './config/datepicker-adapter';

/** Lỗi do không tới được máy chủ: HTTP status 0, 502–504 qua Cloudflare, hoặc không tải được tệp JS của trang. */
function laLoiMang(err: any): boolean {
  const st = err?.status;
  const msg = String(err?.message ?? '');
  return st === 0 || st === 502 || st === 503 || st === 504 || /dynamically imported module|Loading chunk|ChunkLoadError|Failed to fetch/i.test(msg);
}

const routerFeatures: RouterFeatures[] = [
  withComponentInputBinding(),
  withNavigationErrorHandler((e: NavigationError) => {
    const router = inject(Router);
    if (e.error.status === 403) {
      router.navigate(['/accessdenied']);
    } else if (e.error.status === 404) {
      router.navigate(['/404']);
    } else if (e.error.status === 401) {
      router.navigate(['/login']);
    } else if (laLoiMang(e.error)) {
      // mạng rớt (đường hầm / Wi-Fi chập chờn): không đá sang trang lỗi chung mà báo mất kết nối, có mạng lại thì tự tải lại
      // không điều hướng sang trang lỗi: lúc mất mạng router cũng không tải được nhánh route nào
      hienMatKetNoi(e.url);
    } else {
      router.navigate(['/error']);
    }
  }),
];
if (environment.DEBUG_INFO_ENABLED) {
  routerFeatures.push(withDebugTracing());
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideTranslation(),
    provideRouter(routes, ...routerFeatures),
    // Set this to true to enable service worker (PWA)
    provideServiceWorker('ngsw-worker.js', { enabled: false }),
    provideHttpClient(withInterceptors([authInterceptor, authExpiredInterceptor, errorHandlerInterceptor, notificationInterceptor])),
    Title,
    { provide: LOCALE_ID, useValue: 'vi' },
    { provide: NgbDateAdapter, useClass: NgbDateDayjsAdapter },
    { provide: TitleStrategy, useClass: AppPageTitleStrategy },
  ],
};
