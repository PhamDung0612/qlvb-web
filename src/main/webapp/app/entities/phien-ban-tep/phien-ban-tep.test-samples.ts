import dayjs from 'dayjs/esm';

import { IPhienBanTep, NewPhienBanTep } from './phien-ban-tep.model';

export const sampleWithRequiredData: IPhienBanTep = {
  id: 3206,
  phienBan: 23020,
  duongDan: 'scheme produce',
};

export const sampleWithPartialData: IPhienBanTep = {
  id: 2366,
  phienBan: 95,
  duongDan: 'youthfully tame',
  maBam: 'but',
};

export const sampleWithFullData: IPhienBanTep = {
  id: 30620,
  phienBan: 3199,
  duongDan: 'laughter from pish',
  maBam: 'critical but cutlet',
  taoLuc: dayjs('2023-12-23T16:58'),
};

export const sampleWithNewData: NewPhienBanTep = {
  phienBan: 32666,
  duongDan: 'state',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
