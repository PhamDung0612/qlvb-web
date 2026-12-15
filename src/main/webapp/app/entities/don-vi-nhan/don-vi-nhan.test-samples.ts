import dayjs from 'dayjs/esm';

import { IDonViNhan, NewDonViNhan } from './don-vi-nhan.model';

export const sampleWithRequiredData: IDonViNhan = {
  id: 20709,
  trangThai: 'DA_TIEP_NHAN',
  ketQuaKiemTra: 'HOP_LE',
};

export const sampleWithPartialData: IDonViNhan = {
  id: 7128,
  trangThai: 'DA_TIEP_NHAN',
  ngayGui: dayjs('2026-11-30T12:17'),
  ketQuaKiemTra: 'HOP_LE',
  ghiChu: 'eek best-seller respray',
};

export const sampleWithFullData: IDonViNhan = {
  id: 8225,
  trangThai: 'DU_KIEN',
  ngayGui: dayjs('2026-12-01T01:22'),
  ngayNhan: dayjs('2026-12-01T01:08'),
  ketQuaKiemTra: 'CHUA_KIEM_TRA',
  ghiChu: 'amongst',
};

export const sampleWithNewData: NewDonViNhan = {
  trangThai: 'TU_CHOI',
  ketQuaKiemTra: 'CHUA_KIEM_TRA',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
