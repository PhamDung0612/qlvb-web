import { AfterViewInit, ChangeDetectionStrategy, Component, ElementRef, OnInit, inject, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { finalize } from 'rxjs';

import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import AuthShell from 'app/shared/auth-shell/auth-shell';

@Component({
  selector: 'jhi-login',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, RouterLink, AuthShell],
  templateUrl: './login.html',
})
export default class Login implements OnInit, AfterViewInit {
  username = viewChild.required<ElementRef>('username');

  readonly authenticationError = signal(false);
  /** Thông báo riêng thay cho câu "sai tài khoản/mật khẩu": tài khoản bị khóa, hoặc không kết nối được máy chủ. */
  readonly loiRieng = signal<string | null>(null);
  readonly hienMatKhau = signal(false);
  readonly dangDangNhap = signal(false);

  loginForm = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    rememberMe: new FormControl(false, { nonNullable: true, validators: [Validators.required] }),
  });

  private readonly accountService = inject(AccountService);
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);

  ngOnInit(): void {
    // if already authenticated then navigate to home page
    this.accountService.identity().subscribe(() => {
      if (this.accountService.isAuthenticated()) {
        this.router.navigate(['']);
      }
    });
  }

  ngAfterViewInit(): void {
    this.username().nativeElement.focus();
  }

  doiHienThiMatKhau(): void {
    this.hienMatKhau.update(hien => !hien);
  }

  login(): void {
    if (this.dangDangNhap() || this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    this.dangDangNhap.set(true);
    this.authenticationError.set(false);
    this.loginService
      .login(this.loginForm.getRawValue())
      .pipe(finalize(() => this.dangDangNhap.set(false)))
      .subscribe({
        next: () => {
          this.authenticationError.set(false);
          if (!this.router.currentNavigation()) {
            // There were no routing during login (eg from navigationToStoredUrl)
            this.router.navigate(['']);
          }
        },
        error: (err: { status?: number; error?: { detail?: string } }) => {
          const chiTiet = err.error?.detail;
          if (chiTiet?.includes('bị khóa')) {
            this.loiRieng.set(chiTiet);
          } else if (err.status !== 400 && err.status !== 401) {
            // mất mạng, máy chủ đang khởi động lại, đường hầm gián đoạn… – không phải do nhập sai
            this.loiRieng.set('Không kết nối được máy chủ. Vui lòng thử lại sau ít phút.');
          } else {
            this.loiRieng.set(null);
          }
          this.authenticationError.set(true);
        },
      });
  }
}
