import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../don-vi.test-samples';

import { DonViFormService } from './don-vi-form.service';

describe('DonVi Form Service', () => {
  let service: DonViFormService;

  beforeEach(() => {
    service = TestBed.inject(DonViFormService);
  });

  describe('Service methods', () => {
    describe('createDonViFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createDonViFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            ma: expect.any(Object),
            ten: expect.any(Object),
            thuTu: expect.any(Object),
            parent: expect.any(Object),
          }),
        );
      });

      it('passing IDonVi should create a new form with FormGroup', () => {
        const formGroup = service.createDonViFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            ma: expect.any(Object),
            ten: expect.any(Object),
            thuTu: expect.any(Object),
            parent: expect.any(Object),
          }),
        );
      });
    });

    describe('getDonVi', () => {
      it('should return NewDonVi for default DonVi initial value', () => {
        const formGroup = service.createDonViFormGroup(sampleWithNewData);

        const donVi = service.getDonVi(formGroup);

        expect(donVi).toMatchObject(sampleWithNewData);
      });

      it('should return NewDonVi for empty DonVi initial value', () => {
        const formGroup = service.createDonViFormGroup();

        const donVi = service.getDonVi(formGroup);

        expect(donVi).toMatchObject({});
      });

      it('should return IDonVi', () => {
        const formGroup = service.createDonViFormGroup(sampleWithRequiredData);

        const donVi = service.getDonVi(formGroup);

        expect(donVi).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IDonVi should not enable id FormControl', () => {
        const formGroup = service.createDonViFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewDonVi should disable id FormControl', () => {
        const formGroup = service.createDonViFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
