import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { thongBaoLoi } from '../quy-trinh.service';
import { CanBoQuanTri, ChungThuQuanTri, QuanTriApi, boDau, soNgayCon } from './quan-tri.service';

type TinhTrang = 'hoat-dong' | 'sap-het' | 'het-han' | 'thu-hoi';

/** Chứng thư số: theo dõi hạn, cấp mới từ CA thử nghiệm (cá nhân / dấu cơ quan), gia hạn, thu hồi, khôi phục. */
@Component({
  selector: 'jhi-quan-tri-chung-thu',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './chung-thu.html',
  imports: [FormsModule, RouterLink, DatePipe],
})
export default class ChungThuQuanTriTrang {
  private readonly api = inject(QuanTriApi);
  readonly soNgayCon = soNgayCon;

  readonly ds = signal<ChungThuQuanTri[] | null>(null);
  readonly canBo = signal<CanBoQuanTri[]>([]);
  readonly tim = signal('');
  readonly locTinhTrang = signal<TinhTrang | ''>('');
  readonly cap = signal<{ nguoiDungId: number | null; laDauCoQuan: boolean } | null>(null);
  readonly doi = signal<ChungThuQuanTri | null>(null);
  /** hộp đăng ký chứng thư VNPT SmartCA */
  readonly dangKyNgoai = signal<{ nguoiDungId: number | null; tep: File | null } | null>(null);
  readonly dangLuu = signal(false);
  readonly loi = signal<string | null>(null);
  readonly thongBao = signal<string | null>(null);

  readonly loc = computed(() => {
    const q = boDau(this.tim().trim());
    return (this.ds() ?? []).filter(
      c =>
        (!q || boDau(`${c.chuThe} ${c.nguoiDung ?? ''} ${c.coQuan ?? ''} ${c.soSerial}`).includes(q)) &&
        (!this.locTinhTrang() || this.tinhTrang(c) === this.locTinhTrang()),
    );
  });

  readonly dem = computed(() => {
    const ds = this.ds() ?? [];
    const dem = (t: TinhTrang): number => ds.filter(c => this.tinhTrang(c) === t).length;
    return { tong: ds.length, hoatDong: dem('hoat-dong'), sapHet: dem('sap-het'), hetHan: dem('het-han'), thuHoi: dem('thu-hoi') };
  });

  /** Cán bộ có tài khoản đang hoạt động, để chọn người nhận chứng thư. */
  readonly nguoiNhan = computed(() => this.canBo().filter(c => c.login && c.kichHoat));
  readonly canBoChon = computed(() => this.canBo().find(c => c.id === this.cap()?.nguoiDungId) ?? null);

  constructor() {
    this.tai();
  }

  tai(): void {
    this.api.chungThu().subscribe({ next: ds => this.ds.set(ds), error: e => this.loi.set(thongBaoLoi(e)) });
    this.api.canBo().subscribe(ds => this.canBo.set(ds));
  }

  tinhTrang(c: ChungThuQuanTri): TinhTrang {
    const n = soNgayCon(c.hieuLucDen);
    if (c.trangThai === 'THU_HOI') {
      return 'thu-hoi';
    }
    if (n !== null && n < 0) {
      return 'het-han';
    }
    return n !== null && n <= 30 ? 'sap-het' : 'hoat-dong';
  }

  /** Phần trăm thời hạn đã dùng, cho thanh tiến độ. */
  daDung(c: ChungThuQuanTri): number {
    if (!c.hieuLucTu || !c.hieuLucDen) {
      return 0;
    }
    const tu = new Date(c.hieuLucTu).getTime();
    const den = new Date(c.hieuLucDen).getTime();
    return Math.min(100, Math.max(0, ((Date.now() - tu) / (den - tu)) * 100));
  }

  moCap(nguoiDungId: number | null = null, laDauCoQuan = false): void {
    this.loi.set(null);
    this.cap.set({ nguoiDungId, laDauCoQuan });
  }

  chonNguoiNhan(id: number | null): void {
    const cb = this.canBo().find(c => c.id === id);
    // văn thư thường giữ chứng thư dấu cơ quan
    this.cap.set({ nguoiDungId: id, laDauCoQuan: !!cb?.vaiTro.includes('ROLE_VAN_THU') && !cb.vaiTro.includes('ROLE_LANH_DAO') });
  }

  async xacNhanCap(): Promise<void> {
    const c = this.cap()!;
    if (!c.nguoiDungId) {
      this.loi.set('Chọn cán bộ nhận chứng thư');
      return;
    }
    this.dangLuu.set(true);
    try {
      const kq = await firstValueFrom(this.api.capChungThu(c.nguoiDungId, c.laDauCoQuan));
      this.thongBao.set(`Đã cấp chứng thư ${kq.laDauCoQuan ? 'dấu cơ quan' : 'cá nhân'} cho ${kq.nguoiDung} (serial ${kq.soSerial}), hiệu lực 2 năm.`);
      this.cap.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  async xacNhanDangKyNgoai(): Promise<void> {
    const d = this.dangKyNgoai()!;
    if (!d.nguoiDungId || !d.tep) {
      this.loi.set('Chọn cán bộ và tệp PDF cán bộ đó đã ký bằng VNPT SmartCA');
      return;
    }
    this.dangLuu.set(true);
    try {
      const kq = await firstValueFrom(this.api.dangKyChungThuNgoai(d.nguoiDungId, d.tep));
      this.thongBao.set(`Đã đăng ký chứng thư VNPT SmartCA của ${kq.nguoiDung} (serial ${kq.soSerial}). Cán bộ này ký bằng ứng dụng SmartCA.`);
      this.dangKyNgoai.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  async xacNhanDoi(): Promise<void> {
    const c = this.doi()!;
    const moi = c.trangThai === 'HOAT_DONG' ? 'THU_HOI' : 'HOAT_DONG';
    this.dangLuu.set(true);
    try {
      await firstValueFrom(this.api.doiTrangThaiChungThu(c.id, moi));
      this.thongBao.set(moi === 'THU_HOI' ? `Đã thu hồi chứng thư của ${c.nguoiDung}.` : `Đã khôi phục chứng thư của ${c.nguoiDung}.`);
      this.doi.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }
}
