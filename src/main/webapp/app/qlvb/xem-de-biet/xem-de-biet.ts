import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, map, of } from 'rxjs';

import { QuyTrinhService, XemDeBiet } from '../quy-trinh.service';
import { boDau } from '../van-ban-di/danh-sach';

type Doc = 'chua-doc' | 'da-doc' | '';
type Huong = '' | 'DI' | 'DEN';

/**
 * Mục "VB xem để biết" như iOffice: văn bản đi và văn bản đến người khác gửi tôi để biết (kể cả phát hành nội bộ),
 * mặc định hiện văn bản chưa đọc; mở văn bản ra là tính đã đọc.
 */
@Component({
  selector: 'jhi-xem-de-biet',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './xem-de-biet.html',
  imports: [RouterLink, DatePipe, FormsModule],
})
export default class XemDeBietPage {
  readonly doc = signal<Doc>('chua-doc');
  readonly huong = signal<Huong>('');
  readonly tuKhoa = signal('');

  private readonly qt = inject(QuyTrinhService);
  readonly duLieu = toSignal(
    this.qt.xemDeBiet().pipe(
      map(ds => ({ ds, loi: false })),
      catchError(() => of({ ds: [] as XemDeBiet[], loi: true })),
    ),
  );

  readonly dem = computed(() => {
    const ds = this.duLieu()?.ds ?? [];
    return { chuaDoc: ds.filter(x => !x.thoiGianXem).length, daDoc: ds.filter(x => x.thoiGianXem).length, tatCa: ds.length };
  });

  readonly loc = computed(() => {
    const tu = boDau(this.tuKhoa().trim());
    const d = this.doc();
    const h = this.huong();
    return (this.duLieu()?.ds ?? []).filter(
      x =>
        (d !== 'chua-doc' || !x.thoiGianXem) &&
        (d !== 'da-doc' || !!x.thoiGianXem) &&
        (!h || x.vanBan.huong === h) &&
        (!tu || boDau(`${x.vanBan.trichYeu} ${x.vanBan.soKyHieu ?? ''} ${x.vanBan.ma}`).includes(tu)),
    );
  });
}
