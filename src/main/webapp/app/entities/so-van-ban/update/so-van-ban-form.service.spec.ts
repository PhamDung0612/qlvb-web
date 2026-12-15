import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../so-van-ban.test-samples';

import { SoVanBanFormService } from './so-van-ban-form.service';

describe('SoVanBan Form Service', () => {
  let service: SoVanBanFormService;

  beforeEach(() => {
    service = TestBed.inject(SoVanBanFormService);
  });

  describe('Service methods', () => {
    describe('createSoVanBanFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSoVanBanFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            ten: expect.any(Object),
            loai: expect.any(Object),
            nam: expect.any(Object),
            soHienTai: expect.any(Object),
            donVi: expect.any(Object),
          }),
        );
      });

      it('passing ISoVanBan should create a new form with FormGroup', () => {
        const formGroup = service.createSoVanBanFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            ten: expect.any(Object),
            loai: expect.any(Object),
            nam: expect.any(Object),
            soHienTai: expect.any(Object),
            donVi: expect.any(Object),
          }),
        );
      });
    });

    describe('getSoVanBan', () => {
      it('should return NewSoVanBan for default SoVanBan initial value', () => {
        const formGroup = service.createSoVanBanFormGroup(sampleWithNewData);

        const soVanBan = service.getSoVanBan(formGroup);

        expect(soVanBan).toMatchObject(sampleWithNewData);
      });

      it('should return NewSoVanBan for empty SoVanBan initial value', () => {
        const formGroup = service.createSoVanBanFormGroup();

        const soVanBan = service.getSoVanBan(formGroup);

        expect(soVanBan).toMatchObject({});
      });

      it('should return ISoVanBan', () => {
        const formGroup = service.createSoVanBanFormGroup(sampleWithRequiredData);

        const soVanBan = service.getSoVanBan(formGroup);

        expect(soVanBan).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISoVanBan should not enable id FormControl', () => {
        const formGroup = service.createSoVanBanFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSoVanBan should disable id FormControl', () => {
        const formGroup = service.createSoVanBanFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
