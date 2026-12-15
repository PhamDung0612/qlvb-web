import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IDonViNhan, NewDonViNhan } from '../don-vi-nhan.model';

export type PartialUpdateDonViNhan = Partial<IDonViNhan> & Pick<IDonViNhan, 'id'>;

type RestOf<T extends IDonViNhan | NewDonViNhan> = Omit<T, 'ngayGui' | 'ngayNhan'> & {
  ngayGui?: string | null;
  ngayNhan?: string | null;
};

export type RestDonViNhan = RestOf<IDonViNhan>;

export type NewRestDonViNhan = RestOf<NewDonViNhan>;

export type PartialUpdateRestDonViNhan = RestOf<PartialUpdateDonViNhan>;

@Injectable()
export class DonViNhansService {
  readonly donViNhansParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly donViNhansResource = httpResource<RestDonViNhan[]>(() => {
    const params = this.donViNhansParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of donViNhan that have been fetched. It is updated when the donViNhansResource emits a new value.
   * In case of error while fetching the donViNhans, the signal is set to an empty array.
   */
  readonly donViNhans = computed(() =>
    (this.donViNhansResource.hasValue() ? this.donViNhansResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/don-vi-nhans');

  protected convertValueFromServer(restDonViNhan: RestDonViNhan): IDonViNhan {
    return {
      ...restDonViNhan,
      ngayGui: restDonViNhan.ngayGui ? dayjs(restDonViNhan.ngayGui) : undefined,
      ngayNhan: restDonViNhan.ngayNhan ? dayjs(restDonViNhan.ngayNhan) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class DonViNhanService extends DonViNhansService {
  protected readonly http = inject(HttpClient);

  create(donViNhan: NewDonViNhan): Observable<IDonViNhan> {
    const copy = this.convertValueFromClient(donViNhan);
    return this.http.post<RestDonViNhan>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(donViNhan: IDonViNhan): Observable<IDonViNhan> {
    const copy = this.convertValueFromClient(donViNhan);
    return this.http
      .put<RestDonViNhan>(`${this.resourceUrl}/${encodeURIComponent(this.getDonViNhanIdentifier(donViNhan))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(donViNhan: PartialUpdateDonViNhan): Observable<IDonViNhan> {
    const copy = this.convertValueFromClient(donViNhan);
    return this.http
      .patch<RestDonViNhan>(`${this.resourceUrl}/${encodeURIComponent(this.getDonViNhanIdentifier(donViNhan))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IDonViNhan> {
    return this.http
      .get<RestDonViNhan>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IDonViNhan[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestDonViNhan[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getDonViNhanIdentifier(donViNhan: Pick<IDonViNhan, 'id'>): number {
    return donViNhan.id;
  }

  compareDonViNhan(o1: Pick<IDonViNhan, 'id'> | null, o2: Pick<IDonViNhan, 'id'> | null): boolean {
    return o1 && o2 ? this.getDonViNhanIdentifier(o1) === this.getDonViNhanIdentifier(o2) : o1 === o2;
  }

  addDonViNhanToCollectionIfMissing<Type extends Pick<IDonViNhan, 'id'>>(
    donViNhanCollection: Type[],
    ...donViNhansToCheck: (Type | null | undefined)[]
  ): Type[] {
    const donViNhans: Type[] = donViNhansToCheck.filter(isPresent);
    if (donViNhans.length > 0) {
      const donViNhanCollectionIdentifiers = donViNhanCollection.map(donViNhanItem => this.getDonViNhanIdentifier(donViNhanItem));
      const donViNhansToAdd = donViNhans.filter(donViNhanItem => {
        const donViNhanIdentifier = this.getDonViNhanIdentifier(donViNhanItem);
        if (donViNhanCollectionIdentifiers.includes(donViNhanIdentifier)) {
          return false;
        }
        donViNhanCollectionIdentifiers.push(donViNhanIdentifier);
        return true;
      });
      return [...donViNhansToAdd, ...donViNhanCollection];
    }
    return donViNhanCollection;
  }

  protected convertValueFromClient<T extends IDonViNhan | NewDonViNhan | PartialUpdateDonViNhan>(donViNhan: T): RestOf<T> {
    return {
      ...donViNhan,
      ngayGui: donViNhan.ngayGui?.toJSON() ?? null,
      ngayNhan: donViNhan.ngayNhan?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestDonViNhan): IDonViNhan {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestDonViNhan[]): IDonViNhan[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
