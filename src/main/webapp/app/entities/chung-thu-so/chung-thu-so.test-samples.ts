import dayjs from 'dayjs/esm';

import { IChungThuSo, NewChungThuSo } from './chung-thu-so.model';

export const sampleWithRequiredData: IChungThuSo = {
  id: 2481,
  soSerial: 'vista goodwill cruel',
  trangThai: 'THU_HOI',
};

export const sampleWithPartialData: IChungThuSo = {
  id: 18510,
  soSerial: 'pension ack why',
  hieuLucDen: dayjs('2023-12-23T04:50'),
  matKhauTep: 'quarrelsome antagonize',
  trangThai: 'THU_HOI',
};

export const sampleWithFullData: IChungThuSo = {
  id: 18674,
  soSerial: 'depend adjourn anenst',
  chuThe: 'writ yahoo',
  toChucCap: 'towards',
  hieuLucTu: dayjs('2023-12-23T14:58'),
  hieuLucDen: dayjs('2023-12-23T02:09'),
  duongDanTep: 'inasmuch',
  matKhauTep: 'messy',
  trangThai: 'HOAT_DONG',
};

export const sampleWithNewData: NewChungThuSo = {
  soSerial: 'fat drat',
  trangThai: 'HOAT_DONG',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
