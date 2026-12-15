import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { INguoiKy, NewNguoiKy } from '../nguoi-ky.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts INguoiKy for edit and NewNguoiKyFormGroupInput for create.
 */
type NguoiKyFormGroupInput = INguoiKy | PartialWithRequiredKeyOf<NewNguoiKy>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends INguoiKy | NewNguoiKy> = Omit<T, 'thoiGianThietLap' | 'thoiGianKy'> & {
  thoiGianThietLap?: string | null;
  thoiGianKy?: string | null;
};

type NguoiKyFormRawValue = FormValueOf<INguoiKy>;

type NewNguoiKyFormRawValue = FormValueOf<NewNguoiKy>;

type NguoiKyFormDefaults = Pick<NewNguoiKy, 'id' | 'daKy' | 'thoiGianThietLap' | 'thoiGianKy'>;

type NguoiKyFormGroupContent = {
  id: FormControl<NguoiKyFormRawValue['id'] | NewNguoiKy['id']>;
  loaiKy: FormControl<NguoiKyFormRawValue['loaiKy']>;
  thuTu: FormControl<NguoiKyFormRawValue['thuTu']>;
  daKy: FormControl<NguoiKyFormRawValue['daKy']>;
  thoiGianThietLap: FormControl<NguoiKyFormRawValue['thoiGianThietLap']>;
  thoiGianKy: FormControl<NguoiKyFormRawValue['thoiGianKy']>;
  tepVanBan: FormControl<NguoiKyFormRawValue['tepVanBan']>;
  nguoiDung: FormControl<NguoiKyFormRawValue['nguoiDung']>;
};

export type NguoiKyFormGroup = FormGroup<NguoiKyFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class NguoiKyFormService {
  createNguoiKyFormGroup(nguoiKy?: NguoiKyFormGroupInput): NguoiKyFormGroup {
    const nguoiKyRawValue = this.convertNguoiKyToNguoiKyRawValue({
      ...this.getFormDefaults(),
      ...(nguoiKy ?? { id: null }),
    });

    return new FormGroup<NguoiKyFormGroupContent>({
      id: new FormControl(
        { value: nguoiKyRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      loaiKy: new FormControl(nguoiKyRawValue.loaiKy, {
        validators: [Validators.required],
      }),
      thuTu: new FormControl(nguoiKyRawValue.thuTu, {
        validators: [Validators.required],
      }),
      daKy: new FormControl(nguoiKyRawValue.daKy, {
        validators: [Validators.required],
      }),
      thoiGianThietLap: new FormControl(nguoiKyRawValue.thoiGianThietLap),
      thoiGianKy: new FormControl(nguoiKyRawValue.thoiGianKy),
      tepVanBan: new FormControl(nguoiKyRawValue.tepVanBan, {
        validators: [Validators.required],
      }),
      nguoiDung: new FormControl(nguoiKyRawValue.nguoiDung, {
        validators: [Validators.required],
      }),
    });
  }

  getNguoiKy(form: NguoiKyFormGroup): INguoiKy | NewNguoiKy {
    return this.convertNguoiKyRawValueToNguoiKy(form.getRawValue());
  }

  resetForm(form: NguoiKyFormGroup, nguoiKy: NguoiKyFormGroupInput): void {
    const nguoiKyRawValue = this.convertNguoiKyToNguoiKyRawValue({ ...this.getFormDefaults(), ...nguoiKy });
    form.reset({
      ...nguoiKyRawValue,
      id: { value: nguoiKyRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): NguoiKyFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      daKy: false,
      thoiGianThietLap: currentTime,
      thoiGianKy: currentTime,
    };
  }

  private convertNguoiKyRawValueToNguoiKy(rawNguoiKy: NguoiKyFormRawValue | NewNguoiKyFormRawValue): INguoiKy | NewNguoiKy {
    return {
      ...rawNguoiKy,
      thoiGianThietLap: dayjs(rawNguoiKy.thoiGianThietLap, DATE_TIME_FORMAT),
      thoiGianKy: dayjs(rawNguoiKy.thoiGianKy, DATE_TIME_FORMAT),
    };
  }

  private convertNguoiKyToNguoiKyRawValue(
    nguoiKy: INguoiKy | (Partial<NewNguoiKy> & NguoiKyFormDefaults),
  ): NguoiKyFormRawValue | PartialWithRequiredKeyOf<NewNguoiKyFormRawValue> {
    return {
      ...nguoiKy,
      thoiGianThietLap: nguoiKy.thoiGianThietLap ? nguoiKy.thoiGianThietLap.format(DATE_TIME_FORMAT) : undefined,
      thoiGianKy: nguoiKy.thoiGianKy ? nguoiKy.thoiGianKy.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
