import dayjs from 'dayjs/esm';

import { IChungThuSo } from 'app/entities/chung-thu-so/chung-thu-so.model';
import { KetQuaKy } from 'app/entities/enumerations/ket-qua-ky.model';
import { LoaiKy } from 'app/entities/enumerations/loai-ky.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';

export interface ILichSuKy {
  id: number;
  loaiKy?: keyof typeof LoaiKy | null;
  thoiGian?: dayjs.Dayjs | null;
  maBamTruoc?: string | null;
  maBamSau?: string | null;
  ketQua?: keyof typeof KetQuaKy | null;
  thongBao?: string | null;
  tepVanBan?: Pick<ITepVanBan, 'id' | 'tenTep'> | null;
  nguoiDung?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
  chungThuSo?: Pick<IChungThuSo, 'id' | 'soSerial'> | null;
}

export type NewLichSuKy = Omit<ILichSuKy, 'id'> & { id: null };
