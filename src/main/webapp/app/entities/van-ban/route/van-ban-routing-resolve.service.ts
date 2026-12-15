import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { VanBanService } from '../service/van-ban.service';
import { IVanBan } from '../van-ban.model';

const vanBanResolve = (route: ActivatedRouteSnapshot): Observable<null | IVanBan> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(VanBanService);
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

export default vanBanResolve;
