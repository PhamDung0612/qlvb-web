import { ChangeDetectionStrategy, Component, ElementRef, OnDestroy, computed, effect, inject, input, signal, viewChild } from '@angular/core';
import { DatePipe, DecimalPipe, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { Router, RouterLink } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { AccountService } from 'app/core/auth/account.service';
import { Authority } from 'app/shared/jhipster/constants';
import PopupKy, { TepCanKy } from '../ky-so/popup-ky';
import { HopChuyen, KieuChuyen } from './hop-chuyen';
import {
  ChuKy,
  ChuyenXuLy,
  ChiTietVanBan,
  HanhDongLuanChuyen,
  KetQuaKiemTraTep,
  LoaiKy,
  LuaChon,
  LuanChuyen,
  QuyTrinhService,
  RaSoatTheThuc,
  TEN_DO_KHAN,
  TEN_HANH_DONG,
  TEN_LOAI_KY,
  TEN_TRANG_THAI,
  Tep,
  ViTriKy,
  luuBlob,
  soNgayConLai,
  thongBaoLoi,
  TEN_DO_MAT,
  CanBo,
  VanBanDen,
} from '../quy-trinh.service';

interface BuocXuLy {
  thoiGian: string | null;
  icon: string;
  tieuDe: string;
  phu: string | null;
  yKien: string | null;
  kieu: 'xong' | 'ky' | 'tra-lai' | 'hien-tai';
}

const ICON_HANH_DONG: Record<HanhDongLuanChuyen, string> = {
  TRINH: 'forward',
  TRA_LAI: 'undo',
  CHUYEN_VAN_THU: 'move_to_inbox',
  CAP_SO: 'tag',
  LAY_LAI: 'replay',
  KET_THUC: 'task_alt',
  PHAT_HANH: 'send',
  PHOI_HOP: 'group_add',
  XEM_DE_BIET: 'visibility',
  CHO_Y_KIEN: 'rate_review',
  RA_SOAT_DAT: 'fact_check',
  RA_SOAT_KHONG_DAT: 'report',
  PHAT_HANH_NOI_BO: 'group',
  XU_LY_LAI: 'restart_alt',
};

function moTaLuanChuyen(l: LuanChuyen, den: boolean): string {
  switch (l.hanhDong) {
    case 'TRINH':
      return den ? `${l.nguoiGui} chuyển ${l.nguoiNhan ?? ''} xử lý chính` : `${l.nguoiGui} trình ${l.nguoiNhan ?? ''}`;
    case 'TRA_LAI':
      return `${l.nguoiGui} trả lại ${l.nguoiNhan ?? ''}`;
    case 'CAP_SO':
      return `${l.nguoiGui} cấp số`;
    case 'LAY_LAI':
      return `${l.nguoiGui} lấy lại văn bản đã chuyển cho ${l.nguoiNhan ?? ''}`;
    case 'KET_THUC':
      return `${l.nguoiGui} kết thúc xử lý`;
    case 'CHUYEN_VAN_THU':
      return `${l.nguoiGui} chuyển văn thư${l.nguoiNhan ? ' – ' + l.nguoiNhan : ''}`;
    case 'PHOI_HOP':
      return `${l.nguoiGui} chuyển ${l.nguoiNhan ?? ''} phối hợp`;
    case 'XEM_DE_BIET':
      return `${l.nguoiGui} chuyển ${l.nguoiNhan ?? ''} xem để biết`;
    case 'PHAT_HANH_NOI_BO':
      return `${l.nguoiGui} phát hành nội bộ tới ${l.nguoiNhan ?? ''}`;
    case 'XU_LY_LAI':
      return `${l.nguoiGui} mở lại văn bản để xử lý tiếp`;
    case 'RA_SOAT_DAT':
      return `${l.nguoiGui} rà soát thể thức: đạt`;
    case 'RA_SOAT_KHONG_DAT':
      return `${l.nguoiGui} rà soát thể thức: không đạt`;
    case 'CHO_Y_KIEN':
      return `${l.nguoiGui} cho ý kiến phối hợp gửi ${l.nguoiNhan ?? ''}`;
    default:
      return `${l.nguoiGui} phát hành`;
  }
}

const MA_LOAI: [string, string][] = [
  ['kế hoạch', 'KH'],
  ['báo cáo', 'BC'],
  ['quyết định', 'QĐ'],
  ['thông báo', 'TB'],
  ['tờ trình', 'TTr'],
  ['chương trình', 'CTr'],
];

/** Thông tin văn bản đi (ký số) theo thiết kế Stitch: thông tin chung, cấu hình ký, tệp, mô phỏng vị trí ký, tiến trình, ý kiến. */
@Component({
  selector: 'jhi-chi-tiet-van-ban',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './chi-tiet.html',
  imports: [RouterLink, DatePipe, DecimalPipe, FormsModule, PopupKy, HopChuyen],
})
export default class ChiTietVanBanComponent implements OnDestroy {
  readonly id = input.required<string>();
  /** ?ky=1 từ nút "Ký số" ở danh sách: mở popup ký ngay. */
  readonly ky = input<string>();

  readonly qt = inject(QuyTrinhService);
  readonly tenLoaiKy = TEN_LOAI_KY;
  readonly tenTrangThai = TEN_TRANG_THAI;
  readonly tenDoKhan = TEN_DO_KHAN;
  readonly tenDoMat = TEN_DO_MAT;
  /** phát hành: cán bộ nhận nội bộ đã chọn, và hộp chọn đang mở */
  readonly phNoiBo = signal<{ id: number; hoTen: string }[]>([]);
  readonly moChonNoiBo = signal(false);
  readonly tenHanhDong = TEN_HANH_DONG;

  readonly vb = signal<ChiTietVanBan | null>(null);
  readonly loi = signal<string | null>(null);
  readonly thongBao = signal<string | null>(null);
  readonly chuKy = signal<Record<number, KetQuaKiemTraTep>>({});
  readonly tab = signal<'thong-tin' | 'lich-su' | 'xem'>('thong-tin');
  /** khung cuộn của "Tiến trình xử lý" */
  private readonly khungTienTrinh = viewChild<ElementRef<HTMLElement>>('khungTienTrinh');
  readonly tepXem = signal<{ tep: Tep; phienBan?: number } | null>(null);
  readonly urlXem = signal<SafeResourceUrl | null>(null);
  /**
   * Điện thoại (Chrome Android, Safari iPhone) không hiện PDF trong iframe: dựng ảnh từng trang ở máy chủ rồi hiện ảnh.
   * null = đang dùng iframe (máy tính); mảng = các trang đã tải xong.
   */
  readonly anhCacTrang = signal<string[] | null>(null);
  readonly dangTaiTrang = signal(false);
  private readonly laDienThoai = typeof window !== 'undefined' && window.matchMedia('(max-width: 767px), (pointer: coarse)').matches;
  readonly lichSuTep = signal<Tep | null>(null);
  /** tệp đang mở menu "⋮"; tệp đang xem thông tin ký số (cửa sổ như iOffice) */
  readonly menuTep = signal<number | null>(null);
  readonly ttKySo = signal<Tep | null>(null);

  // cấu hình ký số (chỉ có tác dụng trước khi ký, không lưu CSDL – như SRS)
  readonly kyPhuLuc = signal(true);
  readonly chonViTri = signal(false);
  /** Ô tích "Ký nháy": mặc định theo chức vụ (máy chủ gợi ý), người ký đổi được trước khi ký. */
  readonly kyNhay = signal(false);
  readonly dienSoKyHieu = signal(true);

  readonly yKien = signal('');
  readonly moPhong = signal<{ anh: string; viTri: ViTriKy | null } | null>(null);

  readonly popupKy = signal<TepCanKy[] | null>(null);
  readonly moPhatHanh = signal(false);
  readonly moCapSo = signal(false);
  readonly soVanBan = signal<LuaChon[]>([]);
  readonly coQuanNhan = signal<LuaChon[]>([]);
  readonly phSo = signal<number | null>(null);
  readonly phKyHieu = signal('');
  readonly phNoiNhan = signal<Set<number>>(new Set());
  readonly dangXuLy = signal(false);

  // hộp chọn người nhận khi trình lãnh đạo / chuyển văn thư
  readonly moChuyen = signal<KieuChuyen | null>(null);
  readonly popupDauDen = signal(false);
  /** hộp rà soát thể thức; null = đóng */
  readonly raSoat = signal<RaSoatTheThuc | null>(null);
  /** vừa ký duyệt xong: tải lại xong thì mở hộp chuyển tiếp */
  private chuyenSauKy = false;

  readonly tienTrinh = computed(() => this.vb()?.tep[0]?.nguoiKy ?? []);
  readonly tepDenLuot = computed<TepCanKy[]>(() => {
    const v = this.vb();
    // văn thư: đóng dấu; lãnh đạo: tích "Ký nháy" thì buộc ký nháy, không tích thì tự động theo vị trí tìm được
    const loai = (t: Tep): LoaiKy | null => (t.luotCuaToi === 'KY_DONG_DAU' ? 'KY_DONG_DAU' : this.kyNhay() ? 'KY_NHAY' : null);
    return (v?.tep ?? [])
      .filter(t => t.luotCuaToi)
      .map(t => ({ tepId: t.id, tenTep: t.tenTep, loaiKy: loai(t), vanBanId: v!.id, trichYeu: v!.trichYeu }));
  });
  readonly luotCuaToi = computed(() => this.tepDenLuot()[0]?.loaiKy ?? null);
  readonly nguoiKyChinh = computed(() => this.tienTrinh().find(n => n.daKy && n.loaiKy === 'KY_CHINH') ?? null);
  readonly conLai = computed(() => {
    const v = this.vb();
    return v && v.trangThai !== 'DA_BAN_HANH' ? soNgayConLai(v.hanXuLy) : null;
  });
  readonly nhanTrangThai = computed(() => {
    const v = this.vb();
    if (!v) {
      return '';
    }
    if (v.trangThai === 'CHO_KY') {
      return this.nguoiKyChinh() ? 'Đã ký chính' : `Chờ ${v.nguoiXuLy ?? 'lãnh đạo'} xử lý`;
    }
    if (v.huong === 'DEN' && !v.nguoiXuLy) {
      // lượt kết thúc / xử lý lại gần nhất quyết định văn bản đến đã xong hay chưa
      const cuoi = v.luanChuyen.filter(l => l.hanhDong === 'KET_THUC' || l.hanhDong === 'XU_LY_LAI').pop();
      if (cuoi?.hanhDong === 'KET_THUC') {
        return 'Đã kết thúc';
      }
    }
    return this.tenTrangThai[v.trangThai];
  });

  /** Tiến trình xử lý: soạn, các lần chuyển (nhật ký luân chuyển) và các lượt ký trên tệp chính, theo thời gian. */
  readonly buocXuLy = computed<BuocXuLy[]>(() => {
    const v = this.vb();
    if (!v) {
      return [];
    }
    const ds: BuocXuLy[] = [
      v.huong === 'DEN'
        ? { thoiGian: v.ngayTao, icon: 'move_to_inbox', tieuDe: `${v.nguoiTao ?? ''} vào sổ số đến ${v.so ?? ''}`, phu: v.coQuanBanHanh, yKien: null, kieu: 'xong' }
        : { thoiGian: v.ngayTao, icon: 'edit_document', tieuDe: `${v.nguoiTao ?? ''} soạn dự thảo`, phu: v.donViSoan, yKien: null, kieu: 'xong' },
    ];
    for (const l of v.luanChuyen) {
      ds.push({
        thoiGian: l.thoiGian,
        icon: ICON_HANH_DONG[l.hanhDong],
        tieuDe: moTaLuanChuyen(l, v.huong === 'DEN'),
        phu: l.chucVuGui,
        yKien: l.yKien,
        kieu: l.hanhDong === 'TRA_LAI' || l.hanhDong === 'RA_SOAT_KHONG_DAT' ? 'tra-lai' : 'xong',
      });
    }
    const tepChinh = v.tep[0]?.id;
    for (const k of v.lichSu) {
      if (k.ketQua === 'THANH_CONG' && k.tepId === tepChinh && !k.loaiKy) {
        ds.push({ thoiGian: k.thoiGian, icon: 'approval', tieuDe: `${k.nguoiKy} đóng dấu đến`, phu: k.thongBao, yKien: null, kieu: 'ky' });
      }
      if (k.ketQua === 'THANH_CONG' && k.tepId === tepChinh && k.loaiKy) {
        ds.push({
          thoiGian: k.thoiGian,
          icon: k.loaiKy === 'KY_DONG_DAU' ? 'approval' : 'draw',
          tieuDe: `${k.nguoiKy} ${this.tenLoaiKy[k.loaiKy].toLowerCase()}`,
          phu: `Chữ ký số · serial ${k.soSerial ?? ''}`,
          yKien: null,
          kieu: 'ky',
        });
      }
    }
    ds.sort((a, b) => (a.thoiGian ?? '').localeCompare(b.thoiGian ?? ''));
    let hienTai: string | null = null;
    if (v.huong === 'DEN') {
      hienTai = v.nguoiXuLy ? `Đang ở ${v.nguoiXuLy}${v.chucVuNguoiXuLy ? ' (' + v.chucVuNguoiXuLy + ')' : ''}` : null;
    } else if (v.trangThai === 'CHO_KY') {
      hienTai = `Đang ở ${v.nguoiXuLy ?? ''}${v.chucVuNguoiXuLy ? ' (' + v.chucVuNguoiXuLy + ')' : ''}`;
    } else if (v.trangThai === 'DA_KY') {
      hienTai = 'Chờ văn thư cấp số, ký đóng dấu, phát hành';
    } else if (v.trangThai === 'TRA_LAI') {
      hienTai = `Chờ ${v.nguoiTao ?? ''} chỉnh sửa và trình lại`;
    } else if (v.trangThai === 'DU_THAO') {
      hienTai = `Chờ ${v.nguoiTao ?? ''} trình lãnh đạo`;
    }
    if (hienTai) {
      const laToi =
        this.tepDenLuot().length > 0 || v.quyen.phatHanh || v.quyen.chuyenVanThu || v.quyen.sua || v.quyen.capSo || v.quyen.chuyenDen;
      ds.push({ thoiGian: null, icon: 'pending', tieuDe: hienTai, phu: laToi ? 'Đến lượt bạn' : null, yKien: null, kieu: 'hien-tai' });
    }
    return ds;
  });

  private readonly taiKhoan = inject(AccountService);
  /** Danh sách để quay về trên đường dẫn, theo vai trò (khớp menu trái). */
  readonly danhSachVe = computed<[string, string]>(() => {
    if (this.taiKhoan.hasAnyAuthority(Authority.LANH_DAO)) {
      return ['cho-toi-xu-ly', 'Chờ tôi xử lý'];
    }
    if (this.taiKhoan.hasAnyAuthority(Authority.VAN_THU)) {
      return ['cho-phat-hanh', 'Chờ phát hành'];
    }
    return ['da-trinh', 'Đã trình ký'];
  });

  private readonly sanitizer = inject(DomSanitizer);
  private readonly location = inject(Location);
  private readonly router = inject(Router);
  private readonly blobUrl: string[] = [];
  private daMoPopupTuDong = false;

  constructor() {
    effect(() => this.tai(Number(this.id())));
    // tiến trình dài thì cuộn sẵn xuống cuối để thấy bước đang xử lý
    effect(() => {
      const khung = this.khungTienTrinh()?.nativeElement;
      if (khung && this.buocXuLy().length) {
        setTimeout(() => (khung.scrollTop = khung.scrollHeight));
      }
    });
  }

  ngOnDestroy(): void {
    this.blobUrl.forEach(u => URL.revokeObjectURL(u));
  }

  /** Người xem có việc gì làm được với văn bản không (ký, trình, trả lại, cấp số, phát hành, cho ý kiến…). */
  readonly coThaoTac = computed(() => {
    const v = this.vb();
    return !!v && (this.tepDenLuot().length > 0 || Object.values(v.quyen).some(Boolean));
  });

  /** Văn thư nơi nhận mở văn bản đi đang chờ cơ quan mình tiếp nhận: chỉ đường sang màn Vào sổ. */
  readonly choTiepNhan = signal<VanBanDen | null>(null);

  private timChoTiepNhan(v: ChiTietVanBan): void {
    this.choTiepNhan.set(null);
    if (v.huong !== 'DI' || !this.taiKhoan.hasAnyAuthority(Authority.VAN_THU)) {
      return;
    }
    this.qt.vanBanDen('cho-tiep-nhan').subscribe({
      next: ds => this.choTiepNhan.set(ds.find(d => d.vanBanDiId === v.id) ?? null),
      error: () => this.choTiepNhan.set(null),
    });
  }

  tai(id: number): void {
    this.qt.chiTiet(id).subscribe({
      next: v => {
        this.vb.set(v);
        this.timChoTiepNhan(v);
        this.loi.set(null);
        this.kyNhay.set(false);
        // mở văn bản xem để biết là tính đã đọc: cập nhật số chưa đọc trên menu, chuông
        this.qt.lamMoiThongKe();
        for (const t of v.tep) {
          this.qt.chuKyCuaTep(t.id).subscribe(kq => this.chuKy.update(m => ({ ...m, [t.id]: kq })));
        }
        this.taiMoPhong(v);
        if (this.tab() === 'xem' && this.tepXem()) {
          const t = v.tep.find(x => x.id === this.tepXem()!.tep.id);
          if (t) {
            this.xem(t);
          }
        }
        if (this.ky() && !this.daMoPopupTuDong) {
          this.daMoPopupTuDong = true;
          if (v.quyen.capSo) {
            this.moHopCapSo();
          } else if (v.quyen.raSoat) {
            this.moHopRaSoat();
          } else if (this.tepDenLuot().length) {
            this.kyTep();
          } else if (v.quyen.phatHanh) {
            this.moHopPhatHanh();
          } else {
            this.moChuyenTiep(v);
          }
        }
        if (this.chuyenSauKy) {
          this.chuyenSauKy = false;
          if (this.tepDenLuot().length) {
            // còn tệp chưa ký: chưa sang bước sau
          } else if (v.quyen.phatHanh) {
            this.moHopPhatHanh();
          } else {
            this.moChuyenTiep(v);
          }
        }
      },
      error: err => {
        // mở văn bản khác mà không xem được thì bỏ nội dung văn bản cũ, chỉ hiện thông báo
        if (this.vb()?.id !== id) {
          this.vb.set(null);
        }
        this.loi.set(thongBaoLoi(err));
      },
    });
  }

  /** Khung "Mô phỏng vị trí ký": ảnh trang của tệp chính, có khung nét đứt nếu đang đến lượt ký. */
  private taiMoPhong(v: ChiTietVanBan): void {
    const tep = v.tep[0];
    if (!tep) {
      this.moPhong.set(null);
      return;
    }
    const hienAnh = (trang: number, viTri: ViTriKy | null): void => {
      this.qt.anhTrang(tep.id, trang).subscribe(blob => {
        const url = URL.createObjectURL(blob);
        this.blobUrl.push(url);
        this.moPhong.set({ anh: url, viTri });
      });
    };
    if (tep.luotCuaToi || v.quyen.dongDau || v.quyen.phatHanh) {
      this.qt.viTriKy(tep.id).subscribe({ next: vt => hienAnh(vt.trang, vt), error: () => hienAnh(0, null) });
    } else {
      this.qt.viTriKy(tep.id).subscribe({ next: vt => hienAnh(vt.soTrang - 1, null), error: () => hienAnh(0, null) });
    }
  }

  xem(tep: Tep, phienBan?: number): void {
    this.tab.set('xem');
    this.tepXem.set({ tep, phienBan });
    this.urlXem.set(null);
    this.anhCacTrang.set(null);
    // ảnh trang chỉ dựng được cho bản mới nhất; xem phiên bản cũ trên điện thoại thì dùng nút tải về
    if (this.laDienThoai && !phienBan) {
      this.taiAnhTrang(tep.id, 0);
      return;
    }
    this.qt.noiDungTep(tep.id, phienBan).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      this.blobUrl.push(url);
      this.urlXem.set(this.sanitizer.bypassSecurityTrustResourceUrl(`${url}#view=FitH`));
    });
  }

  /** Tải lần lượt ảnh từng trang cho tới khi hết trang (máy chủ báo trang không tồn tại), tối đa 50 trang. */
  private taiAnhTrang(tepId: number, trang: number): void {
    if (trang === 0) {
      this.anhCacTrang.set([]);
    }
    if (trang >= 50 || this.tepXem()?.tep.id !== tepId) {
      this.dangTaiTrang.set(false);
      return;
    }
    this.dangTaiTrang.set(true);
    this.qt.anhTrang(tepId, trang).subscribe({
      next: blob => {
        if (this.tepXem()?.tep.id !== tepId) {
          return;
        }
        const url = URL.createObjectURL(blob);
        this.blobUrl.push(url);
        this.anhCacTrang.update(ds => [...(ds ?? []), url]);
        this.taiAnhTrang(tepId, trang + 1);
      },
      error: () => this.dangTaiTrang.set(false),
    });
  }

  taiVe(tep: Tep, phienBan?: number): void {
    this.qt.taiVeTep(tep.id, phienBan).subscribe(res => luuBlob(res, tep.tenTep));
  }

  /** Số hai chữ số như iOffice: 01, 02… */
  soHaiChuSo(n: number): string {
    return n < 10 ? `0${n}` : String(n);
  }

  nhanTrangThaiKy(c: ChuKy): string {
    if (!c.hopLe) {
      return c.toanVen ? 'Chữ ký không hợp lệ' : 'Tệp bị sửa sau khi ký';
    }
    return c.thuHoi ? 'Hợp lệ · chứng thư đã bị thu hồi' : 'Chữ ký số hợp lệ';
  }

  mauTrangThaiKy(c: ChuKy): string {
    if (!c.hopLe) {
      return 'bg-red-100 text-red-700';
    }
    return c.thuHoi ? 'bg-amber-100 text-amber-800' : 'bg-emerald-100 text-emerald-800';
  }

  kichThuoc(b: number): string {
    return b > 1048576 ? `${(b / 1048576).toFixed(1)} MB` : `${Math.max(1, Math.round(b / 1024))} KB`;
  }

  themYKien(text: string): void {
    this.yKien.update(y => (y ? `${y} ${text}` : text).slice(0, 500));
  }

  dong(): void {
    this.location.back();
  }

  luuTam(): void {
    this.router.navigate(['/van-ban-di/soan', this.vb()!.id]);
  }

  /** Người dùng ký bằng VNPT SmartCA (khóa ở VNPT): ký bằng cách tải về – ký trên ứng dụng SmartCA – tải lên. */
  readonly kySmartCa = computed(() => this.qt.toi()?.kySmartCa ?? false);
  private readonly hopSmartCaId = signal<number | null>(null);
  /** tệp đang mở trong hộp ký SmartCA (lấy từ chi tiết mới nhất để có giao dịch và hạn) */
  readonly tepSmartCa = computed(() => this.vb()?.tep.find(t => t.id === this.hopSmartCaId()) ?? null);
  readonly tepDaKySmartCa = signal<File | null>(null);
  readonly loiSmartCa = signal<string | null>(null);
  readonly dangSmartCa = signal(false);
  /** kết quả kiểm tra sau khi tải lên thành công: hiện cho người ký xem trước khi chuyển bước tiếp */
  readonly ketQuaSmartCa = signal<{ chuKy: ChuKy; tong: number; tatCaHopLe: boolean; chuyenTiep: boolean } | null>(null);

  moHopSmartCa(t: Tep): void {
    this.loiSmartCa.set(null);
    this.tepDaKySmartCa.set(null);
    this.ketQuaSmartCa.set(null);
    this.hopSmartCaId.set(t.id);
  }

  dongHopSmartCa(): void {
    this.hopSmartCaId.set(null);
    this.ketQuaSmartCa.set(null);
  }

  /** Sau khi xem kết quả chữ ký SmartCA: sang bước chuyển xử lý như khi ký trong hệ thống. */
  tiepTucSauSmartCa(): void {
    this.dongHopSmartCa();
    this.chuyenSauKy = true;
    this.tai(this.vb()!.id);
  }

  /** Bước 1: khóa tệp ở trạng thái "đang ký ngoài" rồi tải đúng phiên bản hiện tại về máy. */
  async taiVeDeKySmartCa(): Promise<void> {
    const t = this.tepSmartCa();
    if (!t) {
      return;
    }
    this.dangSmartCa.set(true);
    this.loiSmartCa.set(null);
    try {
      await firstValueFrom(this.qt.batDauKyNgoai(t.id));
      luuBlob(await firstValueFrom(this.qt.taiVeTep(t.id)), t.tenTep);
      this.tai(this.vb()!.id);
    } catch (e) {
      this.loiSmartCa.set(thongBaoLoi(e));
    } finally {
      this.dangSmartCa.set(false);
    }
  }

  /** Bước 3: tải lên tệp đã ký; máy chủ kiểm tra đúng người, đúng văn bản, chữ ký VNPT hợp lệ, OCSP. */
  async taiLenSmartCa(): Promise<void> {
    const t = this.tepSmartCa();
    const tep = this.tepDaKySmartCa();
    if (!t?.kyNgoaiId) {
      this.loiSmartCa.set('Bấm "Tải về để ký" trước, ký tệp đó bằng ứng dụng SmartCA rồi mới tải lên.');
      return;
    }
    if (!tep) {
      this.loiSmartCa.set('Chọn tệp đã ký bằng ứng dụng SmartCA.');
      return;
    }
    this.dangSmartCa.set(true);
    this.loiSmartCa.set(null);
    try {
      const chuyenTiep = this.vb()?.trangThai === 'CHO_KY';
      await firstValueFrom(this.qt.taiLenKyNgoai(t.kyNgoaiId, tep));
      this.thongBao.set('Đã nhận chữ ký VNPT SmartCA: đúng người ký, đúng văn bản. Tệp được lưu thành phiên bản mới.');
      // hiện kết quả kiểm tra chữ ký vừa nhận (và trang có hình chữ ký) ngay trong hộp, chưa tự chuyển bước
      const kq = await firstValueFrom(this.qt.chuKyCuaTep(t.id));
      const moi = kq.chuKy[kq.chuKy.length - 1];
      if (moi) {
        this.ketQuaSmartCa.set({ chuKy: moi, tong: kq.chuKy.length, tatCaHopLe: kq.tatCaHopLe, chuyenTiep });
      } else {
        this.hopSmartCaId.set(null);
      }
      this.tai(this.vb()!.id);
    } catch (e) {
      this.loiSmartCa.set(thongBaoLoi(e));
    } finally {
      this.dangSmartCa.set(false);
    }
  }

  async huySmartCa(): Promise<void> {
    const t = this.tepSmartCa();
    if (!t?.kyNgoaiId) {
      this.dongHopSmartCa();
      return;
    }
    try {
      await firstValueFrom(this.qt.huyKyNgoai(t.kyNgoaiId));
      this.tai(this.vb()!.id);
    } catch (e) {
      this.loiSmartCa.set(thongBaoLoi(e));
    }
  }

  /** Mô tả kết quả OCSP cho người đọc. */
  moTaOcsp(ocsp: string | null): string | null {
    if (!ocsp) {
      return null;
    }
    if (ocsp === 'TOT') {
      return 'OCSP: còn hiệu lực';
    }
    if (ocsp.startsWith('THU_HOI')) {
      return 'OCSP: CA báo đã thu hồi';
    }
    return ocsp === 'KHONG_CO_DICH_VU' ? 'CA không có dịch vụ OCSP' : 'OCSP: chưa kiểm tra được';
  }

  kyTep(tep?: Tep): void {
    // ký bằng VNPT SmartCA: không dùng hộp ký trong hệ thống mà mở hộp tải về – ký trên ứng dụng – tải lên
    if (this.kySmartCa()) {
      const t = tep ?? this.vb()?.tep.find(x => x.luotCuaToi && x.luotCuaToi !== 'KY_DONG_DAU');
      if (t && t.luotCuaToi !== 'KY_DONG_DAU') {
        this.moHopSmartCa(t);
        return;
      }
    }
    const ds = this.tepDenLuot();
    const sapXep = tep ? ds.filter(t => t.tepId === tep.id).concat(ds.filter(t => t.tepId !== tep.id)) : ds;
    this.popupKy.set(sapXep);
  }

  sauKhiKy(daKy: boolean): void {
    const tt = this.vb()?.trangThai;
    // lãnh đạo ký duyệt hoặc văn thư đóng dấu (không tính đóng dấu đến)
    const laKyDuyet = !this.popupDauDen() && (tt === 'CHO_KY' || tt === 'DA_KY');
    this.popupKy.set(null);
    this.popupDauDen.set(false);
    if (daKy) {
      this.thongBao.set('Đã ký số. Tệp được lưu thành phiên bản mới, chữ ký trước vẫn hợp lệ (ký nối thêm).');
      // ký xong thì mở luôn hộp của bước tiếp theo (chuyển tiếp / phát hành)
      this.chuyenSauKy = laKyDuyet;
      this.tai(this.vb()!.id);
    }
  }

  /** Lãnh đạo đã ký xong: đã có ký chính thì chuyển văn thư, chưa có thì trình lãnh đạo tiếp. */
  private moChuyenTiep(v: ChiTietVanBan): void {
    if (v.quyen.chuyenVanThu) {
      this.moChuyenVanThu();
    } else if (v.quyen.trinh && v.trangThai === 'CHO_KY') {
      this.moTrinh();
    }
  }

  async thucHien(viec: () => Promise<unknown>, thanhCong: string): Promise<void> {
    this.dangXuLy.set(true);
    this.loi.set(null);
    try {
      await viec();
      this.thongBao.set(thanhCong);
      this.yKien.set('');
      this.tai(this.vb()!.id);
    } catch (err) {
      this.loi.set(thongBaoLoi(err));
    } finally {
      this.dangXuLy.set(false);
    }
  }

  moTrinh(): void {
    this.loi.set(null);
    this.moChuyen.set('trinh');
  }

  /** Văn bản đến: chuyển lãnh đạo xử lý. */
  moChuyenDen(): void {
    this.loi.set(null);
    this.moChuyen.set('den');
  }

  /** Nhật ký có người nhận cụ thể thì có 3 mốc chưa xử lý / đang xử lý / đã xử lý. */
  coNguoiNhan(l: LuanChuyen): boolean {
    return ['TRINH', 'TRA_LAI', 'CHUYEN_VAN_THU', 'PHOI_HOP', 'XEM_DE_BIET', 'PHAT_HANH_NOI_BO'].includes(l.hanhDong);
  }

  layLai(): void {
    this.thucHien(() => firstValueFrom(this.qt.layLai(this.vb()!.id, this.yKien())), 'Đã lấy lại văn bản. Bạn tiếp tục xử lý hoặc chuyển cho người khác.');
  }

  /** Người được mời phối hợp gửi ý kiến (lấy từ ô "Ý kiến / Nội dung xử lý"). */
  choYKien(): void {
    if (!this.yKien().trim()) {
      this.loi.set('Nhập ý kiến phối hợp vào ô "Ý kiến / Nội dung xử lý" trước khi gửi.');
      return;
    }
    this.thucHien(() => firstValueFrom(this.qt.choYKien(this.vb()!.id, this.yKien())), 'Đã gửi ý kiến phối hợp cho người chuyển văn bản.');
  }

  /** Kết thúc là bước cuối: bấm lần đầu chỉ hỏi lại, bấm lần nữa (trong 4 giây) mới kết thúc. */
  readonly hoiKetThuc = signal(false);

  ketThuc(): void {
    if (!this.hoiKetThuc()) {
      this.hoiKetThuc.set(true);
      setTimeout(() => this.hoiKetThuc.set(false), 4000);
      return;
    }
    this.hoiKetThuc.set(false);
    this.thucHien(() => firstValueFrom(this.qt.ketThuc(this.vb()!.id, this.yKien())), 'Đã kết thúc xử lý văn bản đến.');
  }

  dongDauDen(): void {
    const v = this.vb()!;
    const t = v.tep[0];
    this.popupDauDen.set(true);
    this.popupKy.set([{ tepId: t.id, tenTep: t.tenTep, loaiKy: null, vanBanId: v.id, trichYeu: v.trichYeu }]);
  }

  moChuyenVanThu(): void {
    this.loi.set(null);
    this.moChuyen.set('van-thu');
  }

  xacNhanChuyen(yc: ChuyenXuLy): void {
    const id = this.vb()!.id;
    const kieu = this.moChuyen();
    const kem = yc.phoiHopIds.length + yc.xemDeBietIds.length;
    const them = kem ? ` Đã gửi kèm ${yc.phoiHopIds.length} người phối hợp, ${yc.xemDeBietIds.length} người xem để biết.` : '';
    const goi = kieu === 'den' ? this.qt.chuyenXuLyDen(id, yc) : kieu === 'trinh' ? this.qt.trinh(id, yc) : this.qt.chuyenVanThu(id, yc);
    const xong =
      kieu === 'van-thu' ? 'Đã chuyển văn thư để cấp số, ký đóng dấu và phát hành.' : kieu === 'trinh' ? 'Đã trình lãnh đạo.' : 'Đã chuyển xử lý.';
    this.thucHien(async () => {
      await firstValueFrom(goi);
      this.moChuyen.set(null);
    }, xong + them);
  }

  traLai(): void {
    if (!this.yKien().trim()) {
      this.loi.set('Nhập lý do trả lại vào ô "Ý kiến / Nội dung xử lý" trước khi bấm Trả lại.');
      return;
    }
    this.thucHien(() => firstValueFrom(this.qt.traLai(this.vb()!.id, this.yKien())), 'Đã trả lại người chuyển văn bản đến bạn.');
  }

  khoiPhuc(tep: Tep, phienBan: number): void {
    this.lichSuTep.set(null);
    this.thucHien(
      () => firstValueFrom(this.qt.khoiPhuc(tep.id, phienBan)),
      `Đã khôi phục phiên bản ${phienBan} thành phiên bản mới nhất của tệp.`,
    );
  }

  xoaTep(tep: Tep): void {
    this.thucHien(() => firstValueFrom(this.qt.xoaTep(tep.id)), `Đã xóa tệp ${tep.tenTep}.`);
  }

  moHopRaSoat(): void {
    this.loi.set(null);
    this.raSoat.set({ dat: true, loiTheThuc: '', loiDienTu: '', ghiChu: '' });
  }

  capNhatRaSoat(truong: keyof RaSoatTheThuc, giaTri: string | boolean): void {
    this.loi.set(null);
    this.raSoat.update(r => (r ? { ...r, [truong]: giaTri } : r));
  }

  /** Văn thư bước 0: rà soát thể thức. Đạt thì cấp số được; không đạt thì hệ thống tự trả về người chuyển văn thư. */
  xacNhanRaSoat(): void {
    const kq = this.raSoat()!;
    if (!kq.dat && !kq.loiTheThuc.trim() && !kq.loiDienTu.trim()) {
      this.loi.set('Kết quả không đạt cần ghi rõ lỗi thể thức hoặc lỗi chuyển văn bản điện tử.');
      return;
    }
    this.thucHien(
      async () => {
        await firstValueFrom(this.qt.raSoatTheThuc(this.vb()!.id, kq));
        this.raSoat.set(null);
      },
      kq.dat
        ? 'Rà soát thể thức đạt. Tiếp theo: cấp số văn bản.'
        : 'Rà soát không đạt – đã trả văn bản về lãnh đạo chuyển văn thư để sửa.',
    );
  }

  /** Văn thư bước 1: chọn sổ, kiểm tra ký hiệu (gợi ý theo hình thức + mã cơ quan), cấp số. */
  moHopCapSo(): void {
    const v = this.vb()!;
    const tieuDe = (v.hinhThuc ?? v.trichYeu).toLowerCase();
    const ma = MA_LOAI.find(([ten]) => tieuDe.startsWith(ten))?.[1] ?? 'CV';
    this.phKyHieu.set(`${ma}-${this.qt.toi()?.maCoQuan ?? ''}`);
    this.qt.soVanBan('DI').subscribe(ds => {
      this.soVanBan.set(ds);
      this.phSo.set(ds[0]?.id ?? null);
    });
    this.moCapSo.set(true);
  }

  capSo(): void {
    const so = this.phSo();
    if (so === null) {
      this.loi.set('Chưa chọn sổ văn bản đi');
      return;
    }
    this.thucHien(async () => {
      await firstValueFrom(this.qt.capSo(this.vb()!.id, so, this.phKyHieu()));
      this.moCapSo.set(false);
    }, 'Đã cấp số. Bước tiếp theo: ký đóng dấu (tích "Điền số KH ngày VB" để điền số và ngày vào văn bản).');
  }

  /** Văn thư bước 3: chọn cơ quan nhận liên thông và phát hành. */
  moHopPhatHanh(): void {
    // chọn sẵn nơi nhận dự kiến người soạn đã khai
    this.phNoiNhan.set(new Set(this.vb()!.noiNhan.filter(d => d.trangThai === 'DU_KIEN').map(d => d.donViId)));
    this.phNoiBo.set([]);
    this.qt.canBoCoQuan().subscribe(ds => (this.canBoCoQuan = ds));
    this.qt.coQuanNhan().subscribe(ds => this.coQuanNhan.set(ds));
    this.moPhatHanh.set(true);
  }

  doiNoiNhan(id: number, co: boolean): void {
    this.phNoiNhan.update(s => {
      const moi = new Set(s);
      if (co) {
        moi.add(id);
      } else {
        moi.delete(id);
      }
      return moi;
    });
  }

  private canBoCoQuan: CanBo[] = [];

  /** Hộp chọn nơi nhận nội bộ trả về danh sách cán bộ (cột "Nhận văn bản"). */
  chonNoiBo(yc: ChuyenXuLy): void {
    const ten = new Map(this.canBoCoQuan.map(c => [c.id, c.hoTen]));
    this.phNoiBo.set(yc.xemDeBietIds.map(id => ({ id, hoTen: ten.get(id) ?? `#${id}` })));
    this.moChonNoiBo.set(false);
  }

  idNoiBo(): number[] {
    return this.phNoiBo().map(c => c.id);
  }

  boNoiBo(id: number): void {
    this.phNoiBo.update(ds => ds.filter(c => c.id !== id));
  }

  phatHanh(): void {
    const noiNhan = [...this.phNoiNhan()];
    const noiBo = this.idNoiBo();
    if (!noiNhan.length && !noiBo.length) {
      this.loi.set('Chọn ít nhất một nơi nhận: cơ quan liên thông hoặc đơn vị, cá nhân nội bộ.');
      return;
    }
    const phan = [noiNhan.length ? `liên thông ${noiNhan.length} cơ quan` : '', noiBo.length ? `nội bộ ${noiBo.length} cán bộ` : ''].filter(Boolean);
    this.thucHien(async () => {
      await firstValueFrom(this.qt.phatHanh(this.vb()!.id, noiNhan, noiBo));
      this.moPhatHanh.set(false);
    }, `Đã phát hành, gửi ${phan.join(' và ')}.`);
  }

  xuLyLai(): void {
    this.thucHien(() => firstValueFrom(this.qt.xuLyLai(this.vb()!.id, this.yKien())), 'Đã mở lại văn bản. Bạn tiếp tục chuyển xử lý hoặc kết thúc.');
  }

  phanTramX(v: ViTriKy): number {
    return (v.x / v.rongTrang) * 100;
  }

  phanTramY(v: ViTriKy): number {
    return ((v.caoTrang - v.y - v.cao) / v.caoTrang) * 100;
  }
}
