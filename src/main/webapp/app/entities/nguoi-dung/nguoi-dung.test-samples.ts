import { INguoiDung, NewNguoiDung } from './nguoi-dung.model';

export const sampleWithRequiredData: INguoiDung = {
  id: 2511,
  hoTen: 'ack intermix',
};

export const sampleWithPartialData: INguoiDung = {
  id: 22758,
  hoTen: 'utterly enchanted tut',
  soDienThoai: 'made-up',
};

export const sampleWithFullData: INguoiDung = {
  id: 8281,
  hoTen: 'and terribly pepper',
  soDienThoai: 'exhausted dutiful op',
};

export const sampleWithNewData: NewNguoiDung = {
  hoTen: 'heartache nor enthusiastically',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
