import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';

import { catchError, of, switchMap, tap } from 'rxjs';

import { AccountService } from 'app/core/auth/account.service';
import { Authority, QUYEN_SOAN_VAN_BAN } from 'app/shared/jhipster/constants';
import { NHAN_VAI_TRO, QuyTrinhService, TEN_DO_KHAN, TEN_DO_MAT, TEN_TRANG_THAI, VanBanTomTat, soNgayConLai, thongBaoLoi } from '../quy-trinh.service';

const TIEU_DE: Record<string, [string, string]> = {
  'cho-xu-ly': ['Văn bản đi chờ xử lý', 'VB đi chờ xử lý'],
  'cho-ky': ['Văn bản đi chờ tôi ký', 'Chờ tôi ký'],
  'cho-toi-xu-ly': ['Văn bản đi chờ tôi xử lý', 'Chờ tôi xử lý'],
  'cho-cap-so': ['Văn bản đi chờ cấp số', 'Chờ cấp số'],
  'cho-phat-hanh': ['Văn bản đi đã cấp số chờ phát hành', 'Đã cấp số chờ phát hành'],
  'du-thao': ['Văn bản đi dự thảo', 'VB đi dự thảo'],
  'da-trinh': ['Văn bản đi đã trình', 'VB đi đã trình'],
  'da-ban-hanh': ['Văn bản đi đã ban hành', 'VB đi đã ban hành'],
  'tat-ca': ['Tìm kiếm văn bản đi', 'Tìm kiếm'],
};

type NutLoc = '' | 'cho-toi' | 'xlc' | 'ph' | 'khan' | 'qua-han' | 'sap-han';

/** Danh sách văn bản đi theo bố cục Stitch "VB đi chờ xử lý": bộ lọc, nút lọc nhanh, bảng 9 cột, phân trang. */
@Component({
  selector: 'jhi-danh-sach-van-ban-di',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './danh-sach.html',
  imports: [RouterLink, FormsModule, DatePipe],
})
export default class DanhSachVanBanDi {
  readonly loai = input<string>('cho-xu-ly');
  /** Từ khóa từ ô tìm kiếm trên thanh trên (?q=). */
  readonly q = input<string>();
  readonly tieuDe = computed(() => TIEU_DE[this.loai()] ?? ['Văn bản đi', 'Văn bản đi']);
  readonly tenTrangThai = TEN_TRANG_THAI;
  readonly tenDoKhan = TEN_DO_KHAN;
  readonly tenDoMat = TEN_DO_MAT;
  readonly nhanVaiTro = NHAN_VAI_TRO;
  /** "Chờ tôi xử lý": xử lý chính và phối hợp chung một danh sách, lọc nhanh theo vai trò như iOffice. */
  readonly coVaiTro = computed(() => this.loai() === 'cho-toi-xu-ly');
  private readonly taiKhoan = inject(AccountService);
  readonly duocSoan = computed(() => this.taiKhoan.hasAnyAuthority(QUYEN_SOAN_VAN_BAN));
  readonly hienKyLo = computed(() => ['cho-ky', 'cho-toi-xu-ly'].includes(this.loai()) && this.taiKhoan.hasAnyAuthority(Authority.LANH_DAO));

  // bộ lọc đang gõ (chưa áp dụng) và bộ lọc đã áp dụng khi bấm Tìm kiếm
  readonly locTrichYeu = signal('');
  readonly locSoKyHieu = signal('');
  readonly locNguoiSoan = signal('');
  readonly locTuNgay = signal('');
  readonly locDenNgay = signal('');
  private readonly apDung = signal({ trichYeu: '', soKyHieu: '', nguoiSoan: '', tuNgay: '', denNgay: '' });
  readonly nutLoc = signal<NutLoc>('');
  readonly chon = signal<Set<number>>(new Set());
  readonly kichThuocTrang = signal(10);
  readonly trang = signal(0);
  /** Điện thoại: bộ lọc thu gọn mặc định để danh sách hiện ngay màn đầu. */
  readonly moLoc = signal(false);

  readonly dangTai = signal(true);
  readonly loi = signal<string | null>(null);

