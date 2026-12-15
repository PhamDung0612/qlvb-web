import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ITepVanBan, NewTepVanBan } from '../tep-van-ban.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITepVanBan for edit and NewTepVanBanFormGroupInput for create.
 */
type TepVanBanFormGroupInput = ITepVanBan | PartialWithRequiredKeyOf<NewTepVanBan>;

type TepVanBanFormDefaults = Pick<NewTepVanBan, 'id'>;

type TepVanBanFormGroupContent = {
  id: FormControl<ITepVanBan['id'] | NewTepVanBan['id']>;
  tenTep: FormControl<ITepVanBan['tenTep']>;
  duongDan: FormControl<ITepVanBan['duongDan']>;
  kichThuoc: FormControl<ITepVanBan['kichThuoc']>;
  maBam: FormControl<ITepVanBan['maBam']>;
  trangThaiKy: FormControl<ITepVanBan['trangThaiKy']>;
  vanBan: FormControl<ITepVanBan['vanBan']>;
};

export type TepVanBanFormGroup = FormGroup<TepVanBanFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TepVanBanFormService {
  createTepVanBanFormGroup(tepVanBan?: TepVanBanFormGroupInput): TepVanBanFormGroup {
    const tepVanBanRawValue = {
      ...this.getFormDefaults(),
      ...(tepVanBan ?? { id: null }),
    };

    return new FormGroup<TepVanBanFormGroupContent>({
      id: new FormControl(
        { value: tepVanBanRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      tenTep: new FormControl(tepVanBanRawValue.tenTep, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      duongDan: new FormControl(tepVanBanRawValue.duongDan, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      kichThuoc: new FormControl(tepVanBanRawValue.kichThuoc),
      maBam: new FormControl(tepVanBanRawValue.maBam, {
        validators: [Validators.maxLength(64)],
      }),
      trangThaiKy: new FormControl(tepVanBanRawValue.trangThaiKy, {
        validators: [Validators.required],
      }),
      vanBan: new FormControl(tepVanBanRawValue.vanBan, {
        validators: [Validators.required],
      }),
    });
  }

  getTepVanBan(form: TepVanBanFormGroup): ITepVanBan | NewTepVanBan {
    return form.getRawValue();
  }

  resetForm(form: TepVanBanFormGroup, tepVanBan: TepVanBanFormGroupInput): void {
    const tepVanBanRawValue = { ...this.getFormDefaults(), ...tepVanBan };
    form.reset({
      ...tepVanBanRawValue,
      id: { value: tepVanBanRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TepVanBanFormDefaults {
    return {
      id: null,
    };
  }
}
