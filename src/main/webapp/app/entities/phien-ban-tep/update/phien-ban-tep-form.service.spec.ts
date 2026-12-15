import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../phien-ban-tep.test-samples';

import { PhienBanTepFormService } from './phien-ban-tep-form.service';

describe('PhienBanTep Form Service', () => {
  let service: PhienBanTepFormService;

  beforeEach(() => {
    service = TestBed.inject(PhienBanTepFormService);
  });

  describe('Service methods', () => {
    describe('createPhienBanTepFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPhienBanTepFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            phienBan: expect.any(Object),
            duongDan: expect.any(Object),
            maBam: expect.any(Object),
            taoLuc: expect.any(Object),
            tepVanBan: expect.any(Object),
            nguoiTao: expect.any(Object),
          }),
        );
      });

      it('passing IPhienBanTep should create a new form with FormGroup', () => {
        const formGroup = service.createPhienBanTepFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            phienBan: expect.any(Object),
            duongDan: expect.any(Object),
            maBam: expect.any(Object),
            taoLuc: expect.any(Object),
            tepVanBan: expect.any(Object),
            nguoiTao: expect.any(Object),
          }),
        );
      });
    });

    describe('getPhienBanTep', () => {
      it('should return NewPhienBanTep for default PhienBanTep initial value', () => {
        const formGroup = service.createPhienBanTepFormGroup(sampleWithNewData);

        const phienBanTep = service.getPhienBanTep(formGroup);

        expect(phienBanTep).toMatchObject(sampleWithNewData);
      });

      it('should return NewPhienBanTep for empty PhienBanTep initial value', () => {
        const formGroup = service.createPhienBanTepFormGroup();

        const phienBanTep = service.getPhienBanTep(formGroup);

        expect(phienBanTep).toMatchObject({});
      });

      it('should return IPhienBanTep', () => {
        const formGroup = service.createPhienBanTepFormGroup(sampleWithRequiredData);

        const phienBanTep = service.getPhienBanTep(formGroup);

        expect(phienBanTep).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPhienBanTep should not enable id FormControl', () => {
        const formGroup = service.createPhienBanTepFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPhienBanTep should disable id FormControl', () => {
        const formGroup = service.createPhienBanTepFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
