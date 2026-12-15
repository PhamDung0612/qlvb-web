import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPhienBanTep, NewPhienBanTep } from '../phien-ban-tep.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPhienBanTep for edit and NewPhienBanTepFormGroupInput for create.
 */
type PhienBanTepFormGroupInput = IPhienBanTep | PartialWithRequiredKeyOf<NewPhienBanTep>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPhienBanTep | NewPhienBanTep> = Omit<T, 'taoLuc'> & {
  taoLuc?: string | null;
};

type PhienBanTepFormRawValue = FormValueOf<IPhienBanTep>;

type NewPhienBanTepFormRawValue = FormValueOf<NewPhienBanTep>;

type PhienBanTepFormDefaults = Pick<NewPhienBanTep, 'id' | 'taoLuc'>;

type PhienBanTepFormGroupContent = {
  id: FormControl<PhienBanTepFormRawValue['id'] | NewPhienBanTep['id']>;
  phienBan: FormControl<PhienBanTepFormRawValue['phienBan']>;
  duongDan: FormControl<PhienBanTepFormRawValue['duongDan']>;
  maBam: FormControl<PhienBanTepFormRawValue['maBam']>;
  taoLuc: FormControl<PhienBanTepFormRawValue['taoLuc']>;
  tepVanBan: FormControl<PhienBanTepFormRawValue['tepVanBan']>;
  nguoiTao: FormControl<PhienBanTepFormRawValue['nguoiTao']>;
};

export type PhienBanTepFormGroup = FormGroup<PhienBanTepFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PhienBanTepFormService {
  createPhienBanTepFormGroup(phienBanTep?: PhienBanTepFormGroupInput): PhienBanTepFormGroup {
    const phienBanTepRawValue = this.convertPhienBanTepToPhienBanTepRawValue({
      ...this.getFormDefaults(),
      ...(phienBanTep ?? { id: null }),
    });

    return new FormGroup<PhienBanTepFormGroupContent>({
      id: new FormControl(
        { value: phienBanTepRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      phienBan: new FormControl(phienBanTepRawValue.phienBan, {
        validators: [Validators.required],
      }),
      duongDan: new FormControl(phienBanTepRawValue.duongDan, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      maBam: new FormControl(phienBanTepRawValue.maBam, {
        validators: [Validators.maxLength(64)],
      }),
      taoLuc: new FormControl(phienBanTepRawValue.taoLuc),
      tepVanBan: new FormControl(phienBanTepRawValue.tepVanBan, {
        validators: [Validators.required],
      }),
      nguoiTao: new FormControl(phienBanTepRawValue.nguoiTao),
    });
  }

  getPhienBanTep(form: PhienBanTepFormGroup): IPhienBanTep | NewPhienBanTep {
    return this.convertPhienBanTepRawValueToPhienBanTep(form.getRawValue());
  }

  resetForm(form: PhienBanTepFormGroup, phienBanTep: PhienBanTepFormGroupInput): void {
    const phienBanTepRawValue = this.convertPhienBanTepToPhienBanTepRawValue({ ...this.getFormDefaults(), ...phienBanTep });
    form.reset({
      ...phienBanTepRawValue,
      id: { value: phienBanTepRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): PhienBanTepFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      taoLuc: currentTime,
    };
  }

  private convertPhienBanTepRawValueToPhienBanTep(
    rawPhienBanTep: PhienBanTepFormRawValue | NewPhienBanTepFormRawValue,
  ): IPhienBanTep | NewPhienBanTep {
    return {
      ...rawPhienBanTep,
      taoLuc: dayjs(rawPhienBanTep.taoLuc, DATE_TIME_FORMAT),
    };
  }

  private convertPhienBanTepToPhienBanTepRawValue(
    phienBanTep: IPhienBanTep | (Partial<NewPhienBanTep> & PhienBanTepFormDefaults),
  ): PhienBanTepFormRawValue | PartialWithRequiredKeyOf<NewPhienBanTepFormRawValue> {
    return {
      ...phienBanTep,
      taoLuc: phienBanTep.taoLuc ? phienBanTep.taoLuc.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
