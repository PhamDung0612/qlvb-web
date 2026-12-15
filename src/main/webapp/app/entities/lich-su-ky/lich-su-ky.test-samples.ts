import dayjs from 'dayjs/esm';

import { ILichSuKy, NewLichSuKy } from './lich-su-ky.model';

export const sampleWithRequiredData: ILichSuKy = {
  id: 21901,
  thoiGian: dayjs('2023-12-23T03:20'),
  ketQua: 'THAT_BAI',
};

export const sampleWithPartialData: ILichSuKy = {
  id: 18028,
  thoiGian: dayjs('2023-12-23T03:53'),
  maBamSau: 'simple without polite',
  ketQua: 'THAT_BAI',
};

export const sampleWithFullData: ILichSuKy = {
  id: 22000,
  loaiKy: 'KY_NHAY',
  thoiGian: dayjs('2023-12-23T12:43'),
  maBamTruoc: 'austere vacantly beyond',
  maBamSau: 'squiggly',
  ketQua: 'THAT_BAI',
  thongBao: 'troubled impure broadly',
};

export const sampleWithNewData: NewLichSuKy = {
  thoiGian: dayjs('2023-12-23T00:40'),
  ketQua: 'THANH_CONG',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
