import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IChungThuSo, NewChungThuSo } from '../chung-thu-so.model';

export type PartialUpdateChungThuSo = Partial<IChungThuSo> & Pick<IChungThuSo, 'id'>;

type RestOf<T extends IChungThuSo | NewChungThuSo> = Omit<T, 'hieuLucTu' | 'hieuLucDen'> & {
  hieuLucTu?: string | null;
  hieuLucDen?: string | null;
};

export type RestChungThuSo = RestOf<IChungThuSo>;

export type NewRestChungThuSo = RestOf<NewChungThuSo>;

export type PartialUpdateRestChungThuSo = RestOf<PartialUpdateChungThuSo>;

@Injectable()
export class ChungThuSosService {
  readonly chungThuSosParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly chungThuSosResource = httpResource<RestChungThuSo[]>(() => {
    const params = this.chungThuSosParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of chungThuSo that have been fetched. It is updated when the chungThuSosResource emits a new value.
   * In case of error while fetching the chungThuSos, the signal is set to an empty array.
   */
  readonly chungThuSos = computed(() =>
    (this.chungThuSosResource.hasValue() ? this.chungThuSosResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/chung-thu-sos');

  protected convertValueFromServer(restChungThuSo: RestChungThuSo): IChungThuSo {
    return {
      ...restChungThuSo,
      hieuLucTu: restChungThuSo.hieuLucTu ? dayjs(restChungThuSo.hieuLucTu) : undefined,
      hieuLucDen: restChungThuSo.hieuLucDen ? dayjs(restChungThuSo.hieuLucDen) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class ChungThuSoService extends ChungThuSosService {
  protected readonly http = inject(HttpClient);

  create(chungThuSo: NewChungThuSo): Observable<IChungThuSo> {
    const copy = this.convertValueFromClient(chungThuSo);
    return this.http.post<RestChungThuSo>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(chungThuSo: IChungThuSo): Observable<IChungThuSo> {
    const copy = this.convertValueFromClient(chungThuSo);
    return this.http
      .put<RestChungThuSo>(`${this.resourceUrl}/${encodeURIComponent(this.getChungThuSoIdentifier(chungThuSo))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(chungThuSo: PartialUpdateChungThuSo): Observable<IChungThuSo> {
    const copy = this.convertValueFromClient(chungThuSo);
    return this.http
      .patch<RestChungThuSo>(`${this.resourceUrl}/${encodeURIComponent(this.getChungThuSoIdentifier(chungThuSo))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IChungThuSo> {
    return this.http
      .get<RestChungThuSo>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IChungThuSo[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestChungThuSo[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getChungThuSoIdentifier(chungThuSo: Pick<IChungThuSo, 'id'>): number {
    return chungThuSo.id;
  }

  compareChungThuSo(o1: Pick<IChungThuSo, 'id'> | null, o2: Pick<IChungThuSo, 'id'> | null): boolean {
    return o1 && o2 ? this.getChungThuSoIdentifier(o1) === this.getChungThuSoIdentifier(o2) : o1 === o2;
  }

  addChungThuSoToCollectionIfMissing<Type extends Pick<IChungThuSo, 'id'>>(
    chungThuSoCollection: Type[],
    ...chungThuSosToCheck: (Type | null | undefined)[]
  ): Type[] {
    const chungThuSos: Type[] = chungThuSosToCheck.filter(isPresent);
    if (chungThuSos.length > 0) {
      const chungThuSoCollectionIdentifiers = chungThuSoCollection.map(chungThuSoItem => this.getChungThuSoIdentifier(chungThuSoItem));
      const chungThuSosToAdd = chungThuSos.filter(chungThuSoItem => {
        const chungThuSoIdentifier = this.getChungThuSoIdentifier(chungThuSoItem);
        if (chungThuSoCollectionIdentifiers.includes(chungThuSoIdentifier)) {
          return false;
        }
        chungThuSoCollectionIdentifiers.push(chungThuSoIdentifier);
        return true;
      });
      return [...chungThuSosToAdd, ...chungThuSoCollection];
    }
    return chungThuSoCollection;
  }

  protected convertValueFromClient<T extends IChungThuSo | NewChungThuSo | PartialUpdateChungThuSo>(chungThuSo: T): RestOf<T> {
    return {
      ...chungThuSo,
      hieuLucTu: chungThuSo.hieuLucTu?.toJSON() ?? null,
      hieuLucDen: chungThuSo.hieuLucDen?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestChungThuSo): IChungThuSo {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestChungThuSo[]): IChungThuSo[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
