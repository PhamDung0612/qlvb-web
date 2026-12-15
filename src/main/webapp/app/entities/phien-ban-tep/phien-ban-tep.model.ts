import dayjs from 'dayjs/esm';

import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';

export interface IPhienBanTep {
  id: number;
  phienBan?: number | null;
  duongDan?: string | null;
  maBam?: string | null;
  taoLuc?: dayjs.Dayjs | null;
  tepVanBan?: Pick<ITepVanBan, 'id' | 'tenTep'> | null;
  nguoiTao?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
}

export type NewPhienBanTep = Omit<IPhienBanTep, 'id'> & { id: null };
