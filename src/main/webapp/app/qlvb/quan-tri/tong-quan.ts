import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { thongBaoLoi } from '../quy-trinh.service';
import { QuanTriApi, TongQuan, soNgayCon } from './quan-tri.service';

/** Tổng quan quản trị: số liệu tổ chức, tài khoản, chứng thư và việc cần chú ý. */
@Component({
  selector: 'jhi-quan-tri-tong-quan',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './tong-quan.html',
  imports: [RouterLink, DatePipe],
})
export default class TongQuanQuanTri {
  private readonly api = inject(QuanTriApi);
  readonly tq = signal<TongQuan | null>(null);
  readonly loi = signal<string | null>(null);
  readonly soNgayCon = soNgayCon;

  readonly loiTat = [
    { link: '/quan-tri/don-vi', icon: 'account_tree', ten: 'Đơn vị', mo: 'Cơ quan, phòng ban dạng cây' },
    { link: '/quan-tri/chuc-vu', icon: 'workspace_premium', ten: 'Chức vụ', mo: 'Cấp bậc quyết định ký chính / ký nháy' },
    { link: '/quan-tri/can-bo', icon: 'group', ten: 'Cán bộ & tài khoản', mo: 'Hồ sơ, tài khoản, vai trò, mật khẩu' },
    { link: '/quan-tri/chung-thu', icon: 'verified_user', ten: 'Chứng thư số', mo: 'Cấp, thu hồi, theo dõi hạn' },
    { link: '/quan-tri/so-van-ban', icon: 'menu_book', ten: 'Sổ văn bản', mo: 'Sổ đi / đến theo năm, số hiện tại' },
  ];

  constructor() {
    this.api.tongQuan().subscribe({ next: t => this.tq.set(t), error: e => this.loi.set(thongBaoLoi(e)) });
  }
}
