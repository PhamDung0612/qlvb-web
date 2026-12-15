import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { thongBaoLoi } from '../quy-trinh.service';
import { CanBoQuanTri, DonVi, QuanTriApi, boDau } from './quan-tri.service';

interface NutCay {
  dv: DonVi;
  con: DonVi[];
}

interface FormDonVi {
  id: number | null;
  ten: string;
  ma: string;
  thuTu: number | null;
  parentId: number | null;
}

/** Đơn vị dạng cây: cơ quan (không có cấp trên) → phòng ban; số cán bộ từng đơn vị; thêm / sửa / xóa. */
@Component({
  selector: 'jhi-quan-tri-don-vi',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './don-vi.html',
  imports: [FormsModule, RouterLink],
})
export default class DonViQuanTri {
  private readonly api = inject(QuanTriApi);

  readonly ds = signal<DonVi[] | null>(null);
  readonly canBo = signal<CanBoQuanTri[]>([]);
  readonly tim = signal('');
  readonly form = signal<FormDonVi | null>(null);
  readonly xoa = signal<DonVi | null>(null);
  readonly dangLuu = signal(false);
  readonly loi = signal<string | null>(null);
  readonly thongBao = signal<string | null>(null);

  readonly coQuan = computed(() => (this.ds() ?? []).filter(d => !d.parent).sort((a, b) => (a.thuTu ?? 0) - (b.thuTu ?? 0)));

  readonly cay = computed<NutCay[]>(() => {
    const q = boDau(this.tim().trim());
    const tatCa = this.ds() ?? [];
    return this.coQuan()
      .map(cq => ({
        dv: cq,
        con: tatCa.filter(d => d.parent?.id === cq.id).sort((a, b) => (a.thuTu ?? 0) - (b.thuTu ?? 0)),
      }))
      .map(n =>
        !q || boDau(n.dv.ten + ' ' + (n.dv.ma ?? '')).includes(q)
          ? n
          : { ...n, con: n.con.filter(c => boDau(c.ten + ' ' + (c.ma ?? '')).includes(q)) },
      )
      .filter(n => !q || n.con.length || boDau(n.dv.ten + ' ' + (n.dv.ma ?? '')).includes(q));
  });

  readonly soCanBo = computed(() => {
    const m = new Map<number, number>();
    for (const c of this.canBo()) {
      if (c.donViId != null) {
        m.set(c.donViId, (m.get(c.donViId) ?? 0) + 1);
      }
    }
    return m;
  });

  constructor() {
    this.tai();
  }

  tai(): void {
    this.api.danhSach<DonVi>('don-vis').subscribe({ next: ds => this.ds.set(ds), error: e => this.loi.set(thongBaoLoi(e)) });
    this.api.canBo().subscribe(ds => this.canBo.set(ds));
  }

  soCb(id: number): number {
    return this.soCanBo().get(id) ?? 0;
  }

  /** Tổng cán bộ của cơ quan (gồm cán bộ gắn thẳng cơ quan và các phòng). */
  tongCb(n: NutCay): number {
    return this.soCb(n.dv.id) + n.con.reduce((t, c) => t + this.soCb(c.id), 0);
  }

  moThem(parentId: number | null): void {
    this.loi.set(null);
    this.form.set({ id: null, ten: '', ma: '', thuTu: null, parentId });
  }

  moSua(d: DonVi): void {
    this.loi.set(null);
    this.form.set({ id: d.id, ten: d.ten, ma: d.ma ?? '', thuTu: d.thuTu, parentId: d.parent?.id ?? null });
  }

  capNhat<K extends keyof FormDonVi>(k: K, v: FormDonVi[K]): void {
    this.form.update(f => (f ? { ...f, [k]: v } : f));
  }

  async luu(): Promise<void> {
    const f = this.form()!;
    if (!f.ten.trim()) {
      this.loi.set('Chưa nhập tên đơn vị');
      return;
    }
    if (f.id !== null && f.parentId === f.id) {
      this.loi.set('Đơn vị không thể là cấp trên của chính nó');
      return;
    }
    const ban = {
      ten: f.ten.trim(),
      ma: f.ma.trim() || null,
      thuTu: f.thuTu === null || (f.thuTu as unknown) === '' ? null : Number(f.thuTu),
      parent: f.parentId ? { id: f.parentId } : null,
    };
    this.dangLuu.set(true);
    try {
      if (f.id === null) {
        await firstValueFrom(this.api.them<DonVi>('don-vis', ban));
        this.thongBao.set(`Đã thêm đơn vị "${ban.ten}".`);
      } else {
        await firstValueFrom(this.api.sua<DonVi>('don-vis', { ...ban, id: f.id } as DonVi));
        this.thongBao.set(`Đã cập nhật đơn vị "${ban.ten}".`);
      }
      this.form.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }

  async xacNhanXoa(): Promise<void> {
    const d = this.xoa()!;
    this.dangLuu.set(true);
    try {
      await firstValueFrom(this.api.xoa('don-vis', d.id));
      this.thongBao.set(`Đã xóa đơn vị "${d.ten}".`);
      this.xoa.set(null);
      this.tai();
    } catch (e) {
      this.loi.set(thongBaoLoi(e));
    } finally {
      this.dangLuu.set(false);
    }
  }
}
