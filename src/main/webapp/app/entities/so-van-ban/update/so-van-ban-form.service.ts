import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ISoVanBan, NewSoVanBan } from '../so-van-ban.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISoVanBan for edit and NewSoVanBanFormGroupInput for create.
 */
type SoVanBanFormGroupInput = ISoVanBan | PartialWithRequiredKeyOf<NewSoVanBan>;

type SoVanBanFormDefaults = Pick<NewSoVanBan, 'id'>;

type SoVanBanFormGroupContent = {
  id: FormControl<ISoVanBan['id'] | NewSoVanBan['id']>;
  ten: FormControl<ISoVanBan['ten']>;
  loai: FormControl<ISoVanBan['loai']>;
  nam: FormControl<ISoVanBan['nam']>;
  soHienTai: FormControl<ISoVanBan['soHienTai']>;
  donVi: FormControl<ISoVanBan['donVi']>;
};

export type SoVanBanFormGroup = FormGroup<SoVanBanFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SoVanBanFormService {
  createSoVanBanFormGroup(soVanBan?: SoVanBanFormGroupInput): SoVanBanFormGroup {
    const soVanBanRawValue = {
      ...this.getFormDefaults(),
      ...(soVanBan ?? { id: null }),
    };

    return new FormGroup<SoVanBanFormGroupContent>({
      id: new FormControl(
        { value: soVanBanRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      ten: new FormControl(soVanBanRawValue.ten, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      loai: new FormControl(soVanBanRawValue.loai, {
        validators: [Validators.required],
      }),
      nam: new FormControl(soVanBanRawValue.nam, {
        validators: [Validators.required],
      }),
      soHienTai: new FormControl(soVanBanRawValue.soHienTai, {
        validators: [Validators.required],
      }),
      donVi: new FormControl(soVanBanRawValue.donVi, {
        validators: [Validators.required],
      }),
    });
  }

  getSoVanBan(form: SoVanBanFormGroup): ISoVanBan | NewSoVanBan {
    return form.getRawValue();
  }

  resetForm(form: SoVanBanFormGroup, soVanBan: SoVanBanFormGroupInput): void {
    const soVanBanRawValue = { ...this.getFormDefaults(), ...soVanBan };
    form.reset({
      ...soVanBanRawValue,
      id: { value: soVanBanRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): SoVanBanFormDefaults {
    return {
      id: null,
    };
  }
}
