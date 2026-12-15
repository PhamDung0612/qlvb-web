import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { MAU_TRANG_THAI, QuyTrinhService, TEN_TRANG_THAI, VanBanTomTat } from '../quy-trinh.service';

type Huong = '' | 'DI' | 'DEN';

/** Kết quả ô tìm kiếm trên thanh trên: văn bản đi và văn bản đến của cơ quan, gõ không dấu cũng được. */
@Component({
  selector: 'jhi-tim-kiem',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './tim-kiem.html',
  imports: [RouterLink, DatePipe],
})
export default class TimKiem {
  /** Từ khóa (?q=). */
  readonly q = input<string>('');
  readonly huong = signal<Huong>('');
  readonly tenTrangThai = TEN_TRANG_THAI;
  readonly mauTrangThai = MAU_TRANG_THAI;

  private readonly qt = inject(QuyTrinhService);

  readonly ketQua = toSignal(
    toObservable(this.q).pipe(
      switchMap(q =>
        (q ?? '').trim().length < 2
          ? of({ ds: [] as VanBanTomTat[], loi: false, ngan: true })
          : this.qt.timKiem(q.trim()).pipe(
              map(ds => ({ ds, loi: false, ngan: false })),
              startWith(null),
              catchError(() => of({ ds: [] as VanBanTomTat[], loi: true, ngan: false })),
            ),
      ),
    ),
  );

  readonly loc = computed(() => (this.ketQua()?.ds ?? []).filter(v => !this.huong() || v.huong === this.huong()));
  readonly dem = computed(() => {
    const ds = this.ketQua()?.ds ?? [];
    return { tatCa: ds.length, di: ds.filter(v => v.huong === 'DI').length, den: ds.filter(v => v.huong === 'DEN').length };
  });
  readonly nhom = computed<{ k: Huong; ten: string; n: number }[]>(() => [
    { k: '', ten: 'Tất cả', n: this.dem().tatCa },
    { k: 'DI', ten: 'Văn bản đi', n: this.dem().di },
    { k: 'DEN', ten: 'Văn bản đến', n: this.dem().den },
  ]);
}
