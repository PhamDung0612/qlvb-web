import { TrangThaiKyTep } from 'app/entities/enumerations/trang-thai-ky-tep.model';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';

export interface ITepVanBan {
  id: number;
  tenTep?: string | null;
  duongDan?: string | null;
  kichThuoc?: number | null;
  maBam?: string | null;
  trangThaiKy?: keyof typeof TrangThaiKyTep | null;
  vanBan?: Pick<IVanBan, 'id' | 'trichYeu'> | null;
}

export type NewTepVanBan = Omit<ITepVanBan, 'id'> & { id: null };
