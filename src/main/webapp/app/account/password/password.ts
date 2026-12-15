import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';

import { AccountService } from 'app/core/auth/account.service';

import { PasswordService } from './password.service';

/** Mật khẩu mới tối thiểu 8 ký tự (máy chủ chấp nhận từ 4, giao diện yêu cầu chặt hơn). */
const DO_DAI_TOI_THIEU = 8;

interface DieuKien {
  ten: string;
  dat: boolean;
}

/**
 * Đổi mật khẩu: nhập mật khẩu hiện tại, mật khẩu mới (có thanh đo độ mạnh và danh sách điều kiện) và xác nhận.
 * Lưu ý: mật khẩu đăng nhập khác mật khẩu bảo vệ khóa ký số (.p12) của chứng thư.
 */
@Component({
  selector: 'jhi-password',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './password.html',
})
export default class Password {
  readonly success = signal(false);
  readonly loi = signal<string | null>(null);
  readonly dangLuu = signal(false);
  readonly hien = signal<Record<'cu' | 'moi' | 'xacNhan', boolean>>({ cu: false, moi: false, xacNhan: false });
  readonly account = inject(AccountService).account;
  readonly doDaiToiThieu = DO_DAI_TOI_THIEU;

  passwordForm = new FormGroup({
    currentPassword: new FormControl('', { nonNullable: true, validators: Validators.required }),
    newPassword: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(DO_DAI_TOI_THIEU), Validators.maxLength(100)],
    }),
    confirmPassword: new FormControl('', { nonNullable: true, validators: Validators.required }),
  });

  private readonly giaTri = toSignal(this.passwordForm.valueChanges, { initialValue: this.passwordForm.getRawValue() });

  readonly dieuKien = computed<DieuKien[]>(() => {
    const m = this.giaTri().newPassword ?? '';
    return [
      { ten: `Ít nhất ${DO_DAI_TOI_THIEU} ký tự`, dat: m.length >= DO_DAI_TOI_THIEU },
      { ten: 'Có chữ hoa và chữ thường', dat: /[a-zà-ỹ]/.test(m) && /[A-ZÀ-Ỹ]/.test(m) },
      { ten: 'Có chữ số', dat: /\d/.test(m) },
      { ten: 'Có ký tự đặc biệt (!@#$…)', dat: /[^\p{L}\d\s]/u.test(m) },
      { ten: 'Khác mật khẩu hiện tại', dat: m.length > 0 && m !== this.giaTri().currentPassword },
    ];
  });

  /** 0–4: số điều kiện độ mạnh đạt được (không tính điều kiện "khác mật khẩu cũ"). */
  readonly doManh = computed(() => (this.giaTri().newPassword ? this.dieuKien().slice(0, 4).filter(d => d.dat).length : 0));
  readonly nhanDoManh = computed(() => ['Rất yếu', 'Yếu', 'Trung bình', 'Khá', 'Mạnh'][this.doManh()]);
  readonly khongKhop = computed(() => {
    const v = this.giaTri();
    return !!v.confirmPassword && v.confirmPassword !== v.newPassword;
  });
  readonly trungMatKhauCu = computed(() => {
    const v = this.giaTri();
    return !!v.newPassword && v.newPassword === v.currentPassword;
  });

  private readonly passwordService = inject(PasswordService);

  doiHien(o: 'cu' | 'moi' | 'xacNhan'): void {
    this.hien.update(h => ({ ...h, [o]: !h[o] }));
  }

  changePassword(): void {
    this.loi.set(null);
    this.success.set(false);
    if (this.passwordForm.invalid || this.khongKhop() || this.trungMatKhauCu()) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    const { newPassword, currentPassword } = this.passwordForm.getRawValue();
    this.dangLuu.set(true);
    this.passwordService.save(newPassword, currentPassword).subscribe({
      next: () => {
        this.dangLuu.set(false);
        this.success.set(true);
        this.passwordForm.reset();
      },
      error: (err: HttpErrorResponse) => {
        this.dangLuu.set(false);
        this.loi.set(err.status === 400 ? 'Mật khẩu hiện tại không đúng.' : 'Không đổi được mật khẩu, vui lòng thử lại.');
      },
    });
  }
}
