import dayjs from 'dayjs/esm';

import { IVanBan, NewVanBan } from './van-ban.model';

export const sampleWithRequiredData: IVanBan = {
  id: 22718,
  huong: 'DI',
  trichYeu: 'astride',
  trangThai: 'TRA_LAI',
};

export const sampleWithPartialData: IVanBan = {
  id: 25709,
  huong: 'DEN',
  trichYeu: 'wildly',
  hinhThuc: 'as',
  doKhan: 'HOA_TOC',
  linhVuc: 'reflate',
  so: 12520,
  soKyHieu: 'exempt strait where',
  trangThai: 'CHO_TIEP_NHAN',
  coQuanBanHanh: 'proselytise lovely favorable',
};

export const sampleWithFullData: IVanBan = {
  id: 24427,
  huong: 'DI',
  trichYeu: 'gah gadzooks angrily',
  hinhThuc: 'warmly',
  doKhan: 'HOA_TOC',
  doMat: 'MAT',
  linhVuc: 'blah ruddy um',
  hanXuLy: dayjs('2023-12-23'),
  ngayTao: dayjs('2023-12-23T08:03'),
  so: 13980,
  soKyHieu: 'hm',
  ngayVanBan: dayjs('2023-12-23'),
  trangThai: 'DA_KY',
  lyDoTraLai: 'ouch but although',
  coQuanBanHanh: 'off once safely',
  ngayDen: dayjs('2023-12-23'),
};

export const sampleWithNewData: NewVanBan = {
  huong: 'DI',
  trichYeu: 'if',
  trangThai: 'TU_CHOI',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
