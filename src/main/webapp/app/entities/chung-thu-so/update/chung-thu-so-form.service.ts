import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IChungThuSo, NewChungThuSo } from '../chung-thu-so.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IChungThuSo for edit and NewChungThuSoFormGroupInput for create.
 */
type ChungThuSoFormGroupInput = IChungThuSo | PartialWithRequiredKeyOf<NewChungThuSo>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IChungThuSo | NewChungThuSo> = Omit<T, 'hieuLucTu' | 'hieuLucDen'> & {
  hieuLucTu?: string | null;
  hieuLucDen?: string | null;
};

type ChungThuSoFormRawValue = FormValueOf<IChungThuSo>;

type NewChungThuSoFormRawValue = FormValueOf<NewChungThuSo>;

type ChungThuSoFormDefaults = Pick<NewChungThuSo, 'id' | 'hieuLucTu' | 'hieuLucDen'>;

type ChungThuSoFormGroupContent = {
  id: FormControl<ChungThuSoFormRawValue['id'] | NewChungThuSo['id']>;
  soSerial: FormControl<ChungThuSoFormRawValue['soSerial']>;
  chuThe: FormControl<ChungThuSoFormRawValue['chuThe']>;
  toChucCap: FormControl<ChungThuSoFormRawValue['toChucCap']>;
  hieuLucTu: FormControl<ChungThuSoFormRawValue['hieuLucTu']>;
  hieuLucDen: FormControl<ChungThuSoFormRawValue['hieuLucDen']>;
  duongDanTep: FormControl<ChungThuSoFormRawValue['duongDanTep']>;
  matKhauTep: FormControl<ChungThuSoFormRawValue['matKhauTep']>;
  trangThai: FormControl<ChungThuSoFormRawValue['trangThai']>;
  nguoiDung: FormControl<ChungThuSoFormRawValue['nguoiDung']>;
};

export type ChungThuSoFormGroup = FormGroup<ChungThuSoFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ChungThuSoFormService {
  createChungThuSoFormGroup(chungThuSo?: ChungThuSoFormGroupInput): ChungThuSoFormGroup {
    const chungThuSoRawValue = this.convertChungThuSoToChungThuSoRawValue({
      ...this.getFormDefaults(),
      ...(chungThuSo ?? { id: null }),
    });

    return new FormGroup<ChungThuSoFormGroupContent>({
      id: new FormControl(
        { value: chungThuSoRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      soSerial: new FormControl(chungThuSoRawValue.soSerial, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      chuThe: new FormControl(chungThuSoRawValue.chuThe, {
        validators: [Validators.maxLength(500)],
      }),
      toChucCap: new FormControl(chungThuSoRawValue.toChucCap, {
        validators: [Validators.maxLength(500)],
      }),
      hieuLucTu: new FormControl(chungThuSoRawValue.hieuLucTu),
      hieuLucDen: new FormControl(chungThuSoRawValue.hieuLucDen),
      duongDanTep: new FormControl(chungThuSoRawValue.duongDanTep, {
        validators: [Validators.maxLength(500)],
      }),
      matKhauTep: new FormControl(chungThuSoRawValue.matKhauTep, {
        validators: [Validators.maxLength(500)],
      }),
      trangThai: new FormControl(chungThuSoRawValue.trangThai, {
        validators: [Validators.required],
      }),
      nguoiDung: new FormControl(chungThuSoRawValue.nguoiDung, {
        validators: [Validators.required],
      }),
    });
  }

  getChungThuSo(form: ChungThuSoFormGroup): IChungThuSo | NewChungThuSo {
    return this.convertChungThuSoRawValueToChungThuSo(form.getRawValue());
  }

  resetForm(form: ChungThuSoFormGroup, chungThuSo: ChungThuSoFormGroupInput): void {
    const chungThuSoRawValue = this.convertChungThuSoToChungThuSoRawValue({ ...this.getFormDefaults(), ...chungThuSo });
    form.reset({
      ...chungThuSoRawValue,
      id: { value: chungThuSoRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ChungThuSoFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      hieuLucTu: currentTime,
      hieuLucDen: currentTime,
    };
  }

  private convertChungThuSoRawValueToChungThuSo(
    rawChungThuSo: ChungThuSoFormRawValue | NewChungThuSoFormRawValue,
  ): IChungThuSo | NewChungThuSo {
    return {
      ...rawChungThuSo,
      hieuLucTu: dayjs(rawChungThuSo.hieuLucTu, DATE_TIME_FORMAT),
      hieuLucDen: dayjs(rawChungThuSo.hieuLucDen, DATE_TIME_FORMAT),
    };
  }

  private convertChungThuSoToChungThuSoRawValue(
    chungThuSo: IChungThuSo | (Partial<NewChungThuSo> & ChungThuSoFormDefaults),
  ): ChungThuSoFormRawValue | PartialWithRequiredKeyOf<NewChungThuSoFormRawValue> {
    return {
      ...chungThuSo,
      hieuLucTu: chungThuSo.hieuLucTu ? chungThuSo.hieuLucTu.format(DATE_TIME_FORMAT) : undefined,
      hieuLucDen: chungThuSo.hieuLucDen ? chungThuSo.hieuLucDen.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
