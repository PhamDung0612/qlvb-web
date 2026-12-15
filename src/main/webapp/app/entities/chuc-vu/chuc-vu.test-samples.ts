import { IChucVu, NewChucVu } from './chuc-vu.model';

export const sampleWithRequiredData: IChucVu = {
  id: 32027,
  ma: 'minus meanwhile gloss',
  ten: 'soup mash but',
  capBac: 6011,
};

export const sampleWithPartialData: IChucVu = {
  id: 9970,
  ma: 'woot pro',
  ten: 'consequently naturally across',
  capBac: 31891,
};

export const sampleWithFullData: IChucVu = {
  id: 26932,
  ma: 'once',
  ten: 'furthermore and solace',
  capBac: 9782,
};

export const sampleWithNewData: NewChucVu = {
  ma: 'apropos even',
  ten: 'especially eek indelible',
  capBac: 24745,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