  private readonly qt = inject(QuyTrinhService);
  private readonly router = inject(Router);
  private readonly lamMoi = signal(0);
  private readonly duLieu = toSignal(
    toObservable(computed(() => ({ loai: this.loai(), n: this.lamMoi() }))).pipe(
      tap(() => this.dangTai.set(true)),
      switchMap(({ loai }) =>
        this.qt.vanBanDi(loai).pipe(
          catchError(err => {
            this.loi.set(thongBaoLoi(err));
            return of([] as VanBanTomTat[]);
          }),
        ),
      ),
      tap(() => this.dangTai.set(false)),
    ),
    { initialValue: [] as VanBanTomTat[] },
  );

  readonly dsNguoiSoan = computed(() => [...new Set(this.duLieu().map(v => v.nguoiTao))].sort());

  readonly demVaiTro = computed(() => ({
    xlc: this.duLieu().filter(v => v.vaiTro === 'XLC').length,
    ph: this.duLieu().filter(v => v.vaiTro === 'PH').length,
  }));

  readonly danhSach = computed(() => {
    const f = this.apDung();
    const ty = boDau(f.trichYeu.trim());
    const kh = boDau(f.soKyHieu.trim());
    const nut = this.nutLoc();
    return this.duLieu().filter(v => {
      const con = soNgayConLai(v.hanXuLy);
      const ngay = v.ngayTao?.slice(0, 10) ?? '';
      return (
        (!ty || boDau(v.trichYeu).includes(ty)) &&
        (!kh || boDau(`${v.soKyHieu ?? ''} ${v.ma}`).includes(kh)) &&
        (!f.nguoiSoan || v.nguoiTao === f.nguoiSoan) &&
        (!f.tuNgay || ngay >= f.tuNgay) &&
        (!f.denNgay || ngay <= f.denNgay) &&
        (nut !== 'cho-toi' || v.luotCuaToi) &&
        (nut !== 'xlc' || v.vaiTro === 'XLC') &&
        (nut !== 'ph' || v.vaiTro === 'PH') &&
        (nut !== 'khan' || (v.doKhan !== null && v.doKhan !== 'THUONG')) &&
        (nut !== 'qua-han' || (con !== null && con < 0 && v.trangThai !== 'DA_BAN_HANH')) &&
        (nut !== 'sap-han' || (con !== null && con >= 0 && con <= 3 && v.trangThai !== 'DA_BAN_HANH'))
      );
    });
  });

  readonly soTrang = computed(() => Math.max(1, Math.ceil(this.danhSach().length / this.kichThuocTrang())));
  readonly trangHienTai = computed(() => {
    const tu = this.trang() * this.kichThuocTrang();
    return this.danhSach().slice(tu, tu + this.kichThuocTrang());
  });
  readonly chonHet = computed(() => this.trangHienTai().length > 0 && this.trangHienTai().every(v => this.chon().has(v.id)));

  constructor() {
    effect(() => {
      const q = this.q() ?? '';
      this.locTrichYeu.set(q);
      this.apDung.update(f => ({ ...f, trichYeu: q }));
    });
    effect(() => {
      this.danhSach();
      this.trang.set(0);
    });
  }

  timKiem(): void {
    this.apDung.set({
      trichYeu: this.locTrichYeu(),
      soKyHieu: this.locSoKyHieu(),
      nguoiSoan: this.locNguoiSoan(),
      tuNgay: this.locTuNgay(),
      denNgay: this.locDenNgay(),
    });
  }

  macDinh(): void {
    this.locTrichYeu.set('');
    this.locSoKyHieu.set('');
    this.locNguoiSoan.set('');
    this.locTuNgay.set('');
    this.locDenNgay.set('');
    this.nutLoc.set('');
    this.timKiem();
  }

  taiLai(): void {
    this.loi.set(null);
    this.lamMoi.update(n => n + 1);
    this.qt.lamMoiThongKe();
  }

  doiNut(n: NutLoc): void {
    this.nutLoc.set(this.nutLoc() === n ? '' : n);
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
    this.chon.update(s => {
      const moi = new Set(s);
      this.trangHienTai().forEach(v => (co ? moi.add(v.id) : moi.delete(v.id)));
      return moi;
    });
  }

