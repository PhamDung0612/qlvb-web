import dayjs from 'dayjs/esm';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { KetQuaKiemTra } from 'app/entities/enumerations/ket-qua-kiem-tra.model';
import { TrangThaiNhan } from 'app/entities/enumerations/trang-thai-nhan.model';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';

export interface IDonViNhan {
  id: number;
  trangThai?: keyof typeof TrangThaiNhan | null;
  ngayGui?: dayjs.Dayjs | null;
  ngayNhan?: dayjs.Dayjs | null;
  ketQuaKiemTra?: keyof typeof KetQuaKiemTra | null;
  ghiChu?: string | null;
  vanBanDi?: Pick<IVanBan, 'id' | 'trichYeu'> | null;
  donVi?: Pick<IDonVi, 'id' | 'ten'> | null;
  vanBanDen?: Pick<IVanBan, 'id' | 'trichYeu'> | null;
}

export type NewDonViNhan = Omit<IDonViNhan, 'id'> & { id: null };
