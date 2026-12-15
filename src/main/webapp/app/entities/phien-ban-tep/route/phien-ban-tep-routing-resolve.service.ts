import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IPhienBanTep } from '../phien-ban-tep.model';
import { PhienBanTepService } from '../service/phien-ban-tep.service';

const phienBanTepResolve = (route: ActivatedRouteSnapshot): Observable<null | IPhienBanTep> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(PhienBanTepService);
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

export default phienBanTepResolve;
