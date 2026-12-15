import { IDonVi, NewDonVi } from './don-vi.model';

export const sampleWithRequiredData: IDonVi = {
  id: 2704,
  ma: 'gosh although yahoo',
  ten: 'solution fiercely indeed',
};

export const sampleWithPartialData: IDonVi = {
  id: 21252,
  ma: 'restructure',
  ten: 'ha',
};

export const sampleWithFullData: IDonVi = {
  id: 20849,
  ma: 'because',
  ten: 'zowie vaguely',
  thuTu: 8166,
};

export const sampleWithNewData: NewDonVi = {
  ma: 'tousle yum',
  ten: 'certification reboot',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
