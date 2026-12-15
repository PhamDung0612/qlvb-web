import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ILichSuKy, NewLichSuKy } from '../lich-su-ky.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ILichSuKy for edit and NewLichSuKyFormGroupInput for create.
 */
type LichSuKyFormGroupInput = ILichSuKy | PartialWithRequiredKeyOf<NewLichSuKy>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ILichSuKy | NewLichSuKy> = Omit<T, 'thoiGian'> & {
  thoiGian?: string | null;
};

type LichSuKyFormRawValue = FormValueOf<ILichSuKy>;

type NewLichSuKyFormRawValue = FormValueOf<NewLichSuKy>;

type LichSuKyFormDefaults = Pick<NewLichSuKy, 'id' | 'thoiGian'>;

type LichSuKyFormGroupContent = {
  id: FormControl<LichSuKyFormRawValue['id'] | NewLichSuKy['id']>;
  loaiKy: FormControl<LichSuKyFormRawValue['loaiKy']>;
  thoiGian: FormControl<LichSuKyFormRawValue['thoiGian']>;
  maBamTruoc: FormControl<LichSuKyFormRawValue['maBamTruoc']>;
  maBamSau: FormControl<LichSuKyFormRawValue['maBamSau']>;
  ketQua: FormControl<LichSuKyFormRawValue['ketQua']>;
  thongBao: FormControl<LichSuKyFormRawValue['thongBao']>;
  tepVanBan: FormControl<LichSuKyFormRawValue['tepVanBan']>;
  nguoiDung: FormControl<LichSuKyFormRawValue['nguoiDung']>;
  chungThuSo: FormControl<LichSuKyFormRawValue['chungThuSo']>;
};

export type LichSuKyFormGroup = FormGroup<LichSuKyFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class LichSuKyFormService {
  createLichSuKyFormGroup(lichSuKy?: LichSuKyFormGroupInput): LichSuKyFormGroup {
    const lichSuKyRawValue = this.convertLichSuKyToLichSuKyRawValue({
      ...this.getFormDefaults(),
      ...(lichSuKy ?? { id: null }),
    });

    return new FormGroup<LichSuKyFormGroupContent>({
      id: new FormControl(
        { value: lichSuKyRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      loaiKy: new FormControl(lichSuKyRawValue.loaiKy),
      thoiGian: new FormControl(lichSuKyRawValue.thoiGian, {
        validators: [Validators.required],
      }),
      maBamTruoc: new FormControl(lichSuKyRawValue.maBamTruoc, {
        validators: [Validators.maxLength(64)],
      }),
      maBamSau: new FormControl(lichSuKyRawValue.maBamSau, {
        validators: [Validators.maxLength(64)],
      }),
      ketQua: new FormControl(lichSuKyRawValue.ketQua, {
        validators: [Validators.required],
      }),
      thongBao: new FormControl(lichSuKyRawValue.thongBao, {
        validators: [Validators.maxLength(1000)],
      }),
      tepVanBan: new FormControl(lichSuKyRawValue.tepVanBan, {
        validators: [Validators.required],
      }),
      nguoiDung: new FormControl(lichSuKyRawValue.nguoiDung, {
        validators: [Validators.required],
      }),
      chungThuSo: new FormControl(lichSuKyRawValue.chungThuSo),
    });
  }

  getLichSuKy(form: LichSuKyFormGroup): ILichSuKy | NewLichSuKy {
    return this.convertLichSuKyRawValueToLichSuKy(form.getRawValue());
  }

  resetForm(form: LichSuKyFormGroup, lichSuKy: LichSuKyFormGroupInput): void {
    const lichSuKyRawValue = this.convertLichSuKyToLichSuKyRawValue({ ...this.getFormDefaults(), ...lichSuKy });
    form.reset({
      ...lichSuKyRawValue,
      id: { value: lichSuKyRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): LichSuKyFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      thoiGian: currentTime,
    };
  }

  private convertLichSuKyRawValueToLichSuKy(rawLichSuKy: LichSuKyFormRawValue | NewLichSuKyFormRawValue): ILichSuKy | NewLichSuKy {
    return {
      ...rawLichSuKy,
      thoiGian: dayjs(rawLichSuKy.thoiGian, DATE_TIME_FORMAT),
    };
  }

  private convertLichSuKyToLichSuKyRawValue(
    lichSuKy: ILichSuKy | (Partial<NewLichSuKy> & LichSuKyFormDefaults),
  ): LichSuKyFormRawValue | PartialWithRequiredKeyOf<NewLichSuKyFormRawValue> {
    return {
      ...lichSuKy,
      thoiGian: lichSuKy.thoiGian ? lichSuKy.thoiGian.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
