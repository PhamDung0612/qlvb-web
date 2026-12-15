import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { INguoiDung, NewNguoiDung } from '../nguoi-dung.model';

export type PartialUpdateNguoiDung = Partial<INguoiDung> & Pick<INguoiDung, 'id'>;

@Injectable()
export class NguoiDungsService {
  readonly nguoiDungsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly nguoiDungsResource = httpResource<INguoiDung[]>(() => {
    const params = this.nguoiDungsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of nguoiDung that have been fetched. It is updated when the nguoiDungsResource emits a new value.
   * In case of error while fetching the nguoiDungs, the signal is set to an empty array.
   */
  readonly nguoiDungs = computed(() => (this.nguoiDungsResource.hasValue() ? this.nguoiDungsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/nguoi-dungs');
}

@Injectable({ providedIn: 'root' })
export class NguoiDungService extends NguoiDungsService {
  protected readonly http = inject(HttpClient);

  create(nguoiDung: NewNguoiDung): Observable<INguoiDung> {
    return this.http.post<INguoiDung>(this.resourceUrl, nguoiDung);
  }

  update(nguoiDung: INguoiDung): Observable<INguoiDung> {
    return this.http.put<INguoiDung>(`${this.resourceUrl}/${encodeURIComponent(this.getNguoiDungIdentifier(nguoiDung))}`, nguoiDung);
  }

  partialUpdate(nguoiDung: PartialUpdateNguoiDung): Observable<INguoiDung> {
    return this.http.patch<INguoiDung>(`${this.resourceUrl}/${encodeURIComponent(this.getNguoiDungIdentifier(nguoiDung))}`, nguoiDung);
  }

  find(id: number): Observable<INguoiDung> {
    return this.http.get<INguoiDung>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<INguoiDung[]>> {
    const options = createRequestOption(req);
    return this.http.get<INguoiDung[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getNguoiDungIdentifier(nguoiDung: Pick<INguoiDung, 'id'>): number {
    return nguoiDung.id;
  }

  compareNguoiDung(o1: Pick<INguoiDung, 'id'> | null, o2: Pick<INguoiDung, 'id'> | null): boolean {
    return o1 && o2 ? this.getNguoiDungIdentifier(o1) === this.getNguoiDungIdentifier(o2) : o1 === o2;
  }

  addNguoiDungToCollectionIfMissing<Type extends Pick<INguoiDung, 'id'>>(
    nguoiDungCollection: Type[],
    ...nguoiDungsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const nguoiDungs: Type[] = nguoiDungsToCheck.filter(isPresent);
    if (nguoiDungs.length > 0) {
      const nguoiDungCollectionIdentifiers = nguoiDungCollection.map(nguoiDungItem => this.getNguoiDungIdentifier(nguoiDungItem));
      const nguoiDungsToAdd = nguoiDungs.filter(nguoiDungItem => {
        const nguoiDungIdentifier = this.getNguoiDungIdentifier(nguoiDungItem);
        if (nguoiDungCollectionIdentifiers.includes(nguoiDungIdentifier)) {
          return false;
        }
        nguoiDungCollectionIdentifiers.push(nguoiDungIdentifier);
        return true;
      });
      return [...nguoiDungsToAdd, ...nguoiDungCollection];
    }
    return nguoiDungCollection;
  }
}
