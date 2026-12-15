import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../tep-van-ban.test-samples';

import { TepVanBanFormService } from './tep-van-ban-form.service';

describe('TepVanBan Form Service', () => {
  let service: TepVanBanFormService;

  beforeEach(() => {
    service = TestBed.inject(TepVanBanFormService);
  });

  describe('Service methods', () => {
    describe('createTepVanBanFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTepVanBanFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tenTep: expect.any(Object),
            duongDan: expect.any(Object),
            kichThuoc: expect.any(Object),
            maBam: expect.any(Object),
            trangThaiKy: expect.any(Object),
            vanBan: expect.any(Object),
          }),
        );
      });

      it('passing ITepVanBan should create a new form with FormGroup', () => {
        const formGroup = service.createTepVanBanFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tenTep: expect.any(Object),
            duongDan: expect.any(Object),
            kichThuoc: expect.any(Object),
            maBam: expect.any(Object),
            trangThaiKy: expect.any(Object),
            vanBan: expect.any(Object),
          }),
        );
      });
    });

    describe('getTepVanBan', () => {
      it('should return NewTepVanBan for default TepVanBan initial value', () => {
        const formGroup = service.createTepVanBanFormGroup(sampleWithNewData);

        const tepVanBan = service.getTepVanBan(formGroup);

        expect(tepVanBan).toMatchObject(sampleWithNewData);
      });

      it('should return NewTepVanBan for empty TepVanBan initial value', () => {
        const formGroup = service.createTepVanBanFormGroup();

        const tepVanBan = service.getTepVanBan(formGroup);

        expect(tepVanBan).toMatchObject({});
      });

      it('should return ITepVanBan', () => {
        const formGroup = service.createTepVanBanFormGroup(sampleWithRequiredData);

        const tepVanBan = service.getTepVanBan(formGroup);

        expect(tepVanBan).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITepVanBan should not enable id FormControl', () => {
        const formGroup = service.createTepVanBanFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTepVanBan should disable id FormControl', () => {
        const formGroup = service.createTepVanBanFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
