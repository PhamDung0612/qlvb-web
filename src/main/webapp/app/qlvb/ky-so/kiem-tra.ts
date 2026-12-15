import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { KetQuaKiemTraTep, QuyTrinhService, thongBaoLoi } from '../quy-trinh.service';

/** Tải một tệp PDF bất kỳ lên để kiểm tra từng chữ ký: toàn vẹn, phủ toàn tệp, chứng thư còn hạn, CA tin cậy. */
@Component({
  selector: 'jhi-kiem-tra-chu-ky',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './kiem-tra.html',
  imports: [DatePipe, RouterLink],
})
export default class KiemTraChuKy {
  readonly tep = signal<File | null>(null);
  readonly ketQua = signal<KetQuaKiemTraTep | null>(null);
  readonly dangKiemTra = signal(false);
  readonly loi = signal<string | null>(null);
  readonly keoTha = signal(false);
  readonly luc = signal<Date | null>(null);

  readonly soToanVen = computed(() => this.ketQua()?.chuKy.filter(c => c.toanVen).length ?? 0);
  readonly soTinCay = computed(() => this.ketQua()?.chuKy.filter(c => c.tinCay && c.conHan).length ?? 0);
  readonly chuKyLoiDau = computed(() => this.ketQua()?.chuKy.find(c => !c.toanVen) ?? null);
  /** Chữ ký cuối không phủ toàn tệp nghĩa là có dữ liệu được nối thêm sau lượt ký cuối. */
  readonly coNoiThem = computed(() => {
    const ck = this.ketQua()?.chuKy ?? [];
    return ck.length > 0 && !ck[ck.length - 1].phuToanTep;
  });

  private readonly qt = inject(QuyTrinhService);

  chon(ds: FileList | null): void {
    const f = ds?.[0];
    if (!f) {
      return;
    }
    this.tep.set(f);
    this.ketQua.set(null);
    this.loi.set(null);
    this.dangKiemTra.set(true);
    this.qt.kiemTraChuKy(f).subscribe({
      next: kq => {
        this.ketQua.set(kq);
        this.luc.set(new Date());
        this.dangKiemTra.set(false);
      },
      error: err => {
        this.loi.set(thongBaoLoi(err));
        this.dangKiemTra.set(false);
      },
    });
  }

  tha(e: DragEvent): void {
    e.preventDefault();
    this.keoTha.set(false);
    this.chon(e.dataTransfer?.files ?? null);
  }

  boChon(): void {
    this.tep.set(null);
    this.ketQua.set(null);
    this.loi.set(null);
  }

  kichThuoc(b: number): string {
    return b > 1048576 ? `${(b / 1048576).toFixed(1)} MB` : `${Math.max(1, Math.round(b / 1024))} KB`;
  }
}
