import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

export type TrangThaiChungThu = 'HOAT_DONG' | 'THU_HOI';

export interface DonVi {
  id: number;
  ma: string | null;
  ten: string;
  thuTu: number | null;
  parent: { id: number; ten?: string } | null;
}

export interface ChucVu {
  id: number;
  ma: string | null;
  ten: string;
  capBac: number | null;
}

export interface SoVanBan {
  id: number;
  ten: string;
  loai: 'DI' | 'DEN';
  nam: number;
  soHienTai: number;
  donVi: { id: number; ten?: string } | null;
}

export interface CanBoQuanTri {
  id: number;
  hoTen: string;
  soDienThoai: string | null;
  donViId: number | null;
  donVi: string | null;
  coQuanId: number | null;
  coQuan: string | null;
  chucVuId: number | null;
  chucVu: string | null;
  capBac: number | null;
  login: string | null;
  email: string | null;
  kichHoat: boolean;
  vaiTro: string[];
  chungThu: { id: number; soSerial: string; hieuLucDen: string | null; trangThai: TrangThaiChungThu } | null;
}

export interface LuuCanBo {
  hoTen: string;
  soDienThoai: string | null;
  donViId: number | null;
  chucVuId: number | null;
  login?: string | null;
  email?: string | null;
  matKhau?: string | null;
  vaiTro?: string[];
  kichHoat?: boolean;
}

export interface ChungThuQuanTri {
  id: number;
  soSerial: string;
  chuThe: string | null;
  toChucCap: string | null;
  hieuLucTu: string | null;
  hieuLucDen: string | null;
  trangThai: TrangThaiChungThu;
  nguoiDungId: number | null;
  nguoiDung: string | null;
  chucVu: string | null;
  coQuan: string | null;
  laDauCoQuan: boolean;
  /** chứng thư VNPT SmartCA: khóa nằm ở VNPT, không có tệp .p12 trên máy chủ */
  ngoaiHeThong: boolean;
}

export interface TongQuan {
  soCoQuan: number;
  soPhongBan: number;
  soCanBo: number;
  soTaiKhoanKhoa: number;
  soChungThuHoatDong: number;
  soChungThuSapHetHan: number;
  soChungThuKhongDung: number;
  soLanhDaoChuaCoChungThu: number;
  soSoVanBan: number;
  canChuY: ChungThuQuanTri[];
}

export const TEN_VAI_TRO: Record<string, string> = {
  ROLE_CHUYEN_VIEN: 'Chuyên viên',
  ROLE_LANH_DAO: 'Lãnh đạo',
  ROLE_VAN_THU: 'Văn thư',
  ROLE_ADMIN: 'Quản trị',
};

export const MAU_VAI_TRO: Record<string, string> = {
  ROLE_CHUYEN_VIEN: 'bg-slate-100 text-slate-700',
  ROLE_LANH_DAO: 'bg-blue-100 text-blue-800',
  ROLE_VAN_THU: 'bg-amber-100 text-amber-800',
  ROLE_ADMIN: 'bg-purple-100 text-purple-800',
};

/** Bỏ dấu tiếng Việt để tìm "nguyen" ra "Nguyễn". */
export function boDau(s: string | null | undefined): string {
  return (s ?? '')
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .toLowerCase();
}

/** Số ngày còn lại tới hạn (âm = đã hết hạn). */
export function soNgayCon(han: string | null | undefined): number | null {
  return han ? Math.floor((new Date(han).getTime() - Date.now()) / 86400000) : null;
}

/** Gọi API màn quản trị: /api/quan-tri (nghiệp vụ) và API CRUD đơn vị, chức vụ, sổ (chỉ quản trị). */
@Injectable({ providedIn: 'root' })
export class QuanTriApi {
  private readonly http = inject(HttpClient);
  private readonly cfg = inject(ApplicationConfigService);
  private readonly url = this.cfg.getEndpointFor('api/quan-tri');

  tongQuan(): Observable<TongQuan> {
    return this.http.get<TongQuan>(`${this.url}/tong-quan`);
  }

  canBo(): Observable<CanBoQuanTri[]> {
    return this.http.get<CanBoQuanTri[]>(`${this.url}/can-bo`);
  }

  taoCanBo(yc: LuuCanBo): Observable<CanBoQuanTri> {
    return this.http.post<CanBoQuanTri>(`${this.url}/can-bo`, yc);
  }

  suaCanBo(id: number, yc: LuuCanBo): Observable<CanBoQuanTri> {
    return this.http.put<CanBoQuanTri>(`${this.url}/can-bo/${id}`, yc);
  }

  datMatKhau(id: number, matKhau: string): Observable<void> {
    return this.http.put<void>(`${this.url}/can-bo/${id}/mat-khau`, { matKhau });
  }

  chungThu(): Observable<ChungThuQuanTri[]> {
    return this.http.get<ChungThuQuanTri[]>(`${this.url}/chung-thu`);
  }

  capChungThu(nguoiDungId: number, laDauCoQuan: boolean): Observable<ChungThuQuanTri> {
    return this.http.post<ChungThuQuanTri>(`${this.url}/chung-thu`, { nguoiDungId, laDauCoQuan });
  }

  /** Đăng ký chứng thư VNPT SmartCA cho cán bộ từ tệp PDF cán bộ đó đã ký bằng SmartCA. */
  dangKyChungThuNgoai(nguoiDungId: number, tep: File): Observable<ChungThuQuanTri> {
    const form = new FormData();
    form.append('nguoiDungId', String(nguoiDungId));
    form.append('tep', tep);
    return this.http.post<ChungThuQuanTri>(`${this.url}/chung-thu/ngoai`, form);
  }

  doiTrangThaiChungThu(id: number, trangThai: TrangThaiChungThu): Observable<ChungThuQuanTri> {
    return this.http.put<ChungThuQuanTri>(`${this.url}/chung-thu/${id}/trang-thai`, { trangThai });
  }

  // ---- CRUD sinh từ JDL ----

  danhSach<T>(thucThe: 'don-vis' | 'chuc-vus' | 'so-van-bans'): Observable<T[]> {
    return this.http.get<T[]>(this.cfg.getEndpointFor(`api/${thucThe}`), { params: { size: 1000, sort: 'id,asc' } });
  }

  them<T>(thucThe: 'don-vis' | 'chuc-vus' | 'so-van-bans', ban: Partial<T>): Observable<T> {
    return this.http.post<T>(this.cfg.getEndpointFor(`api/${thucThe}`), ban);
  }

  sua<T extends { id: number }>(thucThe: 'don-vis' | 'chuc-vus' | 'so-van-bans', ban: T): Observable<T> {
    return this.http.put<T>(this.cfg.getEndpointFor(`api/${thucThe}/${ban.id}`), ban);
  }

  xoa(thucThe: 'don-vis' | 'chuc-vus' | 'so-van-bans', id: number): Observable<void> {
    return this.http.delete<void>(this.cfg.getEndpointFor(`api/${thucThe}/${id}`));
  }
}
