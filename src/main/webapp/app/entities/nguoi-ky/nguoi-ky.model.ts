import dayjs from 'dayjs/esm';

import { LoaiKy } from 'app/entities/enumerations/loai-ky.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';

export interface INguoiKy {
  id: number;
  loaiKy?: keyof typeof LoaiKy | null;
  thuTu?: number | null;
  daKy?: boolean | null;
  thoiGianThietLap?: dayjs.Dayjs | null;
  thoiGianKy?: dayjs.Dayjs | null;
  tepVanBan?: Pick<ITepVanBan, 'id' | 'tenTep'> | null;
  nguoiDung?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
}

export type NewNguoiKy = Omit<INguoiKy, 'id'> & { id: null };
