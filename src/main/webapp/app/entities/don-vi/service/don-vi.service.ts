import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IDonVi, NewDonVi } from '../don-vi.model';

export type PartialUpdateDonVi = Partial<IDonVi> & Pick<IDonVi, 'id'>;

@Injectable()
export class DonVisService {
  readonly donVisParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly donVisResource = httpResource<IDonVi[]>(() => {
    const params = this.donVisParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of donVi that have been fetched. It is updated when the donVisResource emits a new value.
   * In case of error while fetching the donVis, the signal is set to an empty array.
   */
  readonly donVis = computed(() => (this.donVisResource.hasValue() ? this.donVisResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/don-vis');
}

@Injectable({ providedIn: 'root' })
export class DonViService extends DonVisService {
  protected readonly http = inject(HttpClient);

  create(donVi: NewDonVi): Observable<IDonVi> {
    return this.http.post<IDonVi>(this.resourceUrl, donVi);
  }

  update(donVi: IDonVi): Observable<IDonVi> {
    return this.http.put<IDonVi>(`${this.resourceUrl}/${encodeURIComponent(this.getDonViIdentifier(donVi))}`, donVi);
  }

  partialUpdate(donVi: PartialUpdateDonVi): Observable<IDonVi> {
    return this.http.patch<IDonVi>(`${this.resourceUrl}/${encodeURIComponent(this.getDonViIdentifier(donVi))}`, donVi);
  }

  find(id: number): Observable<IDonVi> {
    return this.http.get<IDonVi>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IDonVi[]>> {
    const options = createRequestOption(req);
    return this.http.get<IDonVi[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getDonViIdentifier(donVi: Pick<IDonVi, 'id'>): number {
    return donVi.id;
  }

  compareDonVi(o1: Pick<IDonVi, 'id'> | null, o2: Pick<IDonVi, 'id'> | null): boolean {
    return o1 && o2 ? this.getDonViIdentifier(o1) === this.getDonViIdentifier(o2) : o1 === o2;
  }

  addDonViToCollectionIfMissing<Type extends Pick<IDonVi, 'id'>>(
    donViCollection: Type[],
    ...donVisToCheck: (Type | null | undefined)[]
  ): Type[] {
    const donVis: Type[] = donVisToCheck.filter(isPresent);
    if (donVis.length > 0) {
      const donViCollectionIdentifiers = donViCollection.map(donViItem => this.getDonViIdentifier(donViItem));
      const donVisToAdd = donVis.filter(donViItem => {
        const donViIdentifier = this.getDonViIdentifier(donViItem);
        if (donViCollectionIdentifiers.includes(donViIdentifier)) {
          return false;
        }
        donViCollectionIdentifiers.push(donViIdentifier);
        return true;
      });
      return [...donVisToAdd, ...donViCollection];
    }
    return donViCollection;
  }
}
