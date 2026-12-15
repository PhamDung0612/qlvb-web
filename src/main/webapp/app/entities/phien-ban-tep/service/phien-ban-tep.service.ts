import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IPhienBanTep, NewPhienBanTep } from '../phien-ban-tep.model';

export type PartialUpdatePhienBanTep = Partial<IPhienBanTep> & Pick<IPhienBanTep, 'id'>;

type RestOf<T extends IPhienBanTep | NewPhienBanTep> = Omit<T, 'taoLuc'> & {
  taoLuc?: string | null;
};

export type RestPhienBanTep = RestOf<IPhienBanTep>;

export type NewRestPhienBanTep = RestOf<NewPhienBanTep>;

export type PartialUpdateRestPhienBanTep = RestOf<PartialUpdatePhienBanTep>;

@Injectable()
export class PhienBanTepsService {
  readonly phienBanTepsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly phienBanTepsResource = httpResource<RestPhienBanTep[]>(() => {
    const params = this.phienBanTepsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of phienBanTep that have been fetched. It is updated when the phienBanTepsResource emits a new value.
   * In case of error while fetching the phienBanTeps, the signal is set to an empty array.
   */
  readonly phienBanTeps = computed(() =>
    (this.phienBanTepsResource.hasValue() ? this.phienBanTepsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/phien-ban-teps');

  protected convertValueFromServer(restPhienBanTep: RestPhienBanTep): IPhienBanTep {
    return {
      ...restPhienBanTep,
      taoLuc: restPhienBanTep.taoLuc ? dayjs(restPhienBanTep.taoLuc) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class PhienBanTepService extends PhienBanTepsService {
  protected readonly http = inject(HttpClient);

  create(phienBanTep: NewPhienBanTep): Observable<IPhienBanTep> {
    const copy = this.convertValueFromClient(phienBanTep);
    return this.http.post<RestPhienBanTep>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(phienBanTep: IPhienBanTep): Observable<IPhienBanTep> {
    const copy = this.convertValueFromClient(phienBanTep);
    return this.http
      .put<RestPhienBanTep>(`${this.resourceUrl}/${encodeURIComponent(this.getPhienBanTepIdentifier(phienBanTep))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(phienBanTep: PartialUpdatePhienBanTep): Observable<IPhienBanTep> {
    const copy = this.convertValueFromClient(phienBanTep);
    return this.http
      .patch<RestPhienBanTep>(`${this.resourceUrl}/${encodeURIComponent(this.getPhienBanTepIdentifier(phienBanTep))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IPhienBanTep> {
    return this.http
      .get<RestPhienBanTep>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IPhienBanTep[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPhienBanTep[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getPhienBanTepIdentifier(phienBanTep: Pick<IPhienBanTep, 'id'>): number {
    return phienBanTep.id;
  }

  comparePhienBanTep(o1: Pick<IPhienBanTep, 'id'> | null, o2: Pick<IPhienBanTep, 'id'> | null): boolean {
    return o1 && o2 ? this.getPhienBanTepIdentifier(o1) === this.getPhienBanTepIdentifier(o2) : o1 === o2;
  }

  addPhienBanTepToCollectionIfMissing<Type extends Pick<IPhienBanTep, 'id'>>(
    phienBanTepCollection: Type[],
    ...phienBanTepsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const phienBanTeps: Type[] = phienBanTepsToCheck.filter(isPresent);
    if (phienBanTeps.length > 0) {
      const phienBanTepCollectionIdentifiers = phienBanTepCollection.map(phienBanTepItem => this.getPhienBanTepIdentifier(phienBanTepItem));
      const phienBanTepsToAdd = phienBanTeps.filter(phienBanTepItem => {
        const phienBanTepIdentifier = this.getPhienBanTepIdentifier(phienBanTepItem);
        if (phienBanTepCollectionIdentifiers.includes(phienBanTepIdentifier)) {
          return false;
        }
        phienBanTepCollectionIdentifiers.push(phienBanTepIdentifier);
        return true;
      });
      return [...phienBanTepsToAdd, ...phienBanTepCollection];
    }
    return phienBanTepCollection;
  }

  protected convertValueFromClient<T extends IPhienBanTep | NewPhienBanTep | PartialUpdatePhienBanTep>(phienBanTep: T): RestOf<T> {
    return {
      ...phienBanTep,
      taoLuc: phienBanTep.taoLuc?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestPhienBanTep): IPhienBanTep {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestPhienBanTep[]): IPhienBanTep[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
