import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ILuanChuyen, NewLuanChuyen } from '../luan-chuyen.model';

export type PartialUpdateLuanChuyen = Partial<ILuanChuyen> & Pick<ILuanChuyen, 'id'>;

type RestOf<T extends ILuanChuyen | NewLuanChuyen> = Omit<T, 'thoiGian' | 'thoiGianXem' | 'thoiGianXuLy'> & {
  thoiGian?: string | null;
  thoiGianXem?: string | null;
  thoiGianXuLy?: string | null;
};

export type RestLuanChuyen = RestOf<ILuanChuyen>;

export type NewRestLuanChuyen = RestOf<NewLuanChuyen>;

export type PartialUpdateRestLuanChuyen = RestOf<PartialUpdateLuanChuyen>;

@Injectable()
export class LuanChuyensService {
  readonly luanChuyensParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly luanChuyensResource = httpResource<RestLuanChuyen[]>(() => {
    const params = this.luanChuyensParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of luanChuyen that have been fetched. It is updated when the luanChuyensResource emits a new value.
   * In case of error while fetching the luanChuyens, the signal is set to an empty array.
   */
  readonly luanChuyens = computed(() =>
    (this.luanChuyensResource.hasValue() ? this.luanChuyensResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/luan-chuyens');

  protected convertValueFromServer(restLuanChuyen: RestLuanChuyen): ILuanChuyen {
    return {
      ...restLuanChuyen,
      thoiGian: restLuanChuyen.thoiGian ? dayjs(restLuanChuyen.thoiGian) : undefined,
      thoiGianXem: restLuanChuyen.thoiGianXem ? dayjs(restLuanChuyen.thoiGianXem) : undefined,
      thoiGianXuLy: restLuanChuyen.thoiGianXuLy ? dayjs(restLuanChuyen.thoiGianXuLy) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class LuanChuyenService extends LuanChuyensService {
  protected readonly http = inject(HttpClient);

  create(luanChuyen: NewLuanChuyen): Observable<ILuanChuyen> {
    const copy = this.convertValueFromClient(luanChuyen);
    return this.http.post<RestLuanChuyen>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(luanChuyen: ILuanChuyen): Observable<ILuanChuyen> {
    const copy = this.convertValueFromClient(luanChuyen);
    return this.http
      .put<RestLuanChuyen>(`${this.resourceUrl}/${encodeURIComponent(this.getLuanChuyenIdentifier(luanChuyen))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(luanChuyen: PartialUpdateLuanChuyen): Observable<ILuanChuyen> {
    const copy = this.convertValueFromClient(luanChuyen);
    return this.http
      .patch<RestLuanChuyen>(`${this.resourceUrl}/${encodeURIComponent(this.getLuanChuyenIdentifier(luanChuyen))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ILuanChuyen> {
    return this.http
      .get<RestLuanChuyen>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ILuanChuyen[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestLuanChuyen[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getLuanChuyenIdentifier(luanChuyen: Pick<ILuanChuyen, 'id'>): number {
    return luanChuyen.id;
  }

  compareLuanChuyen(o1: Pick<ILuanChuyen, 'id'> | null, o2: Pick<ILuanChuyen, 'id'> | null): boolean {
    return o1 && o2 ? this.getLuanChuyenIdentifier(o1) === this.getLuanChuyenIdentifier(o2) : o1 === o2;
  }

  addLuanChuyenToCollectionIfMissing<Type extends Pick<ILuanChuyen, 'id'>>(
    luanChuyenCollection: Type[],
    ...luanChuyensToCheck: (Type | null | undefined)[]
  ): Type[] {
    const luanChuyens: Type[] = luanChuyensToCheck.filter(isPresent);
    if (luanChuyens.length > 0) {
      const luanChuyenCollectionIdentifiers = luanChuyenCollection.map(luanChuyenItem => this.getLuanChuyenIdentifier(luanChuyenItem));
      const luanChuyensToAdd = luanChuyens.filter(luanChuyenItem => {
        const luanChuyenIdentifier = this.getLuanChuyenIdentifier(luanChuyenItem);
        if (luanChuyenCollectionIdentifiers.includes(luanChuyenIdentifier)) {
          return false;
        }
        luanChuyenCollectionIdentifiers.push(luanChuyenIdentifier);
        return true;
      });
      return [...luanChuyensToAdd, ...luanChuyenCollection];
    }
    return luanChuyenCollection;
  }

  protected convertValueFromClient<T extends ILuanChuyen | NewLuanChuyen | PartialUpdateLuanChuyen>(luanChuyen: T): RestOf<T> {
    return {
      ...luanChuyen,
      thoiGian: luanChuyen.thoiGian?.toJSON() ?? null,
      thoiGianXem: luanChuyen.thoiGianXem?.toJSON() ?? null,
      thoiGianXuLy: luanChuyen.thoiGianXuLy?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestLuanChuyen): ILuanChuyen {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestLuanChuyen[]): ILuanChuyen[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
