import { ChangeDetectionStrategy, Component, OnDestroy, computed, effect, inject, input, output, signal, untracked } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';

import { firstValueFrom } from 'rxjs';

import { LichSu, LoaiKy, QuyTrinhService, TEN_LOAI_KY, ViTriKy, thongBaoLoi } from '../quy-trinh.service';

export interface TepCanKy {
  tepId: number;
  tenTep: string;
  /** null = tự động (thấy họ tên thì ký chính, không thì ký nháy vào "./."); KY_DONG_DAU = văn thư đóng dấu. */
  loaiKy: LoaiKy | null;
  vanBanId: number;
  trichYeu: string;
}

interface KetQuaMotTep {
  tep: TepCanKy;
  trangThai: 'cho' | 'dang-ky' | 'xong' | 'loi';
  thongBao?: string;
  lichSu?: LichSu;
}

/**
 * Popup ký số theo thiết kế Stitch: bên trái là ảnh thật của trang sẽ ký với khung nét đứt đặt ở vị trí
 * hệ thống tự tìm (kéo thả để đổi vị trí), bên phải là thông tin chứng thư, tùy chọn và nút ký.
 */
@Component({
  selector: 'jhi-popup-ky',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './popup-ky.html',
  imports: [DatePipe, DecimalPipe],
})
export default class PopupKy implements OnDestroy {
  readonly danhSach = input.required<TepCanKy[]>();
  /** Ô tích "Ký số phụ lục" trên màn chi tiết: true thì ký cả các tệp phụ lục đang đến lượt. */
  readonly kyPhuLuc = input(true);
  /** Ô tích "Chọn vị trí ký số": bật thì cho kéo khung, tắt thì ký đúng vị trí tự động. */
  readonly choKeo = input(true);
  /** Ô tích "Điền số KH ngày VB" (văn thư): điền số, ngày ban hành vào văn bản khi đóng dấu. */
  readonly dienSoKyHieu = input(true);
  /** Văn thư nơi nhận đóng dấu "ĐẾN" (không phải ký số). */
  readonly dauDen = input(false);
  readonly dong = output<boolean>();

  readonly qt = inject(QuyTrinhService);
  readonly tenLoaiKy = TEN_LOAI_KY;
  readonly chon = signal<Set<number>>(new Set());
  readonly dangXem = signal<TepCanKy | null>(null);
  readonly viTri = signal<ViTriKy | null>(null);
  /** Vị trí người dùng đã kéo, theo từng tệp (pt, gốc dưới trái). */
  readonly viTriChon = signal<Record<number, { trang: number; x: number; y: number }>>({});
  readonly trang = signal(0);
  readonly anhTrang = signal<string | null>(null);
  readonly tiLe = signal(1);
  readonly ketQua = signal<KetQuaMotTep[] | null>(null);
  readonly bayGio = new Date();

  readonly dangKy = computed(() => this.ketQua()?.some(k => k.trangThai === 'dang-ky' || k.trangThai === 'cho') ?? false);
  readonly daXong = computed(() => {
    const kq = this.ketQua();
    return kq !== null && kq.every(k => k.trangThai === 'xong' || k.trangThai === 'loi');
  });
  readonly soThanhCong = computed(() => this.ketQua()?.filter(k => k.trangThai === 'xong').length ?? 0);

  /** Khung đang hiển thị (pt): vị trí đã kéo nếu có, ngược lại vị trí tự động. */
  readonly khung = computed(() => {
    const v = this.viTri();
    const t = this.dangXem();
    if (!v || !t) {
      return null;
    }
    const chon = this.viTriChon()[t.tepId];
    return { trang: chon?.trang ?? v.trang, x: chon?.x ?? v.x, y: chon?.y ?? v.y, rong: v.rong, cao: v.cao, daKeo: !!chon };
  });
  /** Loại ký sẽ thực hiện trên tệp đang xem: theo máy chủ xác định (vị trí tìm được) hoặc theo ô tích. */
  readonly loaiDangXem = computed<LoaiKy | null>(() => this.viTri()?.loaiKy ?? this.dangXem()?.loaiKy ?? null);
  readonly hienKhung = computed(() => this.khung()?.trang === this.trang());
  /** Kéo được khung: người dùng đã tích "Chọn vị trí ký số", hoặc hệ thống không tìm thấy chỗ ký trên tệp này. */
  readonly keoDuoc = computed(() => this.choKeo() || this.viTri()?.timThay === false);

  private readonly blobUrl: string[] = [];
  private keo: { x0: number; y0: number; kx: number; ky: number; px: number } | null = null;

  constructor() {
    effect(() => {
      const ds = this.danhSach();
      const phuLuc = this.kyPhuLuc();
      untracked(() => {
        this.chon.set(new Set((phuLuc ? ds : ds.slice(0, 1)).map(t => t.tepId)));
        if (ds.length) {
          this.xem(ds[0]);
        }
      });
    });
  }

