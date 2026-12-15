import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { CanBo, DoKhan, HINH_THUC, LuaChon, QuyTrinhService, TEN_DO_KHAN, Tep, ThongTinSoan, thongBaoLoi, DoMat, TEN_DO_MAT } from '../quy-trinh.service';

/** Soạn văn bản đi: trích yếu, tệp PDF (tải lên hoặc sinh mẫu), rồi trình một lãnh đạo kèm ý kiến. */
@Component({
  selector: 'jhi-soan-van-ban',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './soan.html',
  imports: [FormsModule, RouterLink],
})
export default class SoanVanBan {
  readonly id = input<string>();

  readonly trichYeu = signal('');
  readonly hinhThuc = signal<string>('Kế hoạch');
  readonly doKhan = signal<DoKhan>('THUONG');
  readonly doMat = signal<DoMat>('THUONG');
  readonly linhVuc = signal('');
  readonly dsDoMat = Object.entries(TEN_DO_MAT) as [DoMat, string][];
  readonly dsLinhVuc = ['Hành chính – tổ chức', 'Tài chính – ngân sách', 'Công nghệ thông tin', 'Chuyển đổi số', 'Nội vụ – cán bộ', 'Kế hoạch – đầu tư'];
  readonly hanXuLy = signal<string>('');
  /** yyyy-MM-dd theo giờ máy, làm mốc nhỏ nhất cho ô hạn xử lý */
  readonly homNay = new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10);
  readonly dsHinhThuc = HINH_THUC;
  readonly dsDoKhan = Object.entries(TEN_DO_KHAN) as [DoKhan, string][];
  readonly lanhDao = signal<CanBo[]>([]);
  /** Cơ quan nhận liên thông dự kiến; văn thư xác nhận lại khi phát hành. */
  readonly coQuanNhan = signal<LuaChon[]>([]);
  readonly duKienNhan = signal<Set<number>>(new Set());
  /** Lãnh đạo nhận văn bản khi trình (người xử lý tiếp theo). */
  readonly nguoiNhan = signal<number | null>(null);
  /** Lãnh đạo dự kiến ký chính: chỉ dùng để in họ tên lên dự thảo mẫu. */
  readonly kyChinhDuKien = signal<number | null>(null);
  readonly yKien = signal('');
  readonly tepCu = signal<Tep[]>([]);
  readonly tepMoi = signal<File[]>([]);
  readonly sinhMau = signal(false);
  readonly dangLuu = signal(false);
  readonly loi = signal<string | null>(null);
  readonly lyDoTraLai = signal<string | null>(null);
  readonly keoTha = signal(false);

  readonly nhanKhaDung = computed(() => this.lanhDao().filter(c => c.id !== this.qt.toi()?.id));
  readonly nhanDuocChon = computed(() => this.lanhDao().find(c => c.id === this.nguoiNhan()) ?? null);
  readonly coTep = computed(() => this.tepCu().length + this.tepMoi().length > 0 || this.sinhMau());

  readonly qt = inject(QuyTrinhService);
  private readonly router = inject(Router);

  constructor() {
    // người dùng sửa lại thông tin thì bỏ thông báo lỗi kiểm tra cũ
    effect(() => {
      this.trichYeu();
      this.coTep();
      this.nguoiNhan();
      this.kyChinhDuKien();
      untracked(() => this.loi.set(null));
    });
    this.qt.nguoiKyKhaDung().subscribe({
      next: ds => this.lanhDao.set(ds),
      error: err => this.loi.set(thongBaoLoi(err)),
    });
    this.qt.coQuanNhan().subscribe(ds => this.coQuanNhan.set(ds));
    effect(() => {
      const id = this.id();
      if (id) {
        this.taiDuThao(Number(id));
      }
    });
  }

  private taiDuThao(id: number): void {
    this.qt.chiTiet(id).subscribe({
      next: v => {
        this.trichYeu.set(v.trichYeu);
        this.hinhThuc.set(v.hinhThuc ?? 'Công văn');
        this.doKhan.set(v.doKhan ?? 'THUONG');
        this.doMat.set(v.doMat ?? 'THUONG');
        this.linhVuc.set(v.linhVuc ?? '');
        this.hanXuLy.set(v.hanXuLy ?? '');
        this.tepCu.set(v.tep);
        this.duKienNhan.set(new Set(v.noiNhan.filter(d => d.trangThai === 'DU_KIEN').map(d => d.donViId)));
        this.lyDoTraLai.set(v.trangThai === 'TRA_LAI' ? v.lyDoTraLai : null);
      },
      error: err => this.loi.set(thongBaoLoi(err)),
    });
  }

  doiDuKien(id: number, co: boolean): void {
    this.duKienNhan.update(s => {
      const moi = new Set(s);
      if (co) {
        moi.add(id);
      } else {
        moi.delete(id);
      }
      return moi;
    });
  }

  chonTep(ds: FileList | null): void {
    if (!ds) {
      return;
    }
    const pdf = Array.from(ds).filter(f => f.name.toLowerCase().endsWith('.pdf'));
    if (pdf.length < ds.length) {
      this.loi.set('Chỉ nhận tệp PDF');
    }
    this.tepMoi.update(cu => [...cu, ...pdf]);
  }

  tha(e: DragEvent): void {
    e.preventDefault();
    this.keoTha.set(false);
    this.chonTep(e.dataTransfer?.files ?? null);
  }

  boTepMoi(i: number): void {
    this.tepMoi.update(ds => ds.filter((_, j) => j !== i));
  }

  async xoaTepCu(t: Tep): Promise<void> {
    try {
      await firstValueFrom(this.qt.xoaTep(t.id));
      this.tepCu.update(ds => ds.filter(x => x.id !== t.id));
    } catch (err) {
      this.loi.set(thongBaoLoi(err));
    }
  }

  async luu(trinh: boolean): Promise<void> {
    this.loi.set(null);
    if (!this.trichYeu().trim()) {
      this.loi.set('Chưa nhập trích yếu');
      return;
    }
    if (!this.coTep()) {
      this.loi.set('Văn bản cần ít nhất một tệp PDF (tải lên hoặc sinh dự thảo mẫu)');
      return;
    }
    const nhan = this.nguoiNhan();
    if (trinh && nhan === null) {
      this.loi.set('Chọn lãnh đạo nhận văn bản trước khi trình');
      return;
    }
    const kyMau = this.kyChinhDuKien() ?? nhan;
    if (this.sinhMau() && kyMau === null) {
      this.loi.set('Chọn lãnh đạo dự kiến ký chính để in họ tên lên dự thảo mẫu');
      return;
    }
    this.dangLuu.set(true);
    try {
      const tt: ThongTinSoan = { trichYeu: this.trichYeu(), hinhThuc: this.hinhThuc(), doKhan: this.doKhan(), hanXuLy: this.hanXuLy() || null, doMat: this.doMat(), linhVuc: this.linhVuc() || null };
      let id = this.id() ? Number(this.id()) : null;
      if (id === null) {
        id = (await firstValueFrom(this.qt.soan(tt))).id;
      } else {
        await firstValueFrom(this.qt.suaTrichYeu(id, tt));
      }
      await firstValueFrom(this.qt.datDuKienNhan(id, [...this.duKienNhan()]));
      for (const f of this.tepMoi()) {
        await firstValueFrom(this.qt.taiLenTep(id, f));
      }
      if (this.sinhMau() && kyMau !== null) {
        await firstValueFrom(this.qt.sinhTepMau(id, kyMau));
      }
      if (trinh && nhan !== null) {
        await firstValueFrom(this.qt.trinh(id, { nguoiNhanId: nhan, yKien: this.yKien(), phoiHopIds: [], xemDeBietIds: [] }));
      }
      this.qt.lamMoiThongKe();
      this.router.navigate(['/van-ban', id]);
    } catch (err) {
      this.loi.set(thongBaoLoi(err));
    } finally {
      this.dangLuu.set(false);
    }
  }

  kichThuoc(b: number): string {
    return b > 1048576 ? `${(b / 1048576).toFixed(1)} MB` : `${Math.max(1, Math.round(b / 1024))} KB`;
  }
}
