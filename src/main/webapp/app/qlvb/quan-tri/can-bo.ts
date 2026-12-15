import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { QuyTrinhService, thongBaoLoi } from '../quy-trinh.service';
import { CanBoQuanTri, ChucVu, DonVi, LuuCanBo, MAU_VAI_TRO, QuanTriApi, TEN_VAI_TRO, boDau, soNgayCon } from './quan-tri.service';

interface FormCanBo {
  id: number | null;
  hoTen: string;
  soDienThoai: string;
  donViId: number | null;
  chucVuId: number | null;
  coTaiKhoan: boolean;
  taoTaiKhoan: boolean;
  login: string;
  email: string;
  matKhau: string;
  hienMatKhau: boolean;
  vaiTro: string[];
  kichHoat: boolean;
}

/** Tạo mật khẩu tạm 12 ký tự có chữ hoa, thường, số, ký tự đặc biệt. */
function matKhauNgauNhien(): string {
  const nhom = ['ABCDEFGHJKLMNPQRSTUVWXYZ', 'abcdefghijkmnopqrstuvwxyz', '23456789', '@#$%&*!'];
  const ngau = (s: string): string => s[crypto.getRandomValues(new Uint32Array(1))[0] % s.length];
  const kq = nhom.map(ngau);
  while (kq.length < 12) {
    kq.push(ngau(nhom.join('')));
  }
  return kq.sort(() => crypto.getRandomValues(new Int8Array(1))[0]).join('');
}

/** Cán bộ & tài khoản: hồ sơ cán bộ, tài khoản đăng nhập, vai trò, khóa / mở, đặt lại mật khẩu, tình trạng chứng thư. */
@Component({
  selector: 'jhi-quan-tri-can-bo',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './can-bo.html',
  imports: [FormsModule, RouterLink],
})
export default class CanBoQuanTriTrang {
  private readonly api = inject(QuanTriApi);
  private readonly qt = inject(QuyTrinhService);

  readonly tenVaiTro = TEN_VAI_TRO;
  readonly mauVaiTro = MAU_VAI_TRO;
  readonly dsVaiTro = Object.keys(TEN_VAI_TRO);
  readonly soNgayCon = soNgayCon;

  readonly ds = signal<CanBoQuanTri[] | null>(null);
  readonly donVi = signal<DonVi[]>([]);
  readonly chucVu = signal<ChucVu[]>([]);
  readonly tim = signal('');
  readonly locCoQuan = signal<number | null>(null);
  readonly locVaiTro = signal('');
  readonly locTrangThai = signal('');
  readonly form = signal<FormCanBo | null>(null);
  readonly datLai = signal<{ cb: CanBoQuanTri; matKhau: string; hien: boolean } | null>(null);
  readonly khoa = signal<CanBoQuanTri | null>(null);
  readonly dangLuu = signal(false);
  readonly loi = signal<string | null>(null);
  readonly thongBao = signal<string | null>(null);

  readonly coQuan = computed(() => this.donVi().filter(d => !d.parent));
  /** Đơn vị để chọn: cơ quan rồi các phòng của nó. */
  readonly luaChonDonVi = computed(() =>
    this.coQuan().flatMap(cq => [
      { id: cq.id, ten: cq.ten, cap: 0 },
      ...this.donVi()
        .filter(d => d.parent?.id === cq.id)
        .map(d => ({ id: d.id, ten: d.ten, cap: 1 })),
    ]),
  );
  readonly chucVuSapXep = computed(() => [...this.chucVu()].sort((a, b) => (a.capBac ?? 99) - (b.capBac ?? 99)));

  readonly loc = computed(() => {
    const q = boDau(this.tim().trim());
    return (this.ds() ?? []).filter(
      c =>
        (!q || boDau(`${c.hoTen} ${c.login ?? ''} ${c.email ?? ''} ${c.donVi ?? ''} ${c.chucVu ?? ''}`).includes(q)) &&
        (this.locCoQuan() === null || c.coQuanId === this.locCoQuan()) &&
        (!this.locVaiTro() || c.vaiTro.includes(this.locVaiTro())) &&
        (!this.locTrangThai() || this.trangThai(c) === this.locTrangThai()),
    );
  });

  readonly thongKe = computed(() => {
    const ds = this.ds() ?? [];
    return {
      tong: ds.length,
      hoatDong: ds.filter(c => this.trangThai(c) === 'hoat-dong').length,
      khoa: ds.filter(c => this.trangThai(c) === 'khoa').length,
      chuaCo: ds.filter(c => this.trangThai(c) === 'chua-co').length,
    };
  });

  constructor() {
    this.tai();
    this.api.danhSach<DonVi>('don-vis').subscribe(ds => this.donVi.set(ds));
    this.api.danhSach<ChucVu>('chuc-vus').subscribe(ds => this.chucVu.set(ds));
  }

  tai(): void {
    this.api.canBo().subscribe({ next: ds => this.ds.set(ds), error: e => this.loi.set(thongBaoLoi(e)) });
  }

