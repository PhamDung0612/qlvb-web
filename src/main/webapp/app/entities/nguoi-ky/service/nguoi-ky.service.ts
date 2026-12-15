import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { INguoiKy, NewNguoiKy } from '../nguoi-ky.model';

export type PartialUpdateNguoiKy = Partial<INguoiKy> & Pick<INguoiKy, 'id'>;

type RestOf<T extends INguoiKy | NewNguoiKy> = Omit<T, 'thoiGianThietLap' | 'thoiGianKy'> & {
  thoiGianThietLap?: string | null;
  thoiGianKy?: string | null;
};

export type RestNguoiKy = RestOf<INguoiKy>;

export type NewRestNguoiKy = RestOf<NewNguoiKy>;

export type PartialUpdateRestNguoiKy = RestOf<PartialUpdateNguoiKy>;

@Injectable()
export class NguoiKiesService {
  readonly nguoiKiesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly nguoiKiesResource = httpResource<RestNguoiKy[]>(() => {
    const params = this.nguoiKiesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of nguoiKy that have been fetched. It is updated when the nguoiKiesResource emits a new value.
   * In case of error while fetching the nguoiKies, the signal is set to an empty array.
   */
  readonly nguoiKies = computed(() =>
    (this.nguoiKiesResource.hasValue() ? this.nguoiKiesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/nguoi-kies');

  protected convertValueFromServer(restNguoiKy: RestNguoiKy): INguoiKy {
    return {
      ...restNguoiKy,
      thoiGianThietLap: restNguoiKy.thoiGianThietLap ? dayjs(restNguoiKy.thoiGianThietLap) : undefined,
      thoiGianKy: restNguoiKy.thoiGianKy ? dayjs(restNguoiKy.thoiGianKy) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class NguoiKyService extends NguoiKiesService {
  protected readonly http = inject(HttpClient);

  create(nguoiKy: NewNguoiKy): Observable<INguoiKy> {
    const copy = this.convertValueFromClient(nguoiKy);
    return this.http.post<RestNguoiKy>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(nguoiKy: INguoiKy): Observable<INguoiKy> {
    const copy = this.convertValueFromClient(nguoiKy);
    return this.http
      .put<RestNguoiKy>(`${this.resourceUrl}/${encodeURIComponent(this.getNguoiKyIdentifier(nguoiKy))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(nguoiKy: PartialUpdateNguoiKy): Observable<INguoiKy> {
    const copy = this.convertValueFromClient(nguoiKy);
    return this.http
      .patch<RestNguoiKy>(`${this.resourceUrl}/${encodeURIComponent(this.getNguoiKyIdentifier(nguoiKy))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<INguoiKy> {
    return this.http
      .get<RestNguoiKy>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<INguoiKy[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestNguoiKy[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getNguoiKyIdentifier(nguoiKy: Pick<INguoiKy, 'id'>): number {
    return nguoiKy.id;
  }

  compareNguoiKy(o1: Pick<INguoiKy, 'id'> | null, o2: Pick<INguoiKy, 'id'> | null): boolean {
    return o1 && o2 ? this.getNguoiKyIdentifier(o1) === this.getNguoiKyIdentifier(o2) : o1 === o2;
  }

  addNguoiKyToCollectionIfMissing<Type extends Pick<INguoiKy, 'id'>>(
    nguoiKyCollection: Type[],
    ...nguoiKiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const nguoiKies: Type[] = nguoiKiesToCheck.filter(isPresent);
    if (nguoiKies.length > 0) {
      const nguoiKyCollectionIdentifiers = nguoiKyCollection.map(nguoiKyItem => this.getNguoiKyIdentifier(nguoiKyItem));
      const nguoiKiesToAdd = nguoiKies.filter(nguoiKyItem => {
        const nguoiKyIdentifier = this.getNguoiKyIdentifier(nguoiKyItem);
        if (nguoiKyCollectionIdentifiers.includes(nguoiKyIdentifier)) {
          return false;
        }
        nguoiKyCollectionIdentifiers.push(nguoiKyIdentifier);
        return true;
      });
      return [...nguoiKiesToAdd, ...nguoiKyCollection];
    }
    return nguoiKyCollection;
  }

  protected convertValueFromClient<T extends INguoiKy | NewNguoiKy | PartialUpdateNguoiKy>(nguoiKy: T): RestOf<T> {
    return {
      ...nguoiKy,
      thoiGianThietLap: nguoiKy.thoiGianThietLap?.toJSON() ?? null,
      thoiGianKy: nguoiKy.thoiGianKy?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestNguoiKy): INguoiKy {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestNguoiKy[]): INguoiKy[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
