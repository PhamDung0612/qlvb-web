import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal } from '@angular/core';
import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { NHAN_VAI_TRO, QuyTrinhService, VaiTro, VanBanDen, thongBaoLoi } from '../quy-trinh.service';

const TIEU_DE: Record<string, string> = {
  'cho-tiep-nhan': 'Văn bản đến chờ tiếp nhận',
  'cho-xu-ly': 'Văn bản đến chờ tôi xử lý',
  'da-vao-so': 'Văn bản đến đã vào sổ',
  'tu-choi': 'Văn bản đến bị từ chối',
};

/**
 * Văn bản liên thông gửi đến cơ quan. Văn thư bấm "Tiếp nhận": hệ thống tự kiểm tra mọi chữ ký trên tệp,
 * hợp lệ thì cấp số đến và vào sổ, không hợp lệ thì tự động từ chối kèm lý do.
 */
@Component({
  selector: 'jhi-danh-sach-van-ban-den',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './danh-sach-den.html',
  imports: [DatePipe, FormsModule, NgTemplateOutlet, RouterLink],
})
export default class DanhSachVanBanDen {
  readonly loai = input<string>('cho-tiep-nhan');
  readonly tieuDe = computed(() => TIEU_DE[this.loai()] ?? 'Văn bản đến');

  readonly qt = inject(QuyTrinhService);
  readonly ds = signal<VanBanDen[] | null>(null);
  readonly ketQua = signal<VanBanDen | null>(null);
  readonly loi = signal<string | null>(null);
  readonly tuChoi = signal<VanBanDen | null>(null);
  readonly lyDo = signal('');
  readonly nhanVaiTro = NHAN_VAI_TRO;
  /** "Chờ tôi xử lý": xử lý chính và phối hợp chung một danh sách, lọc theo vai trò như iOffice. */
  readonly locVaiTro = signal<VaiTro | ''>('');
  readonly dsLoc = computed(() => {
    const vt = this.locVaiTro();
    return this.ds()?.filter(v => !vt || v.vaiTro === vt) ?? null;
  });
  readonly demVaiTro = computed(() => ({
    xlc: this.ds()?.filter(v => v.vaiTro === 'XLC').length ?? 0,
    ph: this.ds()?.filter(v => v.vaiTro === 'PH').length ?? 0,
  }));
  readonly laVanThu = computed(() => this.qt.toi()?.vaiTro.includes('ROLE_VAN_THU') ?? false);

  constructor() {
    effect(() => this.tai(this.loai()));
  }

  tai(loai: string): void {
    this.ds.set(null);
    this.locVaiTro.set('');
    this.qt.vanBanDen(loai).subscribe({ next: ds => this.ds.set(ds), error: err => this.loi.set(thongBaoLoi(err)) });
  }

  async xacNhanTuChoi(): Promise<void> {
    const v = this.tuChoi()!;
    try {
      this.ketQua.set(await firstValueFrom(this.qt.tuChoi(v.donViNhanId, this.lyDo())));
      this.tuChoi.set(null);
      this.lyDo.set('');
      this.tai(this.loai());
    } catch (err) {
      this.loi.set(thongBaoLoi(err));
    }
  }
}
