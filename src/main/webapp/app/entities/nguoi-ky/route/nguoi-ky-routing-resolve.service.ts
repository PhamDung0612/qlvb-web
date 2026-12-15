import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { INguoiKy } from '../nguoi-ky.model';
import { NguoiKyService } from '../service/nguoi-ky.service';

const nguoiKyResolve = (route: ActivatedRouteSnapshot): Observable<null | INguoiKy> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(NguoiKyService);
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

export default nguoiKyResolve;
