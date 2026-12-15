import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ITepVanBan, NewTepVanBan } from '../tep-van-ban.model';

export type PartialUpdateTepVanBan = Partial<ITepVanBan> & Pick<ITepVanBan, 'id'>;

@Injectable()
export class TepVanBansService {
  readonly tepVanBansParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly tepVanBansResource = httpResource<ITepVanBan[]>(() => {
    const params = this.tepVanBansParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of tepVanBan that have been fetched. It is updated when the tepVanBansResource emits a new value.
   * In case of error while fetching the tepVanBans, the signal is set to an empty array.
   */
  readonly tepVanBans = computed(() => (this.tepVanBansResource.hasValue() ? this.tepVanBansResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/tep-van-bans');
}

@Injectable({ providedIn: 'root' })
export class TepVanBanService extends TepVanBansService {
  protected readonly http = inject(HttpClient);

  create(tepVanBan: NewTepVanBan): Observable<ITepVanBan> {
    return this.http.post<ITepVanBan>(this.resourceUrl, tepVanBan);
  }

  update(tepVanBan: ITepVanBan): Observable<ITepVanBan> {
    return this.http.put<ITepVanBan>(`${this.resourceUrl}/${encodeURIComponent(this.getTepVanBanIdentifier(tepVanBan))}`, tepVanBan);
  }

  partialUpdate(tepVanBan: PartialUpdateTepVanBan): Observable<ITepVanBan> {
    return this.http.patch<ITepVanBan>(`${this.resourceUrl}/${encodeURIComponent(this.getTepVanBanIdentifier(tepVanBan))}`, tepVanBan);
  }

  find(id: number): Observable<ITepVanBan> {
    return this.http.get<ITepVanBan>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ITepVanBan[]>> {
    const options = createRequestOption(req);
    return this.http.get<ITepVanBan[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getTepVanBanIdentifier(tepVanBan: Pick<ITepVanBan, 'id'>): number {
    return tepVanBan.id;
  }

  compareTepVanBan(o1: Pick<ITepVanBan, 'id'> | null, o2: Pick<ITepVanBan, 'id'> | null): boolean {
    return o1 && o2 ? this.getTepVanBanIdentifier(o1) === this.getTepVanBanIdentifier(o2) : o1 === o2;
  }

  addTepVanBanToCollectionIfMissing<Type extends Pick<ITepVanBan, 'id'>>(
    tepVanBanCollection: Type[],
    ...tepVanBansToCheck: (Type | null | undefined)[]
  ): Type[] {
    const tepVanBans: Type[] = tepVanBansToCheck.filter(isPresent);
    if (tepVanBans.length > 0) {
      const tepVanBanCollectionIdentifiers = tepVanBanCollection.map(tepVanBanItem => this.getTepVanBanIdentifier(tepVanBanItem));
      const tepVanBansToAdd = tepVanBans.filter(tepVanBanItem => {
        const tepVanBanIdentifier = this.getTepVanBanIdentifier(tepVanBanItem);
        if (tepVanBanCollectionIdentifiers.includes(tepVanBanIdentifier)) {
          return false;
        }
        tepVanBanCollectionIdentifiers.push(tepVanBanIdentifier);
        return true;
      });
      return [...tepVanBansToAdd, ...tepVanBanCollection];
    }
    return tepVanBanCollection;
  }
}
