import { IChucVu } from 'app/entities/chuc-vu/chuc-vu.model';
import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { IUser } from 'app/entities/user/user.model';

export interface INguoiDung {
  id: number;
  hoTen?: string | null;
  soDienThoai?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  donVi?: Pick<IDonVi, 'id' | 'ten'> | null;
  chucVu?: Pick<IChucVu, 'id' | 'ten'> | null;
}

export type NewNguoiDung = Omit<INguoiDung, 'id'> & { id: null };
