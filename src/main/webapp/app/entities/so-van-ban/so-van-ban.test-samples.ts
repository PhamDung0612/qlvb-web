import { ISoVanBan, NewSoVanBan } from './so-van-ban.model';

export const sampleWithRequiredData: ISoVanBan = {
  id: 13648,
  ten: 'mutate from',
  loai: 'DI',
  nam: 22551,
  soHienTai: 32638,
};

export const sampleWithPartialData: ISoVanBan = {
  id: 27746,
  ten: 'decisive',
  loai: 'DI',
  nam: 29249,
  soHienTai: 7443,
};

export const sampleWithFullData: ISoVanBan = {
  id: 20772,
  ten: 'whether hastily',
  loai: 'DI',
  nam: 13994,
  soHienTai: 12621,
};

export const sampleWithNewData: NewSoVanBan = {
  ten: 'confirm',
  loai: 'DI',
  nam: 10951,
  soHienTai: 13578,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
