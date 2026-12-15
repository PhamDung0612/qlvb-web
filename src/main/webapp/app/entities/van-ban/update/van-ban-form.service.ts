import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IVanBan, NewVanBan } from '../van-ban.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IVanBan for edit and NewVanBanFormGroupInput for create.
 */
type VanBanFormGroupInput = IVanBan | PartialWithRequiredKeyOf<NewVanBan>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IVanBan | NewVanBan> = Omit<T, 'ngayTao'> & {
  ngayTao?: string | null;
};

type VanBanFormRawValue = FormValueOf<IVanBan>;

type NewVanBanFormRawValue = FormValueOf<NewVanBan>;

type VanBanFormDefaults = Pick<NewVanBan, 'id' | 'ngayTao'>;

type VanBanFormGroupContent = {
  id: FormControl<VanBanFormRawValue['id'] | NewVanBan['id']>;
  huong: FormControl<VanBanFormRawValue['huong']>;
  trichYeu: FormControl<VanBanFormRawValue['trichYeu']>;
  hinhThuc: FormControl<VanBanFormRawValue['hinhThuc']>;
  doKhan: FormControl<VanBanFormRawValue['doKhan']>;
  doMat: FormControl<VanBanFormRawValue['doMat']>;
  linhVuc: FormControl<VanBanFormRawValue['linhVuc']>;
  hanXuLy: FormControl<VanBanFormRawValue['hanXuLy']>;
  ngayTao: FormControl<VanBanFormRawValue['ngayTao']>;
  so: FormControl<VanBanFormRawValue['so']>;
  soKyHieu: FormControl<VanBanFormRawValue['soKyHieu']>;
  ngayVanBan: FormControl<VanBanFormRawValue['ngayVanBan']>;
  trangThai: FormControl<VanBanFormRawValue['trangThai']>;
  lyDoTraLai: FormControl<VanBanFormRawValue['lyDoTraLai']>;
  coQuanBanHanh: FormControl<VanBanFormRawValue['coQuanBanHanh']>;
  ngayDen: FormControl<VanBanFormRawValue['ngayDen']>;
  donVi: FormControl<VanBanFormRawValue['donVi']>;
  soVanBan: FormControl<VanBanFormRawValue['soVanBan']>;
  nguoiTao: FormControl<VanBanFormRawValue['nguoiTao']>;
  nguoiXuLy: FormControl<VanBanFormRawValue['nguoiXuLy']>;
};

export type VanBanFormGroup = FormGroup<VanBanFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class VanBanFormService {
  createVanBanFormGroup(vanBan?: VanBanFormGroupInput): VanBanFormGroup {
    const vanBanRawValue = this.convertVanBanToVanBanRawValue({
      ...this.getFormDefaults(),
      ...(vanBan ?? { id: null }),
    });

    return new FormGroup<VanBanFormGroupContent>({
      id: new FormControl(
        { value: vanBanRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      huong: new FormControl(vanBanRawValue.huong, {
        validators: [Validators.required],
      }),
      trichYeu: new FormControl(vanBanRawValue.trichYeu, {
        validators: [Validators.required, Validators.maxLength(1000)],
      }),
      hinhThuc: new FormControl(vanBanRawValue.hinhThuc, {
        validators: [Validators.maxLength(100)],
      }),
      doKhan: new FormControl(vanBanRawValue.doKhan),
      doMat: new FormControl(vanBanRawValue.doMat),
      linhVuc: new FormControl(vanBanRawValue.linhVuc, {
        validators: [Validators.maxLength(200)],
      }),
      hanXuLy: new FormControl(vanBanRawValue.hanXuLy),
      ngayTao: new FormControl(vanBanRawValue.ngayTao),
      so: new FormControl(vanBanRawValue.so),
      soKyHieu: new FormControl(vanBanRawValue.soKyHieu, {
        validators: [Validators.maxLength(100)],
      }),
      ngayVanBan: new FormControl(vanBanRawValue.ngayVanBan),
      trangThai: new FormControl(vanBanRawValue.trangThai, {
        validators: [Validators.required],
      }),
      lyDoTraLai: new FormControl(vanBanRawValue.lyDoTraLai, {
        validators: [Validators.maxLength(1000)],
      }),
      coQuanBanHanh: new FormControl(vanBanRawValue.coQuanBanHanh, {
        validators: [Validators.maxLength(255)],
      }),
      ngayDen: new FormControl(vanBanRawValue.ngayDen),
      donVi: new FormControl(vanBanRawValue.donVi, {
        validators: [Validators.required],
      }),
      soVanBan: new FormControl(vanBanRawValue.soVanBan),
      nguoiTao: new FormControl(vanBanRawValue.nguoiTao),
      nguoiXuLy: new FormControl(vanBanRawValue.nguoiXuLy),
    });
  }

  getVanBan(form: VanBanFormGroup): IVanBan | NewVanBan {
    return this.convertVanBanRawValueToVanBan(form.getRawValue());
  }

  resetForm(form: VanBanFormGroup, vanBan: VanBanFormGroupInput): void {
    const vanBanRawValue = this.convertVanBanToVanBanRawValue({ ...this.getFormDefaults(), ...vanBan });
    form.reset({
      ...vanBanRawValue,
      id: { value: vanBanRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): VanBanFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      ngayTao: currentTime,
    };
  }

  private convertVanBanRawValueToVanBan(rawVanBan: VanBanFormRawValue | NewVanBanFormRawValue): IVanBan | NewVanBan {
    return {
      ...rawVanBan,
      ngayTao: dayjs(rawVanBan.ngayTao, DATE_TIME_FORMAT),
    };
  }

  private convertVanBanToVanBanRawValue(
    vanBan: IVanBan | (Partial<NewVanBan> & VanBanFormDefaults),
  ): VanBanFormRawValue | PartialWithRequiredKeyOf<NewVanBanFormRawValue> {
    return {
      ...vanBan,
      ngayTao: vanBan.ngayTao ? vanBan.ngayTao.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
