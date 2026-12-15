import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IChucVu, NewChucVu } from '../chuc-vu.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IChucVu for edit and NewChucVuFormGroupInput for create.
 */
type ChucVuFormGroupInput = IChucVu | PartialWithRequiredKeyOf<NewChucVu>;

type ChucVuFormDefaults = Pick<NewChucVu, 'id'>;

type ChucVuFormGroupContent = {
  id: FormControl<IChucVu['id'] | NewChucVu['id']>;
  ma: FormControl<IChucVu['ma']>;
  ten: FormControl<IChucVu['ten']>;
  capBac: FormControl<IChucVu['capBac']>;
};

export type ChucVuFormGroup = FormGroup<ChucVuFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ChucVuFormService {
  createChucVuFormGroup(chucVu?: ChucVuFormGroupInput): ChucVuFormGroup {
    const chucVuRawValue = {
      ...this.getFormDefaults(),
      ...(chucVu ?? { id: null }),
    };

    return new FormGroup<ChucVuFormGroupContent>({
      id: new FormControl(
        { value: chucVuRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      ma: new FormControl(chucVuRawValue.ma, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      ten: new FormControl(chucVuRawValue.ten, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      capBac: new FormControl(chucVuRawValue.capBac, {
        validators: [Validators.required],
      }),
    });
  }

  getChucVu(form: ChucVuFormGroup): IChucVu | NewChucVu {
    return form.getRawValue();
  }

  resetForm(form: ChucVuFormGroup, chucVu: ChucVuFormGroupInput): void {
    const chucVuRawValue = { ...this.getFormDefaults(), ...chucVu };
    form.reset({
      ...chucVuRawValue,
      id: { value: chucVuRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ChucVuFormDefaults {
    return {
      id: null,
    };
  }
}