  kySoHangLoat(): void {
    this.router.navigate(['/ky-so/ky-lo']);
  }

  conLai(v: VanBanTomTat): number | null {
    return v.trangThai === 'DA_BAN_HANH' ? null : soNgayConLai(v.hanXuLy);
  }

  nhanHan(con: number): string {
    if (con < 0) {
      return `(Quá hạn ${Math.abs(con)} ngày)`;
    }
    return con === 0 ? '(Hết hạn hôm nay)' : `(Còn ${con} ngày)`;
  }

  phanTram(v: VanBanTomTat): number {
    return v.tongKy ? Math.round((100 * v.daKy) / v.tongKy) : 0;
  }

  /** Nhãn trạng thái ở cột cuối theo góc nhìn người dùng hiện tại. */
  nhanTrangThai(v: VanBanTomTat): string {
    if (v.vaiTro === 'PH') {
      return 'Chờ tôi cho ý kiến';
    }
    if (v.luotCuaToi) {
      if (v.trangThai === 'DA_KY') {
        return v.soKyHieu ? 'Chờ đóng dấu, phát hành' : v.buocTiepTheo === 'Rà soát thể thức' ? 'Chờ rà soát' : 'Chờ cấp số';
      }
      return v.conPhaiKy ? 'Chờ tôi ký' : 'Đã ký, chờ chuyển tiếp';
    }
    if (v.trangThai === 'CHO_KY') {
      return 'Đang xử lý';
    }
    return this.tenTrangThai[v.trangThai];
  }

  /** Nút thao tác nhanh ở cột cuối khi đến lượt tôi. */
  nutNhanh(v: VanBanTomTat): [string, string] {
    if (v.trangThai === 'DA_KY') {
      if (v.soKyHieu) {
        return ['approval', 'Đóng dấu'];
      }
      return v.buocTiepTheo === 'Rà soát thể thức' ? ['fact_check', 'Rà soát'] : ['tag', 'Cấp số'];
    }
    return v.conPhaiKy ? ['draw', 'Ký số'] : ['forward', 'Chuyển tiếp'];
  }

  mauTrangThai(v: VanBanTomTat): string {
    if (v.vaiTro === 'PH') {
      return 'bg-blue-100 text-blue-800 border-blue-300';
    }
    if (v.luotCuaToi && v.trangThai === 'CHO_KY' && !v.conPhaiKy) {
      return 'bg-emerald-100 text-emerald-800 border-emerald-300';
    }
    if (v.luotCuaToi) {
      return 'bg-amber-100 text-amber-900 border-amber-300';
    }
    switch (v.trangThai) {
      case 'DA_BAN_HANH':
        return 'bg-emerald-100 text-emerald-800 border-emerald-300';
      case 'TRA_LAI':
        return 'bg-error-container text-on-error-container border-error/20';
      case 'DU_THAO':
        return 'bg-surface-container text-on-surface-variant border-outline-variant/50';
      default:
        return 'bg-blue-100 text-blue-800 border-blue-300';
    }
  }

  xuatDanhSach(): void {
    const dong = [
      ['STT', 'Mã', 'Số ký hiệu', 'Trích yếu', 'Độ khẩn', 'Hạn xử lý', 'Người soạn', 'Trạng thái'],
      ...this.danhSach().map((v, i) => [
        String(i + 1),
        v.ma,
        v.soKyHieu ?? '',
        v.trichYeu,
        v.doKhan ? this.tenDoKhan[v.doKhan] : '',
        v.hanXuLy ?? '',
        v.nguoiTao,
        this.tenTrangThai[v.trangThai],
      ]),
    ];
    const csv = '﻿' + dong.map(d => d.map(o => `"${o.replace(/"/g, '""')}"`).join(',')).join('\r\n');
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
    const a = document.createElement('a');
    a.href = url;
    a.download = `${this.loai()}.csv`;
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }
}

/** So khớp không dấu: "ke hoach" tìm được "Kế hoạch". */
export function boDau(s: string): string {
  return s
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .toLowerCase();
}
