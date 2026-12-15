import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IDonViNhan } from '../don-vi-nhan.model';
import { DonViNhanService } from '../service/don-vi-nhan.service';

const donViNhanResolve = (route: ActivatedRouteSnapshot): Observable<null | IDonViNhan> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(DonViNhanService);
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

export default donViNhanResolve;
