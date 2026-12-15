import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../don-vi-nhan.test-samples';

import { DonViNhanFormService } from './don-vi-nhan-form.service';

describe('DonViNhan Form Service', () => {
  let service: DonViNhanFormService;

  beforeEach(() => {
    service = TestBed.inject(DonViNhanFormService);
  });

  describe('Service methods', () => {
    describe('createDonViNhanFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createDonViNhanFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            trangThai: expect.any(Object),
            ngayGui: expect.any(Object),
            ngayNhan: expect.any(Object),
            ketQuaKiemTra: expect.any(Object),
            ghiChu: expect.any(Object),
            vanBanDi: expect.any(Object),
            donVi: expect.any(Object),
            vanBanDen: expect.any(Object),
          }),
        );
      });

      it('passing IDonViNhan should create a new form with FormGroup', () => {
        const formGroup = service.createDonViNhanFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            trangThai: expect.any(Object),
            ngayGui: expect.any(Object),
            ngayNhan: expect.any(Object),
            ketQuaKiemTra: expect.any(Object),
            ghiChu: expect.any(Object),
            vanBanDi: expect.any(Object),
            donVi: expect.any(Object),
            vanBanDen: expect.any(Object),
          }),
        );
      });
    });

    describe('getDonViNhan', () => {
      it('should return NewDonViNhan for default DonViNhan initial value', () => {
        const formGroup = service.createDonViNhanFormGroup(sampleWithNewData);

        const donViNhan = service.getDonViNhan(formGroup);

        expect(donViNhan).toMatchObject(sampleWithNewData);
      });

      it('should return NewDonViNhan for empty DonViNhan initial value', () => {
        const formGroup = service.createDonViNhanFormGroup();

        const donViNhan = service.getDonViNhan(formGroup);

        expect(donViNhan).toMatchObject({});
      });

      it('should return IDonViNhan', () => {
        const formGroup = service.createDonViNhanFormGroup(sampleWithRequiredData);

        const donViNhan = service.getDonViNhan(formGroup);

        expect(donViNhan).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IDonViNhan should not enable id FormControl', () => {
        const formGroup = service.createDonViNhanFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewDonViNhan should disable id FormControl', () => {
        const formGroup = service.createDonViNhanFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
