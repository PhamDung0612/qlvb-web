import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import PopupKy, { TepCanKy } from './popup-ky';
import { ChoKy, QuyTrinhService, TEN_LOAI_KY } from '../quy-trinh.service';

/** Ký lô: mọi tệp đang đến lượt người dùng ký, chọn nhiều tệp rồi ký một lần (ký lần lượt từng tệp ở máy chủ). */
@Component({
  selector: 'jhi-ky-lo',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './ky-lo.html',
  imports: [DatePipe, RouterLink, PopupKy],
})
export default class KyLo {
  readonly tenLoaiKy = TEN_LOAI_KY;
  readonly ds = signal<ChoKy[] | null>(null);
  readonly chon = signal<Set<number>>(new Set());
  readonly popup = signal<TepCanKy[] | null>(null);
  readonly tatCa = computed(() => {
    const ds = this.ds() ?? [];
    return ds.length > 0 && ds.every(t => this.chon().has(t.tepId));
  });

  private readonly qt = inject(QuyTrinhService);

  constructor() {
    this.tai();
  }

  tai(): void {
    this.qt.choToiKy().subscribe(ds => {
      this.ds.set(ds);
      this.chon.set(new Set(ds.map(t => t.tepId)));
    });
  }

  doiChon(id: number, co: boolean): void {
    this.chon.update(s => {
      const moi = new Set(s);
      if (co) {
        moi.add(id);
      } else {
        moi.delete(id);
      }
      return moi;
    });
  }

  chonTatCa(co: boolean): void {
    this.chon.set(co ? new Set((this.ds() ?? []).map(t => t.tepId)) : new Set());
  }

  kyDaChon(): void {
    this.popup.set(
      (this.ds() ?? [])
        .filter(t => this.chon().has(t.tepId))
        .map(t => ({ tepId: t.tepId, tenTep: t.tenTep, loaiKy: null, vanBanId: t.vanBanId, trichYeu: t.trichYeu })),
    );
  }

  sauKhiKy(): void {
    this.popup.set(null);
    this.tai();
  }
}
