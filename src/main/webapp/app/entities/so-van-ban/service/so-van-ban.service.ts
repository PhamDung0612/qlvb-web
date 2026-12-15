import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ISoVanBan, NewSoVanBan } from '../so-van-ban.model';

export type PartialUpdateSoVanBan = Partial<ISoVanBan> & Pick<ISoVanBan, 'id'>;

@Injectable()
export class SoVanBansService {
  readonly soVanBansParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly soVanBansResource = httpResource<ISoVanBan[]>(() => {
    const params = this.soVanBansParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of soVanBan that have been fetched. It is updated when the soVanBansResource emits a new value.
   * In case of error while fetching the soVanBans, the signal is set to an empty array.
   */
  readonly soVanBans = computed(() => (this.soVanBansResource.hasValue() ? this.soVanBansResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/so-van-bans');
}

@Injectable({ providedIn: 'root' })
export class SoVanBanService extends SoVanBansService {
  protected readonly http = inject(HttpClient);

  create(soVanBan: NewSoVanBan): Observable<ISoVanBan> {
    return this.http.post<ISoVanBan>(this.resourceUrl, soVanBan);
  }

  update(soVanBan: ISoVanBan): Observable<ISoVanBan> {
    return this.http.put<ISoVanBan>(`${this.resourceUrl}/${encodeURIComponent(this.getSoVanBanIdentifier(soVanBan))}`, soVanBan);
  }

  partialUpdate(soVanBan: PartialUpdateSoVanBan): Observable<ISoVanBan> {
    return this.http.patch<ISoVanBan>(`${this.resourceUrl}/${encodeURIComponent(this.getSoVanBanIdentifier(soVanBan))}`, soVanBan);
  }

  find(id: number): Observable<ISoVanBan> {
    return this.http.get<ISoVanBan>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ISoVanBan[]>> {
    const options = createRequestOption(req);
    return this.http.get<ISoVanBan[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getSoVanBanIdentifier(soVanBan: Pick<ISoVanBan, 'id'>): number {
    return soVanBan.id;
  }

  compareSoVanBan(o1: Pick<ISoVanBan, 'id'> | null, o2: Pick<ISoVanBan, 'id'> | null): boolean {
    return o1 && o2 ? this.getSoVanBanIdentifier(o1) === this.getSoVanBanIdentifier(o2) : o1 === o2;
  }

  addSoVanBanToCollectionIfMissing<Type extends Pick<ISoVanBan, 'id'>>(
    soVanBanCollection: Type[],
    ...soVanBansToCheck: (Type | null | undefined)[]
  ): Type[] {
    const soVanBans: Type[] = soVanBansToCheck.filter(isPresent);
    if (soVanBans.length > 0) {
      const soVanBanCollectionIdentifiers = soVanBanCollection.map(soVanBanItem => this.getSoVanBanIdentifier(soVanBanItem));
      const soVanBansToAdd = soVanBans.filter(soVanBanItem => {
        const soVanBanIdentifier = this.getSoVanBanIdentifier(soVanBanItem);
        if (soVanBanCollectionIdentifiers.includes(soVanBanIdentifier)) {
          return false;
        }
        soVanBanCollectionIdentifiers.push(soVanBanIdentifier);
        return true;
      });
      return [...soVanBansToAdd, ...soVanBanCollection];
    }
    return soVanBanCollection;
  }
}