  ngOnDestroy(): void {
    this.blobUrl.forEach(u => URL.revokeObjectURL(u));
  }

  xem(t: TepCanKy): void {
    this.dangXem.set(t);
    this.viTri.set(null);
    this.qt.viTriKy(t.tepId, t.loaiKy === 'KY_NHAY' ? true : null).subscribe(v => {
      this.viTri.set(v);
      this.moTrang(this.viTriChon()[t.tepId]?.trang ?? v.trang);
    });
  }

  moTrang(so: number): void {
    const t = this.dangXem();
    const v = this.viTri();
    if (!t || !v || so < 0 || so >= v.soTrang) {
      return;
    }
    this.trang.set(so);
    this.anhTrang.set(null);
    this.qt.anhTrang(t.tepId, so).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      this.blobUrl.push(url);
      this.anhTrang.set(url);
    });
  }

  phong(buoc: number): void {
    this.tiLe.set(Math.min(1.6, Math.max(0.6, Math.round((this.tiLe() + buoc) * 10) / 10)));
  }

  // ---- Kéo thả khung chữ ký (đổi pixel ↔ pt theo bề rộng ảnh đang hiển thị) ----

  batDauKeo(e: PointerEvent, anh: HTMLElement): void {
    const k = this.khung();
    const v = this.viTri();
    if (!k || !v || this.ketQua() || !this.keoDuoc()) {
      return;
    }
    (e.target as HTMLElement).setPointerCapture(e.pointerId);
    this.keo = { x0: e.clientX, y0: e.clientY, kx: k.x, ky: k.y, px: anh.clientWidth / v.rongTrang };
    e.preventDefault();
  }

  dangKeo(e: PointerEvent): void {
    const v = this.viTri();
    const t = this.dangXem();
    if (!this.keo || !v || !t) {
      return;
    }
    const dx = (e.clientX - this.keo.x0) / this.keo.px;
    const dy = (e.clientY - this.keo.y0) / this.keo.px;
    const x = Math.min(Math.max(0, this.keo.kx + dx), v.rongTrang - v.rong);
    const y = Math.min(Math.max(0, this.keo.ky - dy), v.caoTrang - v.cao);
    this.viTriChon.update(m => ({ ...m, [t.tepId]: { trang: this.trang(), x: Math.round(x), y: Math.round(y) } }));
  }

  thaKeo(): void {
    this.keo = null;
  }

  /** Bấm vào trang khác trang tự động thì chuyển khung sang trang đang xem. */
  datKhungVaoTrang(): void {
    const t = this.dangXem();
    const k = this.khung();
    if (t && k && k.trang !== this.trang() && this.keoDuoc()) {
      this.viTriChon.update(m => ({ ...m, [t.tepId]: { trang: this.trang(), x: k.x, y: k.y } }));
    }
  }

  datLaiTuDong(): void {
    const t = this.dangXem();
    if (t) {
      this.viTriChon.update(m => {
        const moi = { ...m };
        delete moi[t.tepId];
        return moi;
      });
      this.moTrang(this.viTri()?.trang ?? 0);
    }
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

  async ky(): Promise<void> {
    const ds = this.danhSach().filter(t => this.chon().has(t.tepId));
    if (!ds.length) {
      return;
    }
    this.ketQua.set(ds.map(tep => ({ tep, trangThai: 'cho' })));
    for (let i = 0; i < ds.length; i++) {
      this.capNhat(i, { trangThai: 'dang-ky' });
      try {
        const t = ds[i];
        // không tìm thấy chỗ ký mà người dùng chưa kéo: ký tại khung đang hiển thị
        const khung = this.khung();
        const viTri =
          this.viTriChon()[t.tepId] ??
          (t.tepId === this.dangXem()?.tepId && this.viTri()?.timThay === false && khung ? { trang: khung.trang, x: khung.x, y: khung.y } : undefined);
        const ls = await firstValueFrom(
          this.dauDen()
            ? this.qt.dongDauDen(t.tepId, viTri)
            : t.loaiKy === 'KY_DONG_DAU'
            ? this.qt.dongDau(t.tepId, this.dienSoKyHieu(), viTri)
            : this.qt.ky(t.tepId, t.loaiKy === 'KY_NHAY' ? true : null, viTri),
        );
        this.capNhat(i, { trangThai: 'xong', lichSu: ls, thongBao: ls.thongBao ?? undefined });
      } catch (err) {
        this.capNhat(i, { trangThai: 'loi', thongBao: thongBaoLoi(err) });
      }
    }
    // xem lại trang sau khi ký để thấy chữ ký thật
    const t = this.dangXem();
    if (t) {
      this.moTrang(this.trang());
    }
  }

  dongPopup(): void {
    if (!this.dangKy()) {
      this.dong.emit(this.soThanhCong() > 0);
    }
  }

  private capNhat(i: number, gt: Partial<KetQuaMotTep>): void {
    this.ketQua.update(kq => kq!.map((k, j) => (j === i ? { ...k, ...gt } : k)));
  }
}
