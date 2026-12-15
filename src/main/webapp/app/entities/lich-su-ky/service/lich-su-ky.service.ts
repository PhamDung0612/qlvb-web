import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ILichSuKy, NewLichSuKy } from '../lich-su-ky.model';

export type PartialUpdateLichSuKy = Partial<ILichSuKy> & Pick<ILichSuKy, 'id'>;

type RestOf<T extends ILichSuKy | NewLichSuKy> = Omit<T, 'thoiGian'> & {
  thoiGian?: string | null;
};

export type RestLichSuKy = RestOf<ILichSuKy>;

export type NewRestLichSuKy = RestOf<NewLichSuKy>;

export type PartialUpdateRestLichSuKy = RestOf<PartialUpdateLichSuKy>;

@Injectable()
export class LichSuKiesService {
  readonly lichSuKiesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly lichSuKiesResource = httpResource<RestLichSuKy[]>(() => {
    const params = this.lichSuKiesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of lichSuKy that have been fetched. It is updated when the lichSuKiesResource emits a new value.
   * In case of error while fetching the lichSuKies, the signal is set to an empty array.
   */
  readonly lichSuKies = computed(() =>
    (this.lichSuKiesResource.hasValue() ? this.lichSuKiesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/lich-su-kies');

  protected convertValueFromServer(restLichSuKy: RestLichSuKy): ILichSuKy {
    return {
      ...restLichSuKy,
      thoiGian: restLichSuKy.thoiGian ? dayjs(restLichSuKy.thoiGian) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class LichSuKyService extends LichSuKiesService {
  protected readonly http = inject(HttpClient);

  create(lichSuKy: NewLichSuKy): Observable<ILichSuKy> {
    const copy = this.convertValueFromClient(lichSuKy);
    return this.http.post<RestLichSuKy>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(lichSuKy: ILichSuKy): Observable<ILichSuKy> {
    const copy = this.convertValueFromClient(lichSuKy);
    return this.http
      .put<RestLichSuKy>(`${this.resourceUrl}/${encodeURIComponent(this.getLichSuKyIdentifier(lichSuKy))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(lichSuKy: PartialUpdateLichSuKy): Observable<ILichSuKy> {
    const copy = this.convertValueFromClient(lichSuKy);
    return this.http
      .patch<RestLichSuKy>(`${this.resourceUrl}/${encodeURIComponent(this.getLichSuKyIdentifier(lichSuKy))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ILichSuKy> {
    return this.http
      .get<RestLichSuKy>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ILichSuKy[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestLichSuKy[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getLichSuKyIdentifier(lichSuKy: Pick<ILichSuKy, 'id'>): number {
    return lichSuKy.id;
  }

  compareLichSuKy(o1: Pick<ILichSuKy, 'id'> | null, o2: Pick<ILichSuKy, 'id'> | null): boolean {
    return o1 && o2 ? this.getLichSuKyIdentifier(o1) === this.getLichSuKyIdentifier(o2) : o1 === o2;
  }

  addLichSuKyToCollectionIfMissing<Type extends Pick<ILichSuKy, 'id'>>(
    lichSuKyCollection: Type[],
    ...lichSuKiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const lichSuKies: Type[] = lichSuKiesToCheck.filter(isPresent);
    if (lichSuKies.length > 0) {
      const lichSuKyCollectionIdentifiers = lichSuKyCollection.map(lichSuKyItem => this.getLichSuKyIdentifier(lichSuKyItem));
      const lichSuKiesToAdd = lichSuKies.filter(lichSuKyItem => {
        const lichSuKyIdentifier = this.getLichSuKyIdentifier(lichSuKyItem);
        if (lichSuKyCollectionIdentifiers.includes(lichSuKyIdentifier)) {
          return false;
        }
        lichSuKyCollectionIdentifiers.push(lichSuKyIdentifier);
        return true;
      });
      return [...lichSuKiesToAdd, ...lichSuKyCollection];
    }
    return lichSuKyCollection;
  }

  protected convertValueFromClient<T extends ILichSuKy | NewLichSuKy | PartialUpdateLichSuKy>(lichSuKy: T): RestOf<T> {
    return {
      ...lichSuKy,
      thoiGian: lichSuKy.thoiGian?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestLichSuKy): ILichSuKy {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestLichSuKy[]): ILichSuKy[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
