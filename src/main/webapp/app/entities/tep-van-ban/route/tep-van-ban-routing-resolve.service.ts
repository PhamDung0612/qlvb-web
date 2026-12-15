import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { TepVanBanService } from '../service/tep-van-ban.service';
import { ITepVanBan } from '../tep-van-ban.model';

const tepVanBanResolve = (route: ActivatedRouteSnapshot): Observable<null | ITepVanBan> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(TepVanBanService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default tepVanBanResolve;
