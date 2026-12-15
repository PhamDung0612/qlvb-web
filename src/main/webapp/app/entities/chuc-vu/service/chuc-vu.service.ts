import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IChucVu, NewChucVu } from '../chuc-vu.model';

export type PartialUpdateChucVu = Partial<IChucVu> & Pick<IChucVu, 'id'>;

@Injectable()
export class ChucVusService {
  readonly chucVusParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly chucVusResource = httpResource<IChucVu[]>(() => {
    const params = this.chucVusParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of chucVu that have been fetched. It is updated when the chucVusResource emits a new value.
   * In case of error while fetching the chucVus, the signal is set to an empty array.
   */
  readonly chucVus = computed(() => (this.chucVusResource.hasValue() ? this.chucVusResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/chuc-vus');
}

@Injectable({ providedIn: 'root' })
export class ChucVuService extends ChucVusService {
  protected readonly http = inject(HttpClient);

  create(chucVu: NewChucVu): Observable<IChucVu> {
    return this.http.post<IChucVu>(this.resourceUrl, chucVu);
  }

  update(chucVu: IChucVu): Observable<IChucVu> {
    return this.http.put<IChucVu>(`${this.resourceUrl}/${encodeURIComponent(this.getChucVuIdentifier(chucVu))}`, chucVu);
  }

  partialUpdate(chucVu: PartialUpdateChucVu): Observable<IChucVu> {
    return this.http.patch<IChucVu>(`${this.resourceUrl}/${encodeURIComponent(this.getChucVuIdentifier(chucVu))}`, chucVu);
  }

  find(id: number): Observable<IChucVu> {
    return this.http.get<IChucVu>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IChucVu[]>> {
    const options = createRequestOption(req);
    return this.http.get<IChucVu[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getChucVuIdentifier(chucVu: Pick<IChucVu, 'id'>): number {
    return chucVu.id;
  }

  compareChucVu(o1: Pick<IChucVu, 'id'> | null, o2: Pick<IChucVu, 'id'> | null): boolean {
    return o1 && o2 ? this.getChucVuIdentifier(o1) === this.getChucVuIdentifier(o2) : o1 === o2;
  }

  addChucVuToCollectionIfMissing<Type extends Pick<IChucVu, 'id'>>(
    chucVuCollection: Type[],
    ...chucVusToCheck: (Type | null | undefined)[]
  ): Type[] {
    const chucVus: Type[] = chucVusToCheck.filter(isPresent);
    if (chucVus.length > 0) {
      const chucVuCollectionIdentifiers = chucVuCollection.map(chucVuItem => this.getChucVuIdentifier(chucVuItem));
      const chucVusToAdd = chucVus.filter(chucVuItem => {
        const chucVuIdentifier = this.getChucVuIdentifier(chucVuItem);
        if (chucVuCollectionIdentifiers.includes(chucVuIdentifier)) {
          return false;
        }
        chucVuCollectionIdentifiers.push(chucVuIdentifier);
        return true;
      });
      return [...chucVusToAdd, ...chucVuCollection];
    }
    return chucVuCollection;
  }
}
