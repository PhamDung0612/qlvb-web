import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { thongBaoLoi } from '../quy-trinh.service';
import { DonVi, QuanTriApi, SoVanBan } from './quan-tri.service';

interface FormSo {
  id: number | null;
  ten: string;
  loai: 'DI' | 'DEN';
  nam: number;
  soHienTai: number;
  soBanDau: number;
  donViId: number | null;
}

/** Sổ văn bản đi / đến của từng cơ quan; số hiện tại quyết định số cấp tiếp theo. */
@Component({
  selector: 'jhi-quan-tri-so-van-ban',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './so-van-ban.html',
  imports: [FormsModule, RouterLink],
})
export default class SoVanBanQuanTri {
  private readonly api = inject(QuanTriApi);

  readonly ds = signal<SoVanBan[] | null>(null);
  readonly donVi = signal<DonVi[]>([]);
  readonly locNam = signal<number | null>(null);
  readonly form = signal<FormSo | null>(null);
  readonly xoa = signal<SoVanBan | null>(null);
  readonly dangLuu = signal(false);
  readonly loi = signal<string | null>(null);
  readonly thongBao = signal<string | null>(null);
  readonly namNay = new Date().getFullYear();

  readonly coQuan = computed(() => this.donVi().filter(d => !d.parent));
  readonly dsNam = computed(() => [...new Set((this.ds() ?? []).map(s => s.nam))].sort((a, b) => b - a));
  readonly nhom = computed(() => {
    const nam = this.locNam();
    const so = (this.ds() ?? []).filter(s => nam === null || s.nam === nam);
    return this.coQuan()
      .map(cq => ({
        cq,
        so: so.filter(s => s.donVi?.id === cq.id).sort((a, b) => b.nam - a.nam || a.loai.localeCompare(b.loai)),
      }))
      .filter(n => n.so.length);
  });

  constructor() {
    this.tai();
  }

  tai(): void {
    this.api.danhSach<SoVanBan>('so-van-bans').subscribe({ next: ds => this.ds.set(ds), error: e => this.loi.set(thongBaoLoi(e)) });
    this.api.danhSach<DonVi>('don-vis').subscribe(ds => this.donVi.set(ds));
  }

  moThem(): void {
    this.loi.set(null);
    this.form.set({ id: null, ten: `Sổ văn bản đi năm ${this.namNay}`, loai: 'DI', nam: this.namNay, soHienTai: 0, soBanDau: 0, donViId: this.coQuan()[0]?.id ?? null });
  }

  moSua(s: SoVanBan): void {
    this.loi.set(null);
    this.form.set({ id: s.id, ten: s.ten, loai: s.loai, nam: s.nam, soHienTai: s.soHienTai, soBanDau: s.soHienTai, donViId: s.donVi?.id ?? null });
  }

  /** Đang sửa sổ và hạ số hiện tại xuống thấp hơn trước: nguy cơ cấp trùng số. */
  giamSo(f: FormSo): boolean {
    return f.id !== null && Number(f.soHienTai) < f.soBanDau;
  }

  capNhat<K extends keyof FormSo>(k: K, v: FormSo[K]): void {
    this.form.update(f => (f ? { ...f, [k]: v } : f));
  }

  async luu(): Promise<void> {
    const f = this.form()!;
    if (!f.ten.trim() || !f.donViId) {
      this.loi.set('Nhập tên sổ và chọn cơ quan');
      return;
    }
    const soHienTai = Number(f.soHienTai);
    if (!Number.isInteger(soHienTai) || soHienTai < 0) {
      this.loi.set('Số hiện tại phải là số nguyên ≥ 0');
      return;
    }
    const ban = { ten: f.ten.trim(), loai: f.loai, nam: Number(f.nam), soHienTai, donVi: { id: f.donViId } };
    this.dangLuu.set(true);
    try {
      if (f.id === null) {
        await firstValueFrom(this.api.them<SoVanBan>('so-van-bans', ban));
      } else {
        await firstValueFrom(this.api.sua<SoVanBan>('so-van-bans', { ...ban, id: f.id } as SoVanBan));
      }
      this.thongBao.set(`Đã lưu sổ "${ban.ten}".`);
      this.form.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  async xacNhanXoa(): Promise<void> {
    const s = this.xoa()!;
    this.dangLuu.set(true);
    try {
      await firstValueFrom(this.api.xoa('so-van-bans', s.id));
      this.thongBao.set(`Đã xóa sổ "${s.ten}".`);
      this.xoa.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }
}
