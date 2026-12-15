import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';

import { AccountService } from 'app/core/auth/account.service';
import { Authority, QUYEN_SOAN_VAN_BAN } from 'app/shared/jhipster/constants';
import { MAU_TRANG_THAI, QuyTrinhService, TEN_TRANG_THAI, VanBanDen, VanBanTomTat } from '../quy-trinh.service';

@Component({
  selector: 'jhi-trang-chu',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './trang-chu.html',
  imports: [RouterLink],
})
export default class TrangChu {
  readonly qt = inject(QuyTrinhService);
  private readonly taiKhoan = inject(AccountService);
  readonly laLanhDao = computed(() => this.taiKhoan.hasAnyAuthority(Authority.LANH_DAO));
  readonly laVanThu = computed(() => this.taiKhoan.hasAnyAuthority(Authority.VAN_THU));
  readonly duocSoan = computed(() => this.taiKhoan.hasAnyAuthority(QUYEN_SOAN_VAN_BAN));
  readonly hangCho = computed(() => {
    if (this.laLanhDao()) {
      return { loai: 'cho-ky', ten: 'Văn bản chờ tôi ký' };
    }
    if (this.laVanThu()) {
      // gồm cả văn bản chờ cấp số và đã cấp số chờ đóng dấu, phát hành
      return { loai: 'cho-xu-ly', ten: 'Văn bản chờ phát hành' };
    }
    return this.duocSoan() ? { loai: 'du-thao', ten: 'Dự thảo cần xử lý' } : null;
  });
  readonly viecCanLam = toSignal(
    toObservable(this.hangCho).pipe(
      switchMap(hang =>
        hang
          ? this.qt.vanBanDi(hang.loai).pipe(
              map(ds => ({ ds: ds.slice(0, 6), loi: false })),
              startWith(null),
              catchError(() => of({ ds: [] as VanBanTomTat[], loi: true })),
            )
          : of(null),
      ),
    ),
  );
  /** Lãnh đạo, văn thư: văn bản đến đã vào sổ đang chờ tôi xử lý. */
  readonly denChoXuLy = toSignal(
    toObservable(computed(() => this.laLanhDao() || this.laVanThu())).pipe(
      switchMap(co =>
        co
          ? this.qt.vanBanDen('cho-xu-ly').pipe(
              // phối hợp đã có khung "Văn bản cần cho ý kiến" riêng
              map(ds => ds.filter(d => d.vaiTro !== 'PH').slice(0, 6)),
              catchError(() => of([] as VanBanDen[])),
            )
          : of([] as VanBanDen[]),
      ),
    ),
    { initialValue: [] as VanBanDen[] },
  );
  /** Mọi vai: văn bản được mời phối hợp, chưa cho ý kiến (chuyên viên cũng có thể được mời). */
  readonly canChoYKien = toSignal(
    this.qt.canChoYKien().pipe(
      map(ds => ds.slice(0, 6)),
      catchError(() => of([] as VanBanTomTat[])),
    ),
    { initialValue: [] as VanBanTomTat[] },
  );
  readonly tenTrangThai = TEN_TRANG_THAI;
  readonly mauTrangThai = MAU_TRANG_THAI;

  readonly buoc = [
    { icon: 'edit_document', ten: 'Soạn và trình ký', ai: 'Người soạn chọn lãnh đạo, theo dõi ở Đã trình ký' },
    { icon: 'signature', ten: 'Ký nháy (nếu có), rồi ký chính', ai: 'Lãnh đạo mở Chờ tôi ký, ký theo lượt hoặc trả lại' },
    { icon: 'approval', ten: 'Rà soát thể thức, cấp số, đóng dấu, phát hành', ai: 'Văn thư mở Chờ cấp số khi lãnh đạo đã ký chính và chuyển văn thư' },
    { icon: 'inbox', ten: 'Vào sổ văn bản đến', ai: 'Văn thư nơi nhận: hệ thống tự kiểm tra chữ ký, vào sổ, đóng dấu đến, chuyển lãnh đạo' },
  ];

  constructor() {
    // tài khoản chỉ làm quản trị (không soạn, ký, văn thư) thì trang chủ là trang quản trị
    if (this.taiKhoan.hasAnyAuthority(Authority.ADMIN) && !this.laLanhDao() && !this.laVanThu() && !this.duocSoan()) {
      inject(Router).navigate(['/quan-tri'], { replaceUrl: true });
      return;
    }
    this.qt.lamMoiThongKe();
  }
}
