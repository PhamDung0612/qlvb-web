import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { thongBaoLoi } from '../quy-trinh.service';
import { CanBoQuanTri, ChucVu, QuanTriApi } from './quan-tri.service';

/** Chức vụ và cấp bậc (cấp bậc nhỏ = lãnh đạo cao hơn), số cán bộ đang giữ. */
@Component({
  selector: 'jhi-quan-tri-chuc-vu',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './chuc-vu.html',
  imports: [FormsModule, RouterLink],
})
export default class ChucVuQuanTri {
  private readonly api = inject(QuanTriApi);

  readonly ds = signal<ChucVu[] | null>(null);
  readonly canBo = signal<CanBoQuanTri[]>([]);
  readonly form = signal<{ id: number | null; ten: string; ma: string; capBac: number | null } | null>(null);
  readonly xoa = signal<ChucVu | null>(null);
  readonly dangLuu = signal(false);
  readonly loi = signal<string | null>(null);
  readonly thongBao = signal<string | null>(null);

  readonly sapXep = computed(() => [...(this.ds() ?? [])].sort((a, b) => (a.capBac ?? 99) - (b.capBac ?? 99)));

  constructor() {
    this.tai();
  }

  tai(): void {
    this.api.danhSach<ChucVu>('chuc-vus').subscribe({ next: ds => this.ds.set(ds), error: e => this.loi.set(thongBaoLoi(e)) });
    this.api.canBo().subscribe(ds => this.canBo.set(ds));
  }

  soCb(id: number): number {
    return this.canBo().filter(c => c.chucVuId === id).length;
  }

  moThem(): void {
    this.loi.set(null);
    this.form.set({ id: null, ten: '', ma: '', capBac: null });
  }

  moSua(c: ChucVu): void {
    this.loi.set(null);
    this.form.set({ id: c.id, ten: c.ten, ma: c.ma ?? '', capBac: c.capBac });
  }

  capNhat(k: 'ten' | 'ma' | 'capBac', v: string | number | null): void {
    this.form.update(f => (f ? { ...f, [k]: v } : f));
  }

  async luu(): Promise<void> {
    const f = this.form()!;
    if (!f.ten.trim()) {
      this.loi.set('Chưa nhập tên chức vụ');
      return;
    }
    const ban = { ten: f.ten.trim(), ma: f.ma.trim().toUpperCase() || null, capBac: f.capBac === null || (f.capBac as unknown) === '' ? null : Number(f.capBac) };
    this.dangLuu.set(true);
    try {
      if (f.id === null) {
        await firstValueFrom(this.api.them<ChucVu>('chuc-vus', ban));
      } else {
        await firstValueFrom(this.api.sua<ChucVu>('chuc-vus', { ...ban, id: f.id } as ChucVu));
      }
      this.thongBao.set(`Đã lưu chức vụ "${ban.ten}".`);
      this.form.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  async xacNhanXoa(): Promise<void> {
    const c = this.xoa()!;
    this.dangLuu.set(true);
    try {
      await firstValueFrom(this.api.xoa('chuc-vus', c.id));
      this.thongBao.set(`Đã xóa chức vụ "${c.ten}".`);
      this.xoa.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }
}
