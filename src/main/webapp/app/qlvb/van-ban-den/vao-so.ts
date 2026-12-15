import { ChangeDetectionStrategy, Component, OnDestroy, computed, effect, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { Router, RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { HopChuyen, ThongTinChuyen } from '../van-ban/hop-chuyen';
import {
  ChiTietVanBan,
  ChuyenXuLy,
  KetQuaKiemTraTep,
  LuaChon,
  QuyTrinhService,
  TEN_DO_KHAN,
  TEN_DO_MAT,
  TEN_HANH_DONG,
  VanBanDen,
  thongBaoLoi,
} from '../quy-trinh.service';

/**
 * Vào sổ văn bản đến liên thông trên một màn hình: xem văn bản và nhật ký bên gửi, kết quả tự kiểm
 * tra chữ ký số, chọn sổ đến, đóng dấu đến, rồi vào sổ – có thể chuyển ngay lãnh đạo xử lý – hoặc từ chối.
 */
@Component({
  selector: 'jhi-vao-so-van-ban-den',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './vao-so.html',
  imports: [DatePipe, FormsModule, RouterLink, HopChuyen],
})
export default class VaoSoVanBanDen implements OnDestroy {
  /** id bản ghi nơi nhận (DonViNhan) */
  readonly id = input.required<string>();

  readonly tenDoKhan = TEN_DO_KHAN;
  readonly tenDoMat = TEN_DO_MAT;
  readonly tenHanhDong = TEN_HANH_DONG;

  private readonly qt = inject(QuyTrinhService);
  private readonly router = inject(Router);
  private readonly sanitizer = inject(DomSanitizer);
  private anhUrl: string | null = null;

  /** null = đang tải; undefined = không còn trong danh sách chờ tiếp nhận */
  readonly den = signal<VanBanDen | null | undefined>(null);
  readonly di = signal<ChiTietVanBan | null>(null);
  readonly chuKy = signal<Record<number, KetQuaKiemTraTep>>({});
  readonly anh = signal<SafeUrl | null>(null);
  readonly soDen = signal<LuaChon[]>([]);
  readonly chonSo = signal<number | null>(null);
  readonly dongDau = signal(true);
  readonly moChuyen = signal(false);
  readonly moTuChoi = signal(false);
  readonly lyDo = signal('');
  readonly dangXuLy = signal(false);
  readonly loi = signal<string | null>(null);

  readonly soTiepTheo = computed(() => this.soDen().find(s => s.id === this.chonSo())?.phu ?? null);

  /** Mọi tệp đã kiểm tra xong và tất cả chữ ký hợp lệ. */
  readonly kiemTra = computed<'dang' | 'hop-le' | 'khong-hop-le'>(() => {
    const tep = this.di()?.tep ?? [];
    const kq = this.chuKy();
    if (!tep.length || tep.some(t => !kq[t.id])) {
      return 'dang';
    }
    return tep.every(t => kq[t.id].chuKy.length > 0 && kq[t.id].tatCaHopLe) ? 'hop-le' : 'khong-hop-le';
  });

  readonly thongTinChuyen = computed<ThongTinChuyen | null>(() => {
    const d = this.den();
    const v = this.di();
    return d && v ? { ma: 'Chưa vào sổ', trichYeu: d.trichYeu, soKyHieu: d.soKyHieu, hinhThuc: v.hinhThuc, doKhan: v.doKhan } : null;
  });

  constructor() {
    effect(() => this.tai(Number(this.id())));
    this.qt.soVanBan('DEN').subscribe(ds => {
      this.soDen.set(ds);
      this.chonSo.set(ds[0]?.id ?? null);
    });
  }

  ngOnDestroy(): void {
    if (this.anhUrl) {
      URL.revokeObjectURL(this.anhUrl);
    }
  }

  private tai(id: number): void {
    this.qt.vanBanDen('cho-tiep-nhan').subscribe({
      next: ds => {
        const d = ds.find(x => x.donViNhanId === id);
        this.den.set(d);
        if (!d) {
          return;
        }
        this.qt.chiTiet(d.vanBanDiId).subscribe({
          next: v => {
            this.di.set(v);
            for (const t of v.tep) {
              this.qt.chuKyCuaTep(t.id).subscribe(kq => this.chuKy.update(m => ({ ...m, [t.id]: kq })));
            }
            if (v.tep[0]) {
              this.qt.anhTrang(v.tep[0].id, 0).subscribe(blob => {
                this.anhUrl = URL.createObjectURL(blob);
                this.anh.set(this.sanitizer.bypassSecurityTrustUrl(this.anhUrl));
              });
            }
          },
          error: err => this.loi.set(thongBaoLoi(err)),
        });
      },
      error: err => this.loi.set(thongBaoLoi(err)),
    });
  }

  /** Vào sổ; có `chuyen` thì chuyển luôn người xử lý trong cùng lần. */
  async vaoSo(chuyen: ChuyenXuLy | null): Promise<void> {
    const so = this.chonSo();
    if (so === null) {
      this.loi.set('Cơ quan chưa có sổ văn bản đến');
      return;
    }
    this.loi.set(null);
    this.dangXuLy.set(true);
    try {
      const kq = await firstValueFrom(this.qt.vaoSo(this.den()!.donViNhanId, so, this.dongDau(), chuyen));
      if (kq.trangThai !== 'DA_TIEP_NHAN') {
        this.moChuyen.set(false);
        this.loi.set(kq.ghiChu ?? 'Văn bản bị từ chối do chữ ký số không hợp lệ');
        this.den.set(undefined);
        return;
      }
      this.router.navigate(['/van-ban', kq.vanBanDenId]);
    } catch (err) {
      this.loi.set(thongBaoLoi(err));
    } finally {
      this.dangXuLy.set(false);
    }
  }

  async tuChoi(): Promise<void> {
    if (!this.lyDo().trim()) {
      this.loi.set('Nhập lý do từ chối');
      return;
    }
    this.dangXuLy.set(true);
    try {
      await firstValueFrom(this.qt.tuChoi(this.den()!.donViNhanId, this.lyDo()));
      this.router.navigate(['/van-ban-den/tu-choi']);
    } catch (err) {
      this.loi.set(thongBaoLoi(err));
    } finally {
      this.dangXuLy.set(false);
    }
  }
}
