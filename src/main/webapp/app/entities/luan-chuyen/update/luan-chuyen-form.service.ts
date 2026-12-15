import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ILuanChuyen, NewLuanChuyen } from '../luan-chuyen.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ILuanChuyen for edit and NewLuanChuyenFormGroupInput for create.
 */
type LuanChuyenFormGroupInput = ILuanChuyen | PartialWithRequiredKeyOf<NewLuanChuyen>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ILuanChuyen | NewLuanChuyen> = Omit<T, 'thoiGian' | 'thoiGianXem' | 'thoiGianXuLy'> & {
  thoiGian?: string | null;
  thoiGianXem?: string | null;
  thoiGianXuLy?: string | null;
};

type LuanChuyenFormRawValue = FormValueOf<ILuanChuyen>;

type NewLuanChuyenFormRawValue = FormValueOf<NewLuanChuyen>;

type LuanChuyenFormDefaults = Pick<NewLuanChuyen, 'id' | 'thoiGian' | 'thoiGianXem' | 'thoiGianXuLy'>;

type LuanChuyenFormGroupContent = {
  id: FormControl<LuanChuyenFormRawValue['id'] | NewLuanChuyen['id']>;
  hanhDong: FormControl<LuanChuyenFormRawValue['hanhDong']>;
  yKien: FormControl<LuanChuyenFormRawValue['yKien']>;
  thoiGian: FormControl<LuanChuyenFormRawValue['thoiGian']>;
  thoiGianXem: FormControl<LuanChuyenFormRawValue['thoiGianXem']>;
  thoiGianXuLy: FormControl<LuanChuyenFormRawValue['thoiGianXuLy']>;
  vanBan: FormControl<LuanChuyenFormRawValue['vanBan']>;
  nguoiGui: FormControl<LuanChuyenFormRawValue['nguoiGui']>;
  nguoiNhan: FormControl<LuanChuyenFormRawValue['nguoiNhan']>;
};

export type LuanChuyenFormGroup = FormGroup<LuanChuyenFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class LuanChuyenFormService {
  createLuanChuyenFormGroup(luanChuyen?: LuanChuyenFormGroupInput): LuanChuyenFormGroup {
    const luanChuyenRawValue = this.convertLuanChuyenToLuanChuyenRawValue({
      ...this.getFormDefaults(),
      ...(luanChuyen ?? { id: null }),
    });

    return new FormGroup<LuanChuyenFormGroupContent>({
      id: new FormControl(
        { value: luanChuyenRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      hanhDong: new FormControl(luanChuyenRawValue.hanhDong, {
        validators: [Validators.required],
      }),
      yKien: new FormControl(luanChuyenRawValue.yKien, {
        validators: [Validators.maxLength(1000)],
      }),
      thoiGian: new FormControl(luanChuyenRawValue.thoiGian, {
        validators: [Validators.required],
      }),
      thoiGianXem: new FormControl(luanChuyenRawValue.thoiGianXem),
      thoiGianXuLy: new FormControl(luanChuyenRawValue.thoiGianXuLy),
      vanBan: new FormControl(luanChuyenRawValue.vanBan, {
        validators: [Validators.required],
      }),
      nguoiGui: new FormControl(luanChuyenRawValue.nguoiGui, {
        validators: [Validators.required],
      }),
      nguoiNhan: new FormControl(luanChuyenRawValue.nguoiNhan),
    });
  }

  getLuanChuyen(form: LuanChuyenFormGroup): ILuanChuyen | NewLuanChuyen {
    return this.convertLuanChuyenRawValueToLuanChuyen(form.getRawValue());
  }

  resetForm(form: LuanChuyenFormGroup, luanChuyen: LuanChuyenFormGroupInput): void {
    const luanChuyenRawValue = this.convertLuanChuyenToLuanChuyenRawValue({ ...this.getFormDefaults(), ...luanChuyen });
    form.reset({
      ...luanChuyenRawValue,
      id: { value: luanChuyenRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): LuanChuyenFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      thoiGian: currentTime,
      thoiGianXem: currentTime,
      thoiGianXuLy: currentTime,
    };
  }

  private convertLuanChuyenRawValueToLuanChuyen(
    rawLuanChuyen: LuanChuyenFormRawValue | NewLuanChuyenFormRawValue,
  ): ILuanChuyen | NewLuanChuyen {
    return {
      ...rawLuanChuyen,
      thoiGian: dayjs(rawLuanChuyen.thoiGian, DATE_TIME_FORMAT),
      thoiGianXem: dayjs(rawLuanChuyen.thoiGianXem, DATE_TIME_FORMAT),
      thoiGianXuLy: dayjs(rawLuanChuyen.thoiGianXuLy, DATE_TIME_FORMAT),
    };
  }

  private convertLuanChuyenToLuanChuyenRawValue(
    luanChuyen: ILuanChuyen | (Partial<NewLuanChuyen> & LuanChuyenFormDefaults),
  ): LuanChuyenFormRawValue | PartialWithRequiredKeyOf<NewLuanChuyenFormRawValue> {
    return {
      ...luanChuyen,
      thoiGian: luanChuyen.thoiGian ? luanChuyen.thoiGian.format(DATE_TIME_FORMAT) : undefined,
      thoiGianXem: luanChuyen.thoiGianXem ? luanChuyen.thoiGianXem.format(DATE_TIME_FORMAT) : undefined,
      thoiGianXuLy: luanChuyen.thoiGianXuLy ? luanChuyen.thoiGianXuLy.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
