import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IChungThuSo } from '../chung-thu-so.model';
import { ChungThuSoService } from '../service/chung-thu-so.service';

const chungThuSoResolve = (route: ActivatedRouteSnapshot): Observable<null | IChungThuSo> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(ChungThuSoService);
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

export default chungThuSoResolve;
