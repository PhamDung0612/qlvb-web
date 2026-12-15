import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IDonViNhan, NewDonViNhan } from '../don-vi-nhan.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IDonViNhan for edit and NewDonViNhanFormGroupInput for create.
 */
type DonViNhanFormGroupInput = IDonViNhan | PartialWithRequiredKeyOf<NewDonViNhan>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IDonViNhan | NewDonViNhan> = Omit<T, 'ngayGui' | 'ngayNhan'> & {
  ngayGui?: string | null;
  ngayNhan?: string | null;
};

type DonViNhanFormRawValue = FormValueOf<IDonViNhan>;

type NewDonViNhanFormRawValue = FormValueOf<NewDonViNhan>;

type DonViNhanFormDefaults = Pick<NewDonViNhan, 'id' | 'ngayGui' | 'ngayNhan'>;

type DonViNhanFormGroupContent = {
  id: FormControl<DonViNhanFormRawValue['id'] | NewDonViNhan['id']>;
  trangThai: FormControl<DonViNhanFormRawValue['trangThai']>;
  ngayGui: FormControl<DonViNhanFormRawValue['ngayGui']>;
  ngayNhan: FormControl<DonViNhanFormRawValue['ngayNhan']>;
  ketQuaKiemTra: FormControl<DonViNhanFormRawValue['ketQuaKiemTra']>;
  ghiChu: FormControl<DonViNhanFormRawValue['ghiChu']>;
  vanBanDi: FormControl<DonViNhanFormRawValue['vanBanDi']>;
  donVi: FormControl<DonViNhanFormRawValue['donVi']>;
  vanBanDen: FormControl<DonViNhanFormRawValue['vanBanDen']>;
};

export type DonViNhanFormGroup = FormGroup<DonViNhanFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class DonViNhanFormService {
  createDonViNhanFormGroup(donViNhan?: DonViNhanFormGroupInput): DonViNhanFormGroup {
    const donViNhanRawValue = this.convertDonViNhanToDonViNhanRawValue({
      ...this.getFormDefaults(),
      ...(donViNhan ?? { id: null }),
    });

    return new FormGroup<DonViNhanFormGroupContent>({
      id: new FormControl(
        { value: donViNhanRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      trangThai: new FormControl(donViNhanRawValue.trangThai, {
        validators: [Validators.required],
      }),
      ngayGui: new FormControl(donViNhanRawValue.ngayGui),
      ngayNhan: new FormControl(donViNhanRawValue.ngayNhan),
      ketQuaKiemTra: new FormControl(donViNhanRawValue.ketQuaKiemTra, {
        validators: [Validators.required],
      }),
      ghiChu: new FormControl(donViNhanRawValue.ghiChu, {
        validators: [Validators.maxLength(1000)],
      }),
      vanBanDi: new FormControl(donViNhanRawValue.vanBanDi, {
        validators: [Validators.required],
      }),
      donVi: new FormControl(donViNhanRawValue.donVi, {
        validators: [Validators.required],
      }),
      vanBanDen: new FormControl(donViNhanRawValue.vanBanDen),
    });
  }

  getDonViNhan(form: DonViNhanFormGroup): IDonViNhan | NewDonViNhan {
    return this.convertDonViNhanRawValueToDonViNhan(form.getRawValue());
  }

  resetForm(form: DonViNhanFormGroup, donViNhan: DonViNhanFormGroupInput): void {
    const donViNhanRawValue = this.convertDonViNhanToDonViNhanRawValue({ ...this.getFormDefaults(), ...donViNhan });
    form.reset({
      ...donViNhanRawValue,
      id: { value: donViNhanRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): DonViNhanFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      ngayGui: currentTime,
      ngayNhan: currentTime,
    };
  }

  private convertDonViNhanRawValueToDonViNhan(rawDonViNhan: DonViNhanFormRawValue | NewDonViNhanFormRawValue): IDonViNhan | NewDonViNhan {
    return {
      ...rawDonViNhan,
      ngayGui: dayjs(rawDonViNhan.ngayGui, DATE_TIME_FORMAT),
      ngayNhan: dayjs(rawDonViNhan.ngayNhan, DATE_TIME_FORMAT),
    };
  }

  private convertDonViNhanToDonViNhanRawValue(
    donViNhan: IDonViNhan | (Partial<NewDonViNhan> & DonViNhanFormDefaults),
  ): DonViNhanFormRawValue | PartialWithRequiredKeyOf<NewDonViNhanFormRawValue> {
    return {
      ...donViNhan,
      ngayGui: donViNhan.ngayGui ? donViNhan.ngayGui.format(DATE_TIME_FORMAT) : undefined,
      ngayNhan: donViNhan.ngayNhan ? donViNhan.ngayNhan.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
