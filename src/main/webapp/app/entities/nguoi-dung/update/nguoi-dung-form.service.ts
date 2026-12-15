import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { INguoiDung, NewNguoiDung } from '../nguoi-dung.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts INguoiDung for edit and NewNguoiDungFormGroupInput for create.
 */
type NguoiDungFormGroupInput = INguoiDung | PartialWithRequiredKeyOf<NewNguoiDung>;

type NguoiDungFormDefaults = Pick<NewNguoiDung, 'id'>;

type NguoiDungFormGroupContent = {
  id: FormControl<INguoiDung['id'] | NewNguoiDung['id']>;
  hoTen: FormControl<INguoiDung['hoTen']>;
  soDienThoai: FormControl<INguoiDung['soDienThoai']>;
  user: FormControl<INguoiDung['user']>;
  donVi: FormControl<INguoiDung['donVi']>;
  chucVu: FormControl<INguoiDung['chucVu']>;
};

export type NguoiDungFormGroup = FormGroup<NguoiDungFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class NguoiDungFormService {
  createNguoiDungFormGroup(nguoiDung?: NguoiDungFormGroupInput): NguoiDungFormGroup {
    const nguoiDungRawValue = {
      ...this.getFormDefaults(),
      ...(nguoiDung ?? { id: null }),
    };

    return new FormGroup<NguoiDungFormGroupContent>({
      id: new FormControl(
        { value: nguoiDungRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      hoTen: new FormControl(nguoiDungRawValue.hoTen, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      soDienThoai: new FormControl(nguoiDungRawValue.soDienThoai, {
        validators: [Validators.maxLength(20)],
      }),
      user: new FormControl(nguoiDungRawValue.user),
      donVi: new FormControl(nguoiDungRawValue.donVi),
      chucVu: new FormControl(nguoiDungRawValue.chucVu),
    });
  }

  getNguoiDung(form: NguoiDungFormGroup): INguoiDung | NewNguoiDung {
    return form.getRawValue();
  }

  resetForm(form: NguoiDungFormGroup, nguoiDung: NguoiDungFormGroupInput): void {
    const nguoiDungRawValue = { ...this.getFormDefaults(), ...nguoiDung };
    form.reset({
      ...nguoiDungRawValue,
      id: { value: nguoiDungRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): NguoiDungFormDefaults {
    return {
      id: null,
    };
  }
}
