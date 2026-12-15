import { IUser } from './user.model';

export const sampleWithRequiredData: IUser = {
  id: 24814,
  login: 'ThienTinh36',
};

export const sampleWithPartialData: IUser = {
  id: 966,
  login: 'NgocHuy_7kinh',
};

export const sampleWithFullData: IUser = {
  id: 5440,
  login: 'QuangTu.Lam20',
};
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