  trangThai(c: CanBoQuanTri): 'hoat-dong' | 'khoa' | 'chua-co' {
    return !c.login ? 'chua-co' : c.kichHoat ? 'hoat-dong' : 'khoa';
  }

  laToi(c: CanBoQuanTri): boolean {
    return !!c.login && c.login === this.qt.toi()?.login;
  }

  chuCai(ten: string): string {
    return (ten.trim().split(/\s+/).pop() ?? '?').charAt(0).toUpperCase();
  }

  moThem(): void {
    this.loi.set(null);
    this.form.set({
      id: null,
      hoTen: '',
      soDienThoai: '',
      donViId: this.locCoQuan(),
      chucVuId: null,
      coTaiKhoan: false,
      taoTaiKhoan: true,
      login: '',
      email: '',
      matKhau: matKhauNgauNhien(),
      hienMatKhau: true,
      vaiTro: ['ROLE_CHUYEN_VIEN'],
      kichHoat: true,
    });
  }

  moSua(c: CanBoQuanTri): void {
    this.loi.set(null);
    this.form.set({
      id: c.id,
      hoTen: c.hoTen,
      soDienThoai: c.soDienThoai ?? '',
      donViId: c.donViId,
      chucVuId: c.chucVuId,
      coTaiKhoan: !!c.login,
      taoTaiKhoan: false,
      login: c.login ?? '',
      email: c.email ?? '',
      matKhau: matKhauNgauNhien(),
      hienMatKhau: true,
      vaiTro: [...c.vaiTro],
      kichHoat: c.kichHoat,
    });
  }

  capNhat<K extends keyof FormCanBo>(k: K, v: FormCanBo[K]): void {
    this.form.update(f => (f ? { ...f, [k]: v } : f));
  }

  doiVaiTro(vt: string, co: boolean): void {
    this.form.update(f => (f ? { ...f, vaiTro: co ? [...new Set([...f.vaiTro, vt])] : f.vaiTro.filter(x => x !== vt) } : f));
  }

  taoMatKhau(): void {
    this.capNhat('matKhau', matKhauNgauNhien());
    this.capNhat('hienMatKhau', true);
  }

  async luu(): Promise<void> {
    const f = this.form()!;
    if (!f.hoTen.trim() || !f.donViId) {
      this.loi.set('Nhập họ tên và chọn đơn vị');
      return;
    }
    const coTk = f.coTaiKhoan || f.taoTaiKhoan;
    if (coTk && !f.vaiTro.length) {
      this.loi.set('Chọn ít nhất một vai trò cho tài khoản');
      return;
    }
    const yc: LuuCanBo = {
      hoTen: f.hoTen.trim(),
      soDienThoai: f.soDienThoai.trim() || null,
      donViId: f.donViId,
      chucVuId: f.chucVuId,
    };
    if (f.coTaiKhoan) {
      Object.assign(yc, { email: f.email.trim(), vaiTro: f.vaiTro, kichHoat: f.kichHoat });
    } else if (f.taoTaiKhoan) {
      Object.assign(yc, { login: f.login.trim(), email: f.email.trim() || null, matKhau: f.matKhau, vaiTro: f.vaiTro, kichHoat: f.kichHoat });
    }
    this.dangLuu.set(true);
    try {
      const kq = await firstValueFrom(f.id === null ? this.api.taoCanBo(yc) : this.api.suaCanBo(f.id, yc));
      const taoMoiTk = !f.coTaiKhoan && f.taoTaiKhoan;
      this.thongBao.set(
        taoMoiTk
          ? `Đã lưu cán bộ ${kq.hoTen} và tạo tài khoản "${kq.login}". Gửi mật khẩu tạm cho cán bộ và nhắc đổi khi đăng nhập lần đầu.`
          : `Đã lưu cán bộ ${kq.hoTen}.`,
      );
      this.form.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  moDatLai(c: CanBoQuanTri): void {
    this.loi.set(null);
    this.datLai.set({ cb: c, matKhau: matKhauNgauNhien(), hien: true });
  }

  async xacNhanDatLai(): Promise<void> {
    const d = this.datLai()!;
    if (d.matKhau.length < 8) {
      this.loi.set('Mật khẩu phải từ 8 ký tự');
      return;
    }
    this.dangLuu.set(true);
    try {
      await firstValueFrom(this.api.datMatKhau(d.cb.id, d.matKhau));
      this.thongBao.set(`Đã đặt lại mật khẩu cho tài khoản "${d.cb.login}".`);
      this.datLai.set(null);
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  async xacNhanKhoa(): Promise<void> {
    const c = this.khoa()!;
    this.dangLuu.set(true);
    try {
      await firstValueFrom(
        this.api.suaCanBo(c.id, { hoTen: c.hoTen, soDienThoai: c.soDienThoai, donViId: c.donViId, chucVuId: c.chucVuId, kichHoat: !c.kichHoat }),
      );
      this.thongBao.set(c.kichHoat ? `Đã khóa tài khoản "${c.login}".` : `Đã mở khóa tài khoản "${c.login}".`);
      this.khoa.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }
}
