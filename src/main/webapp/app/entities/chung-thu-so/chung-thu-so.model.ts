import dayjs from 'dayjs/esm';

import { TrangThaiChungThu } from 'app/entities/enumerations/trang-thai-chung-thu.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';

export interface IChungThuSo {
  id: number;
  soSerial?: string | null;
  chuThe?: string | null;
  toChucCap?: string | null;
  hieuLucTu?: dayjs.Dayjs | null;
  hieuLucDen?: dayjs.Dayjs | null;
  duongDanTep?: string | null;
  matKhauTep?: string | null;
  trangThai?: keyof typeof TrangThaiChungThu | null;
  nguoiDung?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
}

export type NewChungThuSo = Omit<IChungThuSo, 'id'> & { id: null };
