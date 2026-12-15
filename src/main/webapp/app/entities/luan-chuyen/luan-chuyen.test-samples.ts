import dayjs from 'dayjs/esm';

import { ILuanChuyen, NewLuanChuyen } from './luan-chuyen.model';

export const sampleWithRequiredData: ILuanChuyen = {
  id: 17649,
  hanhDong: 'PHOI_HOP',
  thoiGian: dayjs('2026-11-30T14:58'),
};

export const sampleWithPartialData: ILuanChuyen = {
  id: 10853,
  hanhDong: 'XU_LY_LAI',
  yKien: 'as shakily',
  thoiGian: dayjs('2026-12-01T07:43'),
  thoiGianXuLy: dayjs('2026-11-30T17:33'),
};

export const sampleWithFullData: ILuanChuyen = {
  id: 9990,
  hanhDong: 'PHAT_HANH_NOI_BO',
  yKien: 'cumbersome',
  thoiGian: dayjs('2026-12-01T04:32'),
  thoiGianXem: dayjs('2026-11-30T22:11'),
  thoiGianXuLy: dayjs('2026-12-01T06:03'),
};

export const sampleWithNewData: NewLuanChuyen = {
  hanhDong: 'XEM_DE_BIET',
  thoiGian: dayjs('2026-11-30T09:00'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
