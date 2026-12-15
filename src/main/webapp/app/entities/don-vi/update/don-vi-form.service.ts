import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IDonVi, NewDonVi } from '../don-vi.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IDonVi for edit and NewDonViFormGroupInput for create.
 */
type DonViFormGroupInput = IDonVi | PartialWithRequiredKeyOf<NewDonVi>;

type DonViFormDefaults = Pick<NewDonVi, 'id'>;

type DonViFormGroupContent = {
  id: FormControl<IDonVi['id'] | NewDonVi['id']>;
  ma: FormControl<IDonVi['ma']>;
  ten: FormControl<IDonVi['ten']>;
  thuTu: FormControl<IDonVi['thuTu']>;
  parent: FormControl<IDonVi['parent']>;
};

export type DonViFormGroup = FormGroup<DonViFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class DonViFormService {
  createDonViFormGroup(donVi?: DonViFormGroupInput): DonViFormGroup {
    const donViRawValue = {
      ...this.getFormDefaults(),
      ...(donVi ?? { id: null }),
    };

    return new FormGroup<DonViFormGroupContent>({
      id: new FormControl(
        { value: donViRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      ma: new FormControl(donViRawValue.ma, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      ten: new FormControl(donViRawValue.ten, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      thuTu: new FormControl(donViRawValue.thuTu),
      parent: new FormControl(donViRawValue.parent),
    });
  }

  getDonVi(form: DonViFormGroup): IDonVi | NewDonVi {
    return form.getRawValue();
  }

  resetForm(form: DonViFormGroup, donVi: DonViFormGroupInput): void {
    const donViRawValue = { ...this.getFormDefaults(), ...donVi };
    form.reset({
      ...donViRawValue,
      id: { value: donViRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): DonViFormDefaults {
    return {
      id: null,
    };
  }
}
