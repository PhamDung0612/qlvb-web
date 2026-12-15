import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../nguoi-ky.test-samples';

import { NguoiKyFormService } from './nguoi-ky-form.service';

describe('NguoiKy Form Service', () => {
  let service: NguoiKyFormService;

  beforeEach(() => {
    service = TestBed.inject(NguoiKyFormService);
  });

  describe('Service methods', () => {
    describe('createNguoiKyFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createNguoiKyFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            loaiKy: expect.any(Object),
            thuTu: expect.any(Object),
            daKy: expect.any(Object),
            thoiGianThietLap: expect.any(Object),
            thoiGianKy: expect.any(Object),
            tepVanBan: expect.any(Object),
            nguoiDung: expect.any(Object),
          }),
        );
      });

      it('passing INguoiKy should create a new form with FormGroup', () => {
        const formGroup = service.createNguoiKyFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            loaiKy: expect.any(Object),
            thuTu: expect.any(Object),
            daKy: expect.any(Object),
            thoiGianThietLap: expect.any(Object),
            thoiGianKy: expect.any(Object),
            tepVanBan: expect.any(Object),
            nguoiDung: expect.any(Object),
          }),
        );
      });
    });

    describe('getNguoiKy', () => {
      it('should return NewNguoiKy for default NguoiKy initial value', () => {
        const formGroup = service.createNguoiKyFormGroup(sampleWithNewData);

        const nguoiKy = service.getNguoiKy(formGroup);

        expect(nguoiKy).toMatchObject(sampleWithNewData);
      });

      it('should return NewNguoiKy for empty NguoiKy initial value', () => {
        const formGroup = service.createNguoiKyFormGroup();

        const nguoiKy = service.getNguoiKy(formGroup);

        expect(nguoiKy).toMatchObject({});
      });

      it('should return INguoiKy', () => {
        const formGroup = service.createNguoiKyFormGroup(sampleWithRequiredData);

        const nguoiKy = service.getNguoiKy(formGroup);

        expect(nguoiKy).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing INguoiKy should not enable id FormControl', () => {
        const formGroup = service.createNguoiKyFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewNguoiKy should disable id FormControl', () => {
        const formGroup = service.createNguoiKyFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
