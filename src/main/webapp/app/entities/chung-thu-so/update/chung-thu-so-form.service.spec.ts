import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../chung-thu-so.test-samples';

import { ChungThuSoFormService } from './chung-thu-so-form.service';

describe('ChungThuSo Form Service', () => {
  let service: ChungThuSoFormService;

  beforeEach(() => {
    service = TestBed.inject(ChungThuSoFormService);
  });

  describe('Service methods', () => {
    describe('createChungThuSoFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createChungThuSoFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            soSerial: expect.any(Object),
            chuThe: expect.any(Object),
            toChucCap: expect.any(Object),
            hieuLucTu: expect.any(Object),
            hieuLucDen: expect.any(Object),
            duongDanTep: expect.any(Object),
            matKhauTep: expect.any(Object),
            trangThai: expect.any(Object),
            nguoiDung: expect.any(Object),
          }),
        );
      });

      it('passing IChungThuSo should create a new form with FormGroup', () => {
        const formGroup = service.createChungThuSoFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            soSerial: expect.any(Object),
            chuThe: expect.any(Object),
            toChucCap: expect.any(Object),
            hieuLucTu: expect.any(Object),
            hieuLucDen: expect.any(Object),
            duongDanTep: expect.any(Object),
            matKhauTep: expect.any(Object),
            trangThai: expect.any(Object),
            nguoiDung: expect.any(Object),
          }),
        );
      });
    });

    describe('getChungThuSo', () => {
      it('should return NewChungThuSo for default ChungThuSo initial value', () => {
        const formGroup = service.createChungThuSoFormGroup(sampleWithNewData);

        const chungThuSo = service.getChungThuSo(formGroup);

        expect(chungThuSo).toMatchObject(sampleWithNewData);
      });

      it('should return NewChungThuSo for empty ChungThuSo initial value', () => {
        const formGroup = service.createChungThuSoFormGroup();

        const chungThuSo = service.getChungThuSo(formGroup);

        expect(chungThuSo).toMatchObject({});
      });

      it('should return IChungThuSo', () => {
        const formGroup = service.createChungThuSoFormGroup(sampleWithRequiredData);

        const chungThuSo = service.getChungThuSo(formGroup);

        expect(chungThuSo).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IChungThuSo should not enable id FormControl', () => {
        const formGroup = service.createChungThuSoFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewChungThuSo should disable id FormControl', () => {
        const formGroup = service.createChungThuSoFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
