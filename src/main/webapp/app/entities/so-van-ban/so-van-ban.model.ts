import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { HuongVanBan } from 'app/entities/enumerations/huong-van-ban.model';

export interface ISoVanBan {
  id: number;
  ten?: string | null;
  loai?: keyof typeof HuongVanBan | null;
  nam?: number | null;
  soHienTai?: number | null;
  donVi?: Pick<IDonVi, 'id' | 'ten'> | null;
}

export type NewSoVanBan = Omit<ISoVanBan, 'id'> & { id: null };
