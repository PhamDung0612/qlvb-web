import dayjs from 'dayjs/esm';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DoKhan } from 'app/entities/enumerations/do-khan.model';
import { DoMat } from 'app/entities/enumerations/do-mat.model';
import { HuongVanBan } from 'app/entities/enumerations/huong-van-ban.model';
import { TrangThaiVanBan } from 'app/entities/enumerations/trang-thai-van-ban.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { ISoVanBan } from 'app/entities/so-van-ban/so-van-ban.model';

export interface IVanBan {
  id: number;
  huong?: keyof typeof HuongVanBan | null;
  trichYeu?: string | null;
  hinhThuc?: string | null;
  doKhan?: keyof typeof DoKhan | null;
  doMat?: keyof typeof DoMat | null;
  linhVuc?: string | null;
  hanXuLy?: dayjs.Dayjs | null;
  ngayTao?: dayjs.Dayjs | null;
  so?: number | null;
  soKyHieu?: string | null;
  ngayVanBan?: dayjs.Dayjs | null;
  trangThai?: keyof typeof TrangThaiVanBan | null;
  lyDoTraLai?: string | null;
  coQuanBanHanh?: string | null;
  ngayDen?: dayjs.Dayjs | null;
  donVi?: Pick<IDonVi, 'id' | 'ten'> | null;
  soVanBan?: Pick<ISoVanBan, 'id' | 'ten'> | null;
  nguoiTao?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
  nguoiXuLy?: Pick<INguoiDung, 'id' | 'hoTen'> | null;
}

export type NewVanBan = Omit<IVanBan, 'id'> & { id: null };
