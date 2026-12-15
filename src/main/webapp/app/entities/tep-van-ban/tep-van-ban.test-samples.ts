import { ITepVanBan, NewTepVanBan } from './tep-van-ban.model';

export const sampleWithRequiredData: ITepVanBan = {
  id: 25027,
  tenTep: 'turret likewise potentially',
  duongDan: 'since',
  trangThaiKy: 'DA_KY_DU',
};

export const sampleWithPartialData: ITepVanBan = {
  id: 4223,
  tenTep: 'fooey freezing oh',
  duongDan: 'however against pish',
  kichThuoc: 1732,
  maBam: 'throughout',
  trangThaiKy: 'DA_KY_DU',
};

export const sampleWithFullData: ITepVanBan = {
  id: 32057,
  tenTep: 'whether',
  duongDan: 'despite',
  kichThuoc: 9318,
  maBam: 'mechanic why',
  trangThaiKy: 'DANG_KY',
};

export const sampleWithNewData: NewTepVanBan = {
  tenTep: 'than poetry',
  duongDan: 'while outside',
  trangThaiKy: 'CHUA_KY',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
