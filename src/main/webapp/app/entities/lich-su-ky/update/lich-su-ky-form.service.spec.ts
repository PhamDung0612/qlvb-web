import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../lich-su-ky.test-samples';

import { LichSuKyFormService } from './lich-su-ky-form.service';

describe('LichSuKy Form Service', () => {
  let service: LichSuKyFormService;

  beforeEach(() => {
    service = TestBed.inject(LichSuKyFormService);
  });

  describe('Service methods', () => {
    describe('createLichSuKyFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createLichSuKyFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            loaiKy: expect.any(Object),
            thoiGian: expect.any(Object),
            maBamTruoc: expect.any(Object),
            maBamSau: expect.any(Object),
            ketQua: expect.any(Object),
            thongBao: expect.any(Object),
            tepVanBan: expect.any(Object),
            nguoiDung: expect.any(Object),
            chungThuSo: expect.any(Object),
          }),
        );
      });

      it('passing ILichSuKy should create a new form with FormGroup', () => {
        const formGroup = service.createLichSuKyFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            loaiKy: expect.any(Object),
            thoiGian: expect.any(Object),
            maBamTruoc: expect.any(Object),
            maBamSau: expect.any(Object),
            ketQua: expect.any(Object),
            thongBao: expect.any(Object),
            tepVanBan: expect.any(Object),
            nguoiDung: expect.any(Object),
            chungThuSo: expect.any(Object),
          }),
        );
      });
    });

    describe('getLichSuKy', () => {
      it('should return NewLichSuKy for default LichSuKy initial value', () => {
        const formGroup = service.createLichSuKyFormGroup(sampleWithNewData);

        const lichSuKy = service.getLichSuKy(formGroup);

        expect(lichSuKy).toMatchObject(sampleWithNewData);
      });

      it('should return NewLichSuKy for empty LichSuKy initial value', () => {
        const formGroup = service.createLichSuKyFormGroup();

        const lichSuKy = service.getLichSuKy(formGroup);

        expect(lichSuKy).toMatchObject({});
      });

      it('should return ILichSuKy', () => {
        const formGroup = service.createLichSuKyFormGroup(sampleWithRequiredData);

        const lichSuKy = service.getLichSuKy(formGroup);

        expect(lichSuKy).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ILichSuKy should not enable id FormControl', () => {
        const formGroup = service.createLichSuKyFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewLichSuKy should disable id FormControl', () => {
        const formGroup = service.createLichSuKyFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
