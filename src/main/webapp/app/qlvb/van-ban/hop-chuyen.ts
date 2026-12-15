import { ChangeDetectionStrategy, Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { forkJoin } from 'rxjs';

import { CanBo, ChiTietVanBan, ChuyenXuLy, QuyTrinhService, TEN_DO_KHAN, thongBaoLoi } from '../quy-trinh.service';

export type KieuChuyen = 'trinh' | 'van-thu' | 'den' | 'noi-bo';
/** Phần thông tin văn bản hộp cần hiển thị (văn bản đến chưa vào sổ cũng dùng được). */
export type ThongTinChuyen = Pick<ChiTietVanBan, 'ma' | 'trichYeu' | 'soKyHieu' | 'hinhThuc' | 'doKhan'>;
type VaiTro = 'CHINH' | 'PHOI_HOP' | 'XEM';

interface NhomDonVi {
  ten: string;
  thanhVien: CanBo[];
}

interface NguoiNhanChon {
  canBo: CanBo;
  vaiTro: VaiTro;
}

const TEN_VAI_TRO: Record<VaiTro, string> = { CHINH: 'Xử lý chính', PHOI_HOP: 'Phối hợp', XEM: 'Xem để biết' };
const THU_TU_VAI_TRO: Record<VaiTro, number> = { CHINH: 0, PHOI_HOP: 1, XEM: 2 };

const MAU_Y_KIEN: Record<KieuChuyen, string[]> = {
  trinh: [
    'Kính trình lãnh đạo xem xét, ký ban hành.',
    'Đã ký nháy, kính trình lãnh đạo ký ban hành.',
    'Đề nghị các đồng chí phối hợp cho ý kiến trước khi trình ký.',
  ],
  'van-thu': ['Đã ký, chuyển văn thư cấp số, đóng dấu và phát hành.', 'Chuyển văn thư phát hành theo nơi nhận dự kiến.'],
  'noi-bo': [],
  den: [
    'Kính trình lãnh đạo xem xét, chỉ đạo.',
    'Giao đơn vị chủ trì xử lý, báo cáo kết quả.',
    'Đề nghị các đơn vị phối hợp, gửi ý kiến về đơn vị chủ trì.',
  ],
};

/** Bỏ dấu tiếng Việt để tìm "nguyen van" vẫn ra "Nguyễn Văn". */
function boDau(s: string): string {
  return s
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .toLowerCase();
}

/**
 * Hộp "Chuyển xử lý": cây đơn vị → cán bộ của cơ quan, mỗi người chọn một vai trò
 * (Xử lý chính / Phối hợp / Xem để biết), danh sách nhận ở bên phải và ý kiến xử lý.
 * Dùng chung cho trình lãnh đạo, chuyển văn thư và chuyển xử lý văn bản đến.
 */
@Component({
  selector: 'jhi-hop-chuyen',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './hop-chuyen.html',
  imports: [FormsModule],
})
export class HopChuyen implements OnInit {
  readonly kieu = input.required<KieuChuyen>();
  readonly vanBan = input.required<ThongTinChuyen>();
  readonly dangXuLy = input(false);
  readonly loi = input<string | null>(null);
  /** Ý kiến người dùng đã gõ ở ô "Ý kiến / Nội dung xử lý" ngoài trang chi tiết – điền sẵn, vẫn sửa được. */
  readonly yKienBanDau = input('');
  readonly dong = output();
  readonly gui = output<ChuyenXuLy>();

  readonly tenVaiTro = TEN_VAI_TRO;
  readonly tenDoKhan = TEN_DO_KHAN;
  readonly toiDa = 1000;

  private readonly qt = inject(QuyTrinhService);

  /** null = đang tải */
  readonly canBo = signal<CanBo[] | null>(null);
  /** người được chọn làm xử lý chính (lãnh đạo khi trình / chuyển đến, văn thư khi chuyển văn thư) */
  readonly duocXuLyChinh = signal<Set<number>>(new Set());
  readonly chon = signal<Map<number, VaiTro>>(new Map());
  readonly timKiem = signal('');
  readonly thuGon = signal<Set<string>>(new Set());
  readonly moThongTin = signal(false);
  readonly moMau = signal(false);
  readonly yKien = signal('');
  readonly loiTai = signal<string | null>(null);
  readonly loiChon = signal<string | null>(null);

  readonly tieuDe = computed(() => {
    switch (this.kieu()) {
      case 'trinh':
        return 'Trình lãnh đạo';
      case 'van-thu':
        return 'Chuyển văn thư phát hành';
      case 'noi-bo':
        return 'Chọn nơi nhận nội bộ';
      default:
        return 'Chuyển xử lý';
    }
  });

  readonly mauYKien = computed(() => MAU_Y_KIEN[this.kieu()]);

  readonly nhom = computed<NhomDonVi[]>(() => {
    const toi = this.qt.toi()?.id;
    const q = boDau(this.timKiem().trim());
    const theoDonVi = new Map<string, NhomDonVi>();
    for (const c of this.canBo() ?? []) {
      if (c.id === toi) {
        continue;
      }
      if (q && !boDau(`${c.hoTen} ${c.chucVu ?? ''} ${c.donVi ?? ''} ${c.login}`).includes(q)) {
        continue;
      }
      const ten = c.donVi ?? 'Khác';
      if (!theoDonVi.has(ten)) {
        theoDonVi.set(ten, { ten, thanhVien: [] });
      }
      theoDonVi.get(ten)!.thanhVien.push(c);
    }
    // lãnh đạo cơ quan (gắn thẳng vào cơ quan) đứng đầu cây, sau đó tới các phòng ban
    const coQuan = this.qt.toi()?.coQuan;
    return [...theoDonVi.values()].sort((a, b) => Number(b.ten === coQuan) - Number(a.ten === coQuan));
  });

  readonly danhSachNhan = computed<NguoiNhanChon[]>(() => {
    const theoId = new Map((this.canBo() ?? []).map(c => [c.id, c]));
    const ds: NguoiNhanChon[] = [];
    for (const [id, vaiTro] of this.chon()) {
      const c = theoId.get(id);
      if (c) {
        ds.push({ canBo: c, vaiTro });
      }
    }
    return ds.sort((a, b) => THU_TU_VAI_TRO[a.vaiTro] - THU_TU_VAI_TRO[b.vaiTro]);
  });

  readonly nguoiXuLyChinh = computed(() => this.danhSachNhan().find(n => n.vaiTro === 'CHINH')?.canBo ?? null);

  /** chọn sẵn (mở lại hộp nơi nhận nội bộ) */
  readonly daChon = input<number[]>([]);

  readonly laNoiBo = computed(() => this.kieu() === 'noi-bo');

  ngOnInit(): void {
    this.yKien.set(this.yKienBanDau().trim().slice(0, this.toiDa));
    if (this.laNoiBo()) {
      this.qt.canBoCoQuan().subscribe({
        next: tatCa => {
          this.canBo.set(tatCa);
          for (const id of this.daChon()) {
            this.datVaiTro(id, 'XEM', true);
          }
        },
        error: err => {
          this.canBo.set([]);
          this.loiTai.set(thongBaoLoi(err));
        },
      });
      return;
    }
    const chinh$ = this.kieu() === 'van-thu' ? this.qt.vanThu() : this.qt.nguoiKyKhaDung();
    forkJoin([this.qt.canBoCoQuan(), chinh$]).subscribe({
      next: ([tatCa, chinh]) => {
        const toi = this.qt.toi()?.id;
        const duoc = new Set(chinh.map(c => c.id).filter(id => id !== toi));
        this.duocXuLyChinh.set(duoc);
        this.canBo.set(tatCa);
        // chuyển văn thư: mọi văn thư cơ quan đều xử lý được, chọn sẵn người đầu tiên
        if (this.kieu() === 'van-thu' && duoc.size > 0) {
          this.datVaiTro([...duoc][0], 'CHINH', true);
        }
      },
      error: err => {
        this.canBo.set([]);
        this.loiTai.set(thongBaoLoi(err));
      },
    });
  }

  vaiTroCua(id: number): VaiTro | undefined {
    return this.chon().get(id);
  }

  duocChonChinh(id: number): boolean {
    return this.duocXuLyChinh().has(id);
  }

  datVaiTro(id: number, vaiTro: VaiTro, co: boolean): void {
    this.loiChon.set(null);
    this.chon.update(cu => {
      const moi = new Map(cu);
      if (co) {
        if (vaiTro === 'CHINH') {
          for (const [k, v] of moi) {
            if (v === 'CHINH') {
              moi.delete(k);
            }
          }
        }
        moi.set(id, vaiTro);
      } else if (moi.get(id) === vaiTro) {
        moi.delete(id);
      }
      return moi;
    });
  }

  /** Ô "P.Ban": cả đơn vị cùng một vai trò (trừ người đang xử lý chính). */
  caDonVi(n: NhomDonVi, vaiTro: VaiTro): boolean {
    const ds = n.thanhVien.filter(c => this.chon().get(c.id) !== 'CHINH');
    return ds.length > 0 && ds.every(c => this.chon().get(c.id) === vaiTro);
  }

  datCaDonVi(n: NhomDonVi, vaiTro: VaiTro, co: boolean): void {
    for (const c of n.thanhVien) {
      if (this.chon().get(c.id) !== 'CHINH') {
        this.datVaiTro(c.id, vaiTro, co);
      }
    }
  }

  soChonTrongDonVi(n: NhomDonVi): number {
    return n.thanhVien.filter(c => this.chon().has(c.id)).length;
  }

  dangThuGon(n: NhomDonVi): boolean {
    return this.thuGon().has(n.ten) && !this.timKiem().trim();
  }

  doiThuGon(n: NhomDonVi): void {
    this.thuGon.update(cu => {
      const moi = new Set(cu);
      if (moi.has(n.ten)) {
        moi.delete(n.ten);
      } else {
        moi.add(n.ten);
      }
      return moi;
    });
  }

  boChon(id: number): void {
    this.chon.update(cu => {
      const moi = new Map(cu);
      moi.delete(id);
      return moi;
    });
  }

  xoaTatCa(): void {
    this.chon.set(new Map());
  }

  chonMau(m: string): void {
    const cu = this.yKien().trim();
    this.yKien.set((cu ? `${cu}\n${m}` : m).slice(0, this.toiDa));
    this.moMau.set(false);
  }

  xacNhan(): void {
    const chinh = this.nguoiXuLyChinh();
    if (!chinh && this.kieu() !== 'van-thu' && !this.laNoiBo()) {
      this.loiChon.set(this.kieu() === 'trinh' ? 'Chọn một lãnh đạo ở cột "Xử lý chính".' : 'Chọn người xử lý chính.');
      return;
    }
    const theo = (vt: VaiTro): number[] =>
      this.danhSachNhan()
        .filter(n => n.vaiTro === vt)
        .map(n => n.canBo.id);
    this.gui.emit({ nguoiNhanId: chinh?.id ?? null, yKien: this.yKien(), phoiHopIds: theo('PHOI_HOP'), xemDeBietIds: theo('XEM') });
  }
}
