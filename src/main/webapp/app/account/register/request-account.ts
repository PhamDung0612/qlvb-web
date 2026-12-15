import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import AuthShell from 'app/shared/auth-shell/auth-shell';

/** Trang "Đăng ký": hệ thống không cho tự đăng ký – tài khoản do quản trị cấp theo vị trí công tác. */
@Component({
  selector: 'jhi-request-account',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [AuthShell, RouterLink],
  template: `
    <jhi-auth-shell>
      <h1 class="auth-title nhan">Đăng ký tài khoản</h1>
      <p class="auth-intro">Tài khoản được quản trị đơn vị cấp theo chức vụ và quyền xử lý văn bản.</p>

      <ol class="auth-steps">
        <li>Liên hệ văn thư hoặc quản trị đơn vị</li>
        <li>Quản trị tạo tài khoản và phân quyền</li>
        <li>Nhận mật khẩu tạm và đăng nhập</li>
      </ol>

      <a class="auth-submit" routerLink="/login">Quay lại đăng nhập</a>
    </jhi-auth-shell>
  `,
})
export default class RequestAccount {}
