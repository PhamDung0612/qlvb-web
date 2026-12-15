import dayjs from 'dayjs/esm';

import { HanhDongLuanChuyen } from 'app/entities/enumerations/hanh-dong-luan-chuyen.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';

export interface ILuanChuyen {
  id: number;
  hanhDong?: keyof typeof HanhDongLuanChuyen | null;
  yKien?: string | null;
  thoiGian?: dayjs.Dayjs | null;
  thoiGianXem?: dayjs.Dayjs | null;
  thoiGianXuLy?: dayjs.Dayjs | null;
  vanBan?: Pick<IVanBan, 'id' | 'trichYeu'> | null;
  nguoiGui?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
  nguoiNhan?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
}

export type NewLuanChuyen = Omit<ILuanChuyen, 'id'> & { id: null };
