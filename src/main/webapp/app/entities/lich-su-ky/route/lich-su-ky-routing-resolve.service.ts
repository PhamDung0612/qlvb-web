import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { ILichSuKy } from '../lich-su-ky.model';
import { LichSuKyService } from '../service/lich-su-ky.service';

const lichSuKyResolve = (route: ActivatedRouteSnapshot): Observable<null | ILichSuKy> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(LichSuKyService);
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

export default lichSuKyResolve;
