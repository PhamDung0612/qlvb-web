import dayjs from 'dayjs/esm';

import { INguoiKy, NewNguoiKy } from './nguoi-ky.model';

export const sampleWithRequiredData: INguoiKy = {
  id: 4650,
  loaiKy: 'KY_CHINH',
  thuTu: 12973,
  daKy: false,
};

export const sampleWithPartialData: INguoiKy = {
  id: 26612,
  loaiKy: 'KY_DONG_DAU',
  thuTu: 24813,
  daKy: false,
  thoiGianKy: dayjs('2023-12-23T13:57'),
};

export const sampleWithFullData: INguoiKy = {
  id: 20017,
  loaiKy: 'KY_DONG_DAU',
  thuTu: 9120,
  daKy: false,
  thoiGianThietLap: dayjs('2023-12-23T09:19'),
  thoiGianKy: dayjs('2023-12-23T07:18'),
};

export const sampleWithNewData: NewNguoiKy = {
  loaiKy: 'KY_NHAY',
  thuTu: 25153,
  daKy: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
