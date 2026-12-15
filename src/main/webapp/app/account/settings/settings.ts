import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Account } from 'app/core/auth/account.model';
import { AccountService } from 'app/core/auth/account.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { QuyTrinhService } from 'app/qlvb/quy-trinh.service';

const initialAccount: Account = {} as Account;

const TEN_VAI_TRO: Record<string, string> = {
  ROLE_ADMIN: 'Quản trị hệ thống',
  ROLE_LANH_DAO: 'Lãnh đạo',
  ROLE_VAN_THU: 'Văn thư',
  ROLE_CHUYEN_VIEN: 'Chuyên viên',
};

/**
 * Thông tin tài khoản: hồ sơ cán bộ (họ tên, chức vụ, đơn vị, vai trò, chứng thư số) do quản trị cập nhật nên
 * chỉ xem; người dùng tự sửa email. Ngôn ngữ cố định tiếng Việt nên không hiển thị nhưng vẫn giữ giá trị khi lưu.
 */
@Component({
  selector: 'jhi-settings',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [AlertError, ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './settings.html',
})
export default class Settings implements OnInit {
  readonly success = signal(false);
  readonly dangLuu = signal(false);

  settingsForm = new FormGroup({
    firstName: new FormControl(initialAccount.firstName, { nonNullable: true }),
    lastName: new FormControl(initialAccount.lastName, { nonNullable: true }),
    email: new FormControl(initialAccount.email, {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(5), Validators.maxLength(254), Validators.email],
    }),
    langKey: new FormControl(initialAccount.langKey, { nonNullable: true }),

    activated: new FormControl(initialAccount.activated, { nonNullable: true }),
    authorities: new FormControl(initialAccount.authorities, { nonNullable: true }),
    imageUrl: new FormControl(initialAccount.imageUrl, { nonNullable: true }),
    login: new FormControl(initialAccount.login, { nonNullable: true }),
  });

  private readonly accountService = inject(AccountService);
  private readonly qt = inject(QuyTrinhService);

  readonly canBo = this.qt.toi;
  readonly chuCaiDau = computed(() => {
    const ten = this.canBo()?.hoTen.trim().split(/\s+/).pop() ?? this.settingsForm.value.login ?? '?';
    return ten.charAt(0).toUpperCase();
  });
  readonly vaiTro = computed(() => (this.canBo()?.vaiTro ?? []).map(v => TEN_VAI_TRO[v]).filter(Boolean));
  /** Số ngày còn lại của chứng thư số; âm là đã hết hạn. */
  readonly ngayConHan = computed(() => {
    const han = this.canBo()?.chungThuHetHan;
    return han ? Math.floor((new Date(han).getTime() - Date.now()) / 86400000) : null;
  });

  ngOnInit(): void {
    if (!this.qt.toi()) {
      this.qt.taiThongTinToi();
    }
    this.accountService.identity().subscribe(account => {
      if (account) {
        this.settingsForm.patchValue(account);
      }
    });
  }

  save(): void {
    this.success.set(false);
    this.dangLuu.set(true);
    const account = this.settingsForm.getRawValue();
    this.accountService.save(account).subscribe({
      next: () => {
        this.success.set(true);
        this.dangLuu.set(false);
        this.settingsForm.markAsPristine();
        this.accountService.authenticate(account);
      },
      error: () => this.dangLuu.set(false),
    });
  }
}
