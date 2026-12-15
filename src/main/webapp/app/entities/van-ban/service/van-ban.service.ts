import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IVanBan, NewVanBan } from '../van-ban.model';

export type PartialUpdateVanBan = Partial<IVanBan> & Pick<IVanBan, 'id'>;

type RestOf<T extends IVanBan | NewVanBan> = Omit<T, 'hanXuLy' | 'ngayTao' | 'ngayVanBan' | 'ngayDen'> & {
  hanXuLy?: string | null;
  ngayTao?: string | null;
  ngayVanBan?: string | null;
  ngayDen?: string | null;
};

export type RestVanBan = RestOf<IVanBan>;

export type NewRestVanBan = RestOf<NewVanBan>;

export type PartialUpdateRestVanBan = RestOf<PartialUpdateVanBan>;

@Injectable()
export class VanBansService {
  readonly vanBansParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly vanBansResource = httpResource<RestVanBan[]>(() => {
    const params = this.vanBansParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of vanBan that have been fetched. It is updated when the vanBansResource emits a new value.
   * In case of error while fetching the vanBans, the signal is set to an empty array.
   */
  readonly vanBans = computed(() =>
    (this.vanBansResource.hasValue() ? this.vanBansResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/van-bans');

  protected convertValueFromServer(restVanBan: RestVanBan): IVanBan {
    return {
      ...restVanBan,
      hanXuLy: restVanBan.hanXuLy ? dayjs(restVanBan.hanXuLy) : undefined,
      ngayTao: restVanBan.ngayTao ? dayjs(restVanBan.ngayTao) : undefined,
      ngayVanBan: restVanBan.ngayVanBan ? dayjs(restVanBan.ngayVanBan) : undefined,
      ngayDen: restVanBan.ngayDen ? dayjs(restVanBan.ngayDen) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class VanBanService extends VanBansService {
  protected readonly http = inject(HttpClient);

  create(vanBan: NewVanBan): Observable<IVanBan> {
    const copy = this.convertValueFromClient(vanBan);
    return this.http.post<RestVanBan>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(vanBan: IVanBan): Observable<IVanBan> {
    const copy = this.convertValueFromClient(vanBan);
    return this.http
      .put<RestVanBan>(`${this.resourceUrl}/${encodeURIComponent(this.getVanBanIdentifier(vanBan))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(vanBan: PartialUpdateVanBan): Observable<IVanBan> {
    const copy = this.convertValueFromClient(vanBan);
    return this.http
      .patch<RestVanBan>(`${this.resourceUrl}/${encodeURIComponent(this.getVanBanIdentifier(vanBan))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IVanBan> {
    return this.http.get<RestVanBan>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IVanBan[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestVanBan[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getVanBanIdentifier(vanBan: Pick<IVanBan, 'id'>): number {
    return vanBan.id;
  }

  compareVanBan(o1: Pick<IVanBan, 'id'> | null, o2: Pick<IVanBan, 'id'> | null): boolean {
    return o1 && o2 ? this.getVanBanIdentifier(o1) === this.getVanBanIdentifier(o2) : o1 === o2;
  }

  addVanBanToCollectionIfMissing<Type extends Pick<IVanBan, 'id'>>(
    vanBanCollection: Type[],
    ...vanBansToCheck: (Type | null | undefined)[]
  ): Type[] {
    const vanBans: Type[] = vanBansToCheck.filter(isPresent);
    if (vanBans.length > 0) {
      const vanBanCollectionIdentifiers = vanBanCollection.map(vanBanItem => this.getVanBanIdentifier(vanBanItem));
      const vanBansToAdd = vanBans.filter(vanBanItem => {
        const vanBanIdentifier = this.getVanBanIdentifier(vanBanItem);
        if (vanBanCollectionIdentifiers.includes(vanBanIdentifier)) {
          return false;
        }
        vanBanCollectionIdentifiers.push(vanBanIdentifier);
        return true;
      });
      return [...vanBansToAdd, ...vanBanCollection];
    }
    return vanBanCollection;
  }

  protected convertValueFromClient<T extends IVanBan | NewVanBan | PartialUpdateVanBan>(vanBan: T): RestOf<T> {
    return {
      ...vanBan,
      hanXuLy: vanBan.hanXuLy?.format(DATE_FORMAT) ?? null,
      ngayTao: vanBan.ngayTao?.toJSON() ?? null,
      ngayVanBan: vanBan.ngayVanBan?.format(DATE_FORMAT) ?? null,
      ngayDen: vanBan.ngayDen?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestVanBan): IVanBan {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestVanBan[]): IVanBan[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
