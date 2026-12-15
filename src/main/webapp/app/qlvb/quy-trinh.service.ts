import { HttpClient, HttpResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';

import { Observable, tap } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

export type LoaiKy = 'KY_NHAY' | 'KY_CHINH' | 'KY_DONG_DAU';
export type TrangThaiVanBan = 'DU_THAO' | 'CHO_KY' | 'DA_KY' | 'DA_BAN_HANH' | 'TRA_LAI' | 'CHO_TIEP_NHAN' | 'DA_VAO_SO' | 'TU_CHOI';
export type TrangThaiNhan = 'DU_KIEN' | 'CHO_TIEP_NHAN' | 'DA_TIEP_NHAN' | 'TU_CHOI';
export type KetQuaKiemTra = 'CHUA_KIEM_TRA' | 'HOP_LE' | 'KHONG_HOP_LE';
export type DoKhan = 'THUONG' | 'KHAN' | 'THUONG_KHAN' | 'HOA_TOC';
export type DoMat = 'THUONG' | 'MAT' | 'TOI_MAT' | 'TUYET_MAT';

export interface CanBo {
  id: number;
  login: string;
  hoTen: string;
  chucVu: string | null;
  capBac: number | null;
  donViId: number | null;
  donVi: string | null;
  coQuanId: number | null;
  coQuan: string | null;
  maCoQuan: string | null;
  vaiTro: string[];
  chungThu: string | null;
  chungThuToChucCap: string | null;
  chungThuHetHan: string | null;
  /** chứng thư đang dùng là VNPT SmartCA (ký ngoài: tải về – ký trên ứng dụng – tải lên) */
  kySmartCa: boolean;
}

export interface VanBanTomTat {
  id: number;
  ma: string;
  huong: 'DI' | 'DEN';
  trichYeu: string;
  hinhThuc: string | null;
  doKhan: DoKhan | null;
  doMat: DoMat;
  soKyHieu: string | null;
  ngayVanBan: string | null;
  hanXuLy: string | null;
  ngayTao: string | null;
  trangThai: TrangThaiVanBan;
  coQuan: string;
  donViSoan: string | null;
  nguoiTao: string;
  nguoiKyChinh: string | null;
  chucVuNguoiKyChinh: string | null;
  buocHienTai: string;
  buocTiepTheo: string;
  luotCuaToi: boolean;
  /** đến lượt tôi và còn tệp tôi chưa ký; false khi đã ký xong, chỉ còn chuyển đi */
  conPhaiKy: boolean;
  soTep: number;
  soKyNhay: number;
  daKy: number;
  tongKy: number;
  /** vai trò của tôi trong danh sách chờ xử lý: XLC xử lý chính, PH phối hợp, XDB xem để biết */
  vaiTro: VaiTro | null;
}

export type VaiTro = 'XLC' | 'PH' | 'XDB';

/** Nhãn vai trò trên dòng văn bản, như iOffice: XLC xanh lá, PH xanh dương, XĐB cam. */
export const NHAN_VAI_TRO: Record<VaiTro, { ma: string; ten: string; mau: string }> = {
  XLC: { ma: 'XLC', ten: 'Xử lý chính', mau: 'bg-emerald-100 text-emerald-800 border-emerald-300' },
  PH: { ma: 'PH', ten: 'Phối hợp – chờ tôi cho ý kiến', mau: 'bg-blue-100 text-blue-800 border-blue-300' },
  XDB: { ma: 'XĐB', ten: 'Xem để biết', mau: 'bg-orange-100 text-orange-800 border-orange-300' },
};

export interface XemDeBiet {
  luanChuyenId: number;
  vanBan: VanBanTomTat;
  nguoiGui: string | null;
  yKien: string | null;
  thoiGian: string;
  thoiGianXem: string | null;
  noiBo: boolean;
}

export interface NguoiKyTep {
  id: number;
  nguoiDungId: number;
  hoTen: string;
  chucVu: string | null;
  loaiKy: LoaiKy;
  thuTu: number;
  daKy: boolean;
  thoiGianKy: string | null;
  denLuot: boolean;
}

export interface PhienBan {
  phienBan: number;
  nguoiTao: string | null;
  taoLuc: string;
  maBam: string;
  hienTai: boolean;
}

export interface Tep {
  id: number;
  tenTep: string;
  kichThuoc: number;
  maBam: string;
  trangThaiKy: 'CHUA_KY' | 'DANG_KY' | 'DA_KY_DU';
  nguoiKy: NguoiKyTep[];
  phienBan: PhienBan[];
  luotCuaToi: LoaiKy | null;
  /** giao dịch ký VNPT SmartCA (ký ngoài) tôi đang mở trên tệp này */
  kyNgoaiId: number | null;
  kyNgoaiHan: string | null;
}

export interface KyNgoai {
  id: number;
  tepId: number;
  tenTep: string;
  hanLuc: string;
  maBam: string;
}

export interface LichSu {
  id: number;
  vanBanId: number;
  trichYeu: string;
  tepId: number;
  tenTep: string;
  nguoiKy: string;
  loaiKy: LoaiKy | null;
  thoiGian: string;
  ketQua: 'THANH_CONG' | 'THAT_BAI';
  thongBao: string | null;
  soSerial: string | null;
  maBamTruoc: string | null;
  maBamSau: string | null;
}

export interface NoiNhan {
  id: number;
  donViId: number;
  donVi: string;
  trangThai: TrangThaiNhan;
  ngayGui: string | null;
  ngayNhan: string | null;
  ketQuaKiemTra: KetQuaKiemTra;
  ghiChu: string | null;
  vanBanDenId: number | null;
}

export interface ChiTietVanBan {
  id: number;
  ma: string;
  huong: 'DI' | 'DEN';
  trichYeu: string;
  hinhThuc: string | null;
  doKhan: DoKhan | null;
  doMat: DoMat;
  linhVuc: string | null;
  hanXuLy: string | null;
  ngayTao: string | null;
  donViSoan: string | null;
  so: number | null;
  soKyHieu: string | null;
  ngayVanBan: string | null;
  trangThai: TrangThaiVanBan;
  lyDoTraLai: string | null;
  coQuanBanHanh: string | null;
  ngayDen: string | null;
  coQuan: string;
  soVanBan: string | null;
  nguoiTao: string | null;
  vanBanDiId: number | null;
  nguoiXuLy: string | null;
  chucVuNguoiXuLy: string | null;
  nguoiKyChinh: string | null;
  chucVuNguoiKyChinh: string | null;
  tep: Tep[];
  noiNhan: NoiNhan[];
  lichSu: LichSu[];
  luanChuyen: LuanChuyen[];
  quyen: {
    sua: boolean;
    trinh: boolean;
    traLai: boolean;
    phatHanh: boolean;
    khoiPhuc: boolean;
    chuyenVanThu: boolean;
    capSo: boolean;
    dongDau: boolean;
    layLai: boolean;
    dongDauDen: boolean;
    chuyenDen: boolean;
    ketThuc: boolean;
    /** được mời phối hợp và chưa cho ý kiến */
    choYKien: boolean;
    /** văn thư rà soát thể thức (trước cấp số) */
    raSoat: boolean;
    /** văn bản đến đã kết thúc: mở lại để xử lý tiếp */
    xuLyLai: boolean;
  };
}

export type HanhDongLuanChuyen =
  | 'TRINH'
  | 'TRA_LAI'
  | 'CHUYEN_VAN_THU'
  | 'CAP_SO'
  | 'PHAT_HANH'
  | 'LAY_LAI'
  | 'KET_THUC'
  | 'PHOI_HOP'
  | 'XEM_DE_BIET'
  | 'CHO_Y_KIEN'
  | 'RA_SOAT_DAT'
  | 'RA_SOAT_KHONG_DAT'
  | 'PHAT_HANH_NOI_BO'
  | 'XU_LY_LAI';

/** Người nhận khi chuyển xử lý: một người xử lý chính, kèm người phối hợp và người xem để biết. */
export interface ChuyenXuLy {
  nguoiNhanId: number | null;
  yKien: string;
  phoiHopIds: number[];
  xemDeBietIds: number[];
}

export interface LuanChuyen {
  id: number;
  hanhDong: HanhDongLuanChuyen;
  nguoiGui: string;
  chucVuGui: string | null;
  nguoiNhan: string | null;
  chucVuNhan: string | null;
  yKien: string | null;
  thoiGian: string;
  /** người nhận mở văn bản lúc (đang xử lý) */
  thoiGianXem: string | null;
  /** người nhận xử lý xong lúc */
  thoiGianXuLy: string | null;
}

export const TEN_HANH_DONG: Record<HanhDongLuanChuyen, string> = {
  TRINH: 'Trình',
  TRA_LAI: 'Trả lại',
  CHUYEN_VAN_THU: 'Chuyển văn thư',
  CAP_SO: 'Cấp số',
  LAY_LAI: 'Lấy lại',
  KET_THUC: 'Kết thúc xử lý',
  PHAT_HANH: 'Phát hành',
  PHOI_HOP: 'Chuyển phối hợp',
  XEM_DE_BIET: 'Chuyển xem để biết',
  CHO_Y_KIEN: 'Cho ý kiến phối hợp',
  RA_SOAT_DAT: 'Rà soát thể thức – Đạt',
  RA_SOAT_KHONG_DAT: 'Rà soát thể thức – Không đạt',
  PHAT_HANH_NOI_BO: 'Phát hành nội bộ',
  XU_LY_LAI: 'Xử lý lại',
};

/** Văn thư rà soát thể thức trước khi cấp số. */
export interface RaSoatTheThuc {
  dat: boolean;
  loiTheThuc: string;
  loiDienTu: string;
  ghiChu: string;
}

export interface VanBanDen {
  donViNhanId: number;
  vanBanDiId: number;
  vanBanDenId: number | null;
  trichYeu: string;
  soKyHieu: string | null;
  ngayVanBan: string | null;
  coQuanBanHanh: string;
  ngayGui: string | null;
  ngayNhan: string | null;
  trangThai: TrangThaiNhan;
  ketQuaKiemTra: KetQuaKiemTra;
  ghiChu: string | null;
  soDen: number | null;
  soVanBan: string | null;
  vaiTro: VaiTro | null;
}

export interface ChuKy {
  stt: number;
  nguoiKy: string;
  toChucCap: string | null;
  soSerial: string | null;
  thoiDiemKy: string | null;
  toanVen: boolean;
  phuToanTep: boolean;
  conHan: boolean;
  tinCay: boolean;
  hopLe: boolean;
  loi: string | null;
  /** chức vụ, đơn vị, thời hạn ghi trong chứng thư người ký */
  chucVu: string | null;
  donVi: string | null;
  hieuLucTu: string | null;
  hieuLucDen: string | null;
  /** chứng thư đã bị thu hồi (quản trị hệ thống, hoặc CA công cộng báo qua OCSP) */
  thuHoi: boolean;
  /** chuỗi chứng thư dẫn về CA công cộng (vd VNPT SmartCA) */
  caCongCong: boolean;
  /** kết quả OCSP: TOT | THU_HOI: … | KHONG_CO_DICH_VU | KHONG_RO: … | null */
  ocsp: string | null;
  /** trang có hình chữ ký (đếm từ 1); null khi chữ ký ẩn */
  trang: number | null;
}

export interface KetQuaKiemTraTep {
  tenTep: string;
  kichThuoc: number;
  maBam: string;
  tatCaHopLe: boolean;
  /** có nội dung nối thêm sau chữ ký cuối */
  noiThemSauChuKy: boolean;
  /** tệp trên máy chủ khớp mã băm nhật ký ký số; null với tệp tải lên kiểm tra */
  khopNhatKy: boolean | null;
  chuKy: ChuKy[];
  /** phần thêm sau chữ ký cuối do hệ thống thêm và đã ghi nhật ký (vd dấu ĐẾN); null nếu không có / không truy được */
  phanThemDaGhiNhan: string | null;
}

export interface ChoKy {
  tepId: number;
  tenTep: string;
  vanBanId: number;
  trichYeu: string;
  nguoiTao: string | null;
  loaiKy: LoaiKy;
  thoiGianThietLap: string | null;
}

export interface ThongKe {
  choToiKy: number;
  duThao: number;
  dangTrinh: number;
  choCapSo: number;
  choPhatHanh: number;
  daBanHanh: number;
  choTiepNhan: number;
  choXuLyDen: number;
  daVaoSo: number;
  luotKy: number;
  choYKienDi: number;
  choYKienDen: number;
  /** số tệp còn phải ký (menu Ký lô) */
  choKyLo: number;
  /** văn bản xem để biết / phát hành nội bộ chưa mở */
  xemDeBietChuaDoc: number;
}

export interface LuaChon {
  id: number;
  ten: string;
  phu: string | null;
}

export interface ViTriKy {
  trang: number;
  soTrang: number;
  rongTrang: number;
  caoTrang: number;
  x: number;
  y: number;
  rong: number;
  cao: number;
  timThay: boolean;
  /** Loại ký hệ thống tự xác định: thấy họ tên → ký chính, thấy "./." → ký nháy. */
  loaiKy: LoaiKy;
  moTa: string;
}

export interface ThongTinSoan {
  trichYeu: string;
  hinhThuc?: string | null;
  doKhan?: DoKhan | null;
  hanXuLy?: string | null;
  doMat?: DoMat | null;
  linhVuc?: string | null;
}

export const TEN_DO_MAT: Record<DoMat, string> = {
  THUONG: 'Thường',
  MAT: 'Mật',
  TOI_MAT: 'Tối mật',
  TUYET_MAT: 'Tuyệt mật',
};

export const TEN_DO_KHAN: Record<DoKhan, string> = {
  THUONG: 'Thường',
  KHAN: 'Khẩn',
  THUONG_KHAN: 'Thượng khẩn',
  HOA_TOC: 'Hỏa tốc',
};

export const HINH_THUC = ['Kế hoạch', 'Báo cáo', 'Quyết định', 'Thông báo', 'Tờ trình', 'Công văn', 'Chương trình'];

/** Số ngày còn lại tới hạn xử lý (âm = quá hạn). */
export function soNgayConLai(han: string | null): number | null {
  if (!han) {
    return null;
  }
  const homNay = new Date();
  homNay.setHours(0, 0, 0, 0);
  return Math.round((new Date(`${han}T00:00:00`).getTime() - homNay.getTime()) / 86400000);
}

export const TEN_LOAI_KY: Record<LoaiKy, string> = {
  KY_NHAY: 'Ký nháy',
  KY_CHINH: 'Ký chính',
  KY_DONG_DAU: 'Ký đóng dấu',
};

export const TEN_TRANG_THAI: Record<TrangThaiVanBan, string> = {
  DU_THAO: 'Dự thảo',
  CHO_KY: 'Chờ ký',
  DA_KY: 'Đã ký – chờ phát hành',
  DA_BAN_HANH: 'Đã ban hành',
  TRA_LAI: 'Bị trả lại',
  CHO_TIEP_NHAN: 'Chờ tiếp nhận',
  DA_VAO_SO: 'Đã vào sổ',
  TU_CHOI: 'Từ chối',
};

/** Màu nhãn trạng thái theo bảng màu trong DESIGN.md. */
export const MAU_TRANG_THAI: Record<TrangThaiVanBan, string> = {
  DU_THAO: 'bg-slate-100 text-slate-700',
  CHO_KY: 'bg-blue-100 text-blue-700',
  DA_KY: 'bg-amber-100 text-amber-800',
  DA_BAN_HANH: 'bg-green-100 text-green-700',
  TRA_LAI: 'bg-red-100 text-red-700',
  CHO_TIEP_NHAN: 'bg-blue-100 text-blue-700',
  DA_VAO_SO: 'bg-green-100 text-green-700',
  TU_CHOI: 'bg-red-100 text-red-700',
};

/** Lấy thông báo lỗi nghiệp vụ (ProblemDetail.detail) từ phản hồi HTTP. */
export function thongBaoLoi(err: unknown): string {
  const e = err as { error?: { detail?: string; title?: string; message?: string }; message?: string };
  return e.error?.detail ?? e.error?.title ?? e.error?.message ?? e.message ?? 'Có lỗi xảy ra';
}

@Injectable({ providedIn: 'root' })
export class QuyTrinhService {
  /** Thống kê dùng cho số đếm trên menu; các màn gọi lamMoiThongKe() sau khi thao tác. */
  readonly thongKe = signal<ThongKe | null>(null);
  readonly toi = signal<CanBo | null>(null);

  private readonly http = inject(HttpClient);
  private readonly url = inject(ApplicationConfigService).getEndpointFor('api/quy-trinh');

  taiThongTinToi(): void {
    this.http.get<CanBo>(`${this.url}/toi`).subscribe({ next: c => this.toi.set(c), error: () => this.toi.set(null) });
  }

  lamMoiThongKe(): void {
    this.http.get<ThongKe>(`${this.url}/thong-ke`).subscribe({ next: t => this.thongKe.set(t), error: () => this.thongKe.set(null) });
  }

  /** Văn bản (đi và đến) tôi được mời phối hợp, chưa cho ý kiến. */
  canChoYKien(): Observable<VanBanTomTat[]> {
    return this.http.get<VanBanTomTat[]>(`${this.url}/can-cho-y-kien`);
  }

  /** Mục "VB xem để biết": văn bản đi và đến gửi tôi để biết, mới nhất trước. */
  xemDeBiet(): Observable<XemDeBiet[]> {
    return this.http.get<XemDeBiet[]>(`${this.url}/xem-de-biet`);
  }

  timKiem(q: string): Observable<VanBanTomTat[]> {
    return this.http.get<VanBanTomTat[]>(`${this.url}/tim-kiem`, { params: { q } });
  }

  vanBanDi(loai: string): Observable<VanBanTomTat[]> {
    return this.http.get<VanBanTomTat[]>(`${this.url}/van-ban-di`, { params: { loai } });
  }

  chiTiet(id: number): Observable<ChiTietVanBan> {
    return this.http.get<ChiTietVanBan>(`${this.url}/van-ban/${id}`);
  }

  soan(tt: ThongTinSoan): Observable<{ id: number }> {
    return this.http.post<{ id: number }>(`${this.url}/van-ban-di`, tt);
  }

  suaTrichYeu(id: number, tt: ThongTinSoan): Observable<void> {
    return this.http.put<void>(`${this.url}/van-ban/${id}/trich-yeu`, tt);
  }

  viTriKy(tepId: number, kyNhay?: boolean | null): Observable<ViTriKy> {
    const params: Record<string, string> = kyNhay === undefined || kyNhay === null ? {} : { kyNhay: String(kyNhay) };
    return this.http.get<ViTriKy>(`${this.url}/tep/${tepId}/vi-tri-ky`, { params });
  }

  anhTrang(tepId: number, trang: number): Observable<Blob> {
    return this.http.get(`${this.url}/tep/${tepId}/trang/${trang}`, { responseType: 'blob' });
  }

  taiLenTep(vanBanId: number, tep: File): Observable<{ id: number }> {
    const form = new FormData();
    form.append('tep', tep);
    return this.http.post<{ id: number }>(`${this.url}/van-ban/${vanBanId}/tep`, form);
  }

  sinhTepMau(vanBanId: number, nguoiKyChinhId: number): Observable<{ id: number }> {
    return this.http.post<{ id: number }>(`${this.url}/van-ban/${vanBanId}/tep-mau`, null, {
      params: { nguoiKyChinhId: String(nguoiKyChinhId) },
    });
  }

  xoaTep(tepId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/tep/${tepId}`);
  }

  /** Trình lãnh đạo (người soạn) hoặc chuyển tiếp lên lãnh đạo khác (lãnh đạo đang giữ văn bản). */
  trinh(id: number, yeuCau: ChuyenXuLy): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/trinh`, yeuCau).pipe(tap(() => this.lamMoiThongKe()));
  }

  raSoatTheThuc(id: number, kq: RaSoatTheThuc): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/ra-soat-the-thuc`, kq).pipe(tap(() => this.lamMoiThongKe()));
  }

  /** Vào sổ văn bản đến: tiếp nhận + (tùy chọn) đóng dấu đến + chuyển người xử lý trong một lần. */
  vaoSo(donViNhanId: number, soVanBanId: number, dongDauDen: boolean, chuyen: ChuyenXuLy | null): Observable<VanBanDen> {
    return this.http
      .post<VanBanDen>(`${this.url}/van-ban-den/${donViNhanId}/vao-so`, { soVanBanId, dongDauDen, chuyen })
      .pipe(tap(() => this.lamMoiThongKe()));
  }

  /** Người được mời phối hợp gửi ý kiến về người đã mời. */
  choYKien(id: number, yKien: string): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/cho-y-kien`, { yKien }).pipe(tap(() => this.lamMoiThongKe()));
  }

  /** Cán bộ đang hoạt động của cơ quan tôi, để dựng cây đơn vị → cá nhân khi chuyển xử lý. */
  canBoCoQuan(): Observable<CanBo[]> {
    return this.http.get<CanBo[]>(`${this.url}/can-bo`);
  }

  chuyenVanThu(id: number, yeuCau: ChuyenXuLy): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/chuyen-van-thu`, yeuCau).pipe(tap(() => this.lamMoiThongKe()));
  }


  vanThu(): Observable<CanBo[]> {
    return this.http.get<CanBo[]>(`${this.url}/van-thu`);
  }

  traLai(id: number, lyDo: string): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/tra-lai`, { lyDo }).pipe(tap(() => this.lamMoiThongKe()));
  }

  khoiPhuc(tepId: number, phienBan: number): Observable<void> {
    return this.http.post<void>(`${this.url}/tep/${tepId}/khoi-phuc/${phienBan}`, null);
  }

  /** Lấy lại văn bản vừa chuyển khi người nhận chưa mở. */
  layLai(id: number, yKien: string): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/lay-lai`, { yKien }).pipe(tap(() => this.lamMoiThongKe()));
  }

  datDuKienNhan(id: number, donViIds: number[]): Observable<void> {
    return this.http.put<void>(`${this.url}/van-ban/${id}/du-kien-nhan`, donViIds);
  }

  /** Văn thư nơi nhận đóng dấu "ĐẾN" (số đến, ngày đến) lên tệp văn bản đến. */
  dongDauDen(tepId: number, viTri?: { trang: number; x: number; y: number }): Observable<LichSu> {
    return this.http.post<LichSu>(`${this.url}/tep/${tepId}/dong-dau-den`, viTri ?? null);
  }

  chuyenXuLyDen(id: number, yeuCau: ChuyenXuLy): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/chuyen-xu-ly-den`, yeuCau).pipe(tap(() => this.lamMoiThongKe()));
  }


  ketThuc(id: number, yKien: string): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/ket-thuc`, { yKien }).pipe(tap(() => this.lamMoiThongKe()));
  }

  capSo(id: number, soVanBanId: number, kyHieu: string): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/cap-so`, { soVanBanId, kyHieu }).pipe(tap(() => this.lamMoiThongKe()));
  }

  /** Văn thư ký đóng dấu một tệp; dienSoKyHieu: điền số và ngày ban hành vào chỗ trống trên văn bản. */
  dongDau(tepId: number, dienSoKyHieu: boolean, viTri?: { trang: number; x: number; y: number }): Observable<LichSu> {
    return this.http.post<LichSu>(`${this.url}/tep/${tepId}/dong-dau`, { ...viTri, dienSoKyHieu });
  }

  phatHanh(id: number, donViNhanIds: number[], noiBoIds: number[] = []): Observable<void> {
    return this.http
      .post<void>(`${this.url}/van-ban/${id}/phat-hanh`, { donViNhanIds, noiBoIds })
      .pipe(tap(() => this.lamMoiThongKe()));
  }

  /** Mở lại văn bản đến đã kết thúc để xử lý tiếp. */
  xuLyLai(id: number, yKien: string): Observable<void> {
    return this.http.post<void>(`${this.url}/van-ban/${id}/xu-ly-lai`, { yKien }).pipe(tap(() => this.lamMoiThongKe()));
  }

  /** viTri: vị trí người dùng tự chọn (pt, gốc dưới trái); bỏ trống thì máy chủ tự định vị. */
  /** kyNhay: true = buộc ký nháy; null = tự động (thấy họ tên thì ký chính, không thì ký nháy vào "./."). */
  ky(tepId: number, kyNhay: boolean | null, viTri?: { trang: number; x: number; y: number }): Observable<LichSu> {
    return this.http.post<LichSu>(`${this.url}/tep/${tepId}/ky`, { ...viTri, kyNhay }).pipe(tap(() => this.lamMoiThongKe()));
  }

  choToiKy(): Observable<ChoKy[]> {
    return this.http.get<ChoKy[]>(`${this.url}/cho-toi-ky`);
  }

  noiDungTep(tepId: number, phienBan?: number): Observable<Blob> {
    const params: Record<string, string> = phienBan ? { phienBan: String(phienBan) } : {};
    return this.http.get(`${this.url}/tep/${tepId}/noi-dung`, { params, responseType: 'blob' });
  }

  taiVeTep(tepId: number, phienBan?: number): Observable<HttpResponse<Blob>> {
    const params: Record<string, string> = { taiVe: 'true' };
    if (phienBan) {
      params['phienBan'] = String(phienBan);
    }
    return this.http.get(`${this.url}/tep/${tepId}/noi-dung`, { params, responseType: 'blob', observe: 'response' });
  }

  chuKyCuaTep(tepId: number): Observable<KetQuaKiemTraTep> {
    return this.http.get<KetQuaKiemTraTep>(`${this.url}/tep/${tepId}/chu-ky`);
  }

  /** Ký VNPT SmartCA ngoài hệ thống – bước 1: khóa tệp, ghi mã băm bản sẽ tải về. */
  batDauKyNgoai(tepId: number): Observable<KyNgoai> {
    return this.http.post<KyNgoai>(`${this.url}/tep/${tepId}/ky-ngoai`, {});
  }

  /** Bước 3: tải lên tệp đã ký bằng ứng dụng SmartCA. */
  taiLenKyNgoai(id: number, tep: File): Observable<LichSu> {
    const form = new FormData();
    form.append('tep', tep);
    return this.http.post<LichSu>(`${this.url}/ky-ngoai/${id}/tai-len`, form).pipe(tap(() => this.lamMoiThongKe()));
  }

  huyKyNgoai(id: number): Observable<void> {
    return this.http.post<void>(`${this.url}/ky-ngoai/${id}/huy`, {});
  }

  kiemTraChuKy(tep: File): Observable<KetQuaKiemTraTep> {
    const form = new FormData();
    form.append('tep', tep);
    return this.http.post<KetQuaKiemTraTep>(`${this.url}/kiem-tra-chu-ky`, form);
  }

  lichSuKy(cuaToi: boolean): Observable<LichSu[]> {
    return this.http.get<LichSu[]>(`${this.url}/lich-su-ky`, { params: { cuaToi: String(cuaToi) } });
  }

  vanBanDen(loai: string): Observable<VanBanDen[]> {
    return this.http.get<VanBanDen[]>(`${this.url}/van-ban-den`, { params: { loai } });
  }

  tiepNhan(donViNhanId: number, soVanBanId: number): Observable<VanBanDen> {
    return this.http
      .post<VanBanDen>(`${this.url}/van-ban-den/${donViNhanId}/tiep-nhan`, { soVanBanId })
      .pipe(tap(() => this.lamMoiThongKe()));
  }

  tuChoi(donViNhanId: number, lyDo: string): Observable<VanBanDen> {
    return this.http.post<VanBanDen>(`${this.url}/van-ban-den/${donViNhanId}/tu-choi`, { lyDo }).pipe(tap(() => this.lamMoiThongKe()));
  }

  nguoiKyKhaDung(): Observable<CanBo[]> {
    return this.http.get<CanBo[]>(`${this.url}/nguoi-ky`);
  }

  soVanBan(loai: 'DI' | 'DEN'): Observable<LuaChon[]> {
    return this.http.get<LuaChon[]>(`${this.url}/so-van-ban`, { params: { loai } });
  }

  coQuanNhan(): Observable<LuaChon[]> {
    return this.http.get<LuaChon[]>(`${this.url}/co-quan-nhan`);
  }
}

/** Lưu blob ra máy người dùng với tên lấy từ Content-Disposition. */
export function luuBlob(res: HttpResponse<Blob>, tenMacDinh: string): void {
  const cd = res.headers.get('Content-Disposition') ?? '';
  const khop = /filename\*=UTF-8''([^;]+)/i.exec(cd);
  const ten = khop ? decodeURIComponent(khop[1]) : tenMacDinh;
  const url = URL.createObjectURL(res.body!);
  const a = document.createElement('a');
  a.href = url;
  a.download = ten;
  a.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
