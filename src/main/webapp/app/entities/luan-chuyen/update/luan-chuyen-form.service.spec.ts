import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../luan-chuyen.test-samples';

import { LuanChuyenFormService } from './luan-chuyen-form.service';

describe('LuanChuyen Form Service', () => {
  let service: LuanChuyenFormService;

  beforeEach(() => {
    service = TestBed.inject(LuanChuyenFormService);
  });

  describe('Service methods', () => {
    describe('createLuanChuyenFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createLuanChuyenFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            hanhDong: expect.any(Object),
            yKien: expect.any(Object),
            thoiGian: expect.any(Object),
            thoiGianXem: expect.any(Object),
            thoiGianXuLy: expect.any(Object),
            vanBan: expect.any(Object),
            nguoiGui: expect.any(Object),
            nguoiNhan: expect.any(Object),
          }),
        );
      });

      it('passing ILuanChuyen should create a new form with FormGroup', () => {
        const formGroup = service.createLuanChuyenFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            hanhDong: expect.any(Object),
            yKien: expect.any(Object),
            thoiGian: expect.any(Object),
            thoiGianXem: expect.any(Object),
            thoiGianXuLy: expect.any(Object),
            vanBan: expect.any(Object),
            nguoiGui: expect.any(Object),
            nguoiNhan: expect.any(Object),
          }),
        );
      });
    });

    describe('getLuanChuyen', () => {
      it('should return NewLuanChuyen for default LuanChuyen initial value', () => {
        const formGroup = service.createLuanChuyenFormGroup(sampleWithNewData);

        const luanChuyen = service.getLuanChuyen(formGroup);

        expect(luanChuyen).toMatchObject(sampleWithNewData);
      });

      it('should return NewLuanChuyen for empty LuanChuyen initial value', () => {
        const formGroup = service.createLuanChuyenFormGroup();

        const luanChuyen = service.getLuanChuyen(formGroup);

        expect(luanChuyen).toMatchObject({});
      });

      it('should return ILuanChuyen', () => {
        const formGroup = service.createLuanChuyenFormGroup(sampleWithRequiredData);

        const luanChuyen = service.getLuanChuyen(formGroup);

        expect(luanChuyen).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ILuanChuyen should not enable id FormControl', () => {
        const formGroup = service.createLuanChuyenFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewLuanChuyen should disable id FormControl', () => {
        const formGroup = service.createLuanChuyenFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
