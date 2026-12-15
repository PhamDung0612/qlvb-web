import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';

import { filter, map } from 'rxjs';

import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import { Authority, QUYEN_SOAN_VAN_BAN } from 'app/shared/jhipster/constants';
import { QuyTrinhService, ThongKe } from '../quy-trinh.service';

interface MucMenu {
  ten: string;
  link: string;
  dem?: (t: ThongKe) => number;
  vaiTro?: Authority[];
  /** chỉ sáng khi đúng đường dẫn (mục "Tổng quan" là tiền tố của các mục con) */
  chinhXac?: boolean;
}

interface NhomMenu {
  ma: string;
  ten: string;
  icon: string;
  muc: MucMenu[];
  vaiTro?: Authority[];
}

/** Khung dùng chung: thanh trên màu xanh + menu trái theo nhóm, chỉ mở nhóm đang dùng. */
/** Vai trò tham gia luồng xử lý văn bản (được trình, giao xử lý, cho ý kiến, xem để biết). */
const THAM_GIA_XU_LY = [Authority.CHUYEN_VIEN, Authority.LANH_DAO, Authority.VAN_THU];

@Component({
  selector: 'jhi-khung',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './khung.html',
  styleUrl: './khung.scss',
  imports: [RouterLink, RouterLinkActive],
})
export default class Khung {
  readonly nhom: NhomMenu[] = [
    {
      ma: 'van-ban-di',
      ten: 'Văn bản đi',
      icon: 'outgoing_mail',
      muc: [
        { ten: 'Soạn văn bản mới', link: '/van-ban-di/soan', vaiTro: QUYEN_SOAN_VAN_BAN },
        { ten: 'Dự thảo của tôi', link: '/van-ban-di/du-thao', dem: t => t.duThao, vaiTro: QUYEN_SOAN_VAN_BAN },
        { ten: 'Đã trình ký', link: '/van-ban-di/da-trinh', vaiTro: QUYEN_SOAN_VAN_BAN },
        // như "VB đi chờ xử lý" của iOffice: chờ tôi ký/duyệt (XLC) và được mời phối hợp (PH) chung một danh sách
        { ten: 'Chờ tôi xử lý', link: '/van-ban-di/cho-toi-xu-ly', dem: t => t.choToiKy + t.choYKienDi, vaiTro: THAM_GIA_XU_LY },
        { ten: 'Chờ cấp số', link: '/van-ban-di/cho-cap-so', dem: t => t.choCapSo, vaiTro: [Authority.VAN_THU] },
        { ten: 'Đã cấp số chờ phát hành', link: '/van-ban-di/cho-phat-hanh', dem: t => t.choPhatHanh, vaiTro: [Authority.VAN_THU] },
        { ten: 'VB đi đã ban hành', link: '/van-ban-di/da-ban-hanh' },
      ],
    },
    {
      ma: 'ky-so',
      ten: 'Ký số điện tử',
      icon: 'verified',
      muc: [
        { ten: 'Ký lô', link: '/ky-so/ky-lo', dem: t => t.choKyLo, vaiTro: [Authority.LANH_DAO] },
        // trang Kiểm tra chữ ký (/ky-so/kiem-tra) không có trên menu iOffice – giữ trang, chỉ ẩn khỏi menu
        { ten: 'Lịch sử ký', link: '/ky-so/lich-su', vaiTro: [Authority.LANH_DAO, Authority.VAN_THU] },
      ],
    },
    {
      ma: 'van-ban-den',
      ten: 'Văn bản đến',
      icon: 'inbox',
      muc: [
        { ten: 'Chờ tiếp nhận (liên thông)', link: '/van-ban-den/cho-tiep-nhan', dem: t => t.choTiepNhan, vaiTro: [Authority.VAN_THU] },
        { ten: 'Chờ tôi xử lý', link: '/van-ban-den/cho-xu-ly', dem: t => t.choXuLyDen + t.choYKienDen, vaiTro: THAM_GIA_XU_LY },
        { ten: 'Đã vào sổ', link: '/van-ban-den/da-vao-so' },
        { ten: 'Bị từ chối', link: '/van-ban-den/tu-choi', vaiTro: [Authority.VAN_THU] },
      ],
    },
    {
      ma: 'quan-tri',
      ten: 'Quản trị',
      icon: 'settings_applications',
      muc: [
        { ten: 'Tổng quan', link: '/quan-tri', chinhXac: true },
        { ten: 'Đơn vị', link: '/quan-tri/don-vi' },
        { ten: 'Chức vụ', link: '/quan-tri/chuc-vu' },
        { ten: 'Cán bộ & tài khoản', link: '/quan-tri/can-bo' },
        { ten: 'Chứng thư số', link: '/quan-tri/chung-thu' },
        { ten: 'Sổ văn bản', link: '/quan-tri/so-van-ban' },
      ],
      vaiTro: [Authority.ADMIN],
    },
  ];

  readonly qt = inject(QuyTrinhService);
  readonly account = inject(AccountService).account;
  readonly duocSoan = computed(() => this.coVaiTro(QUYEN_SOAN_VAN_BAN));
  /** Tài khoản chỉ có vai trò quản trị không nằm trong luồng văn bản: ẩn các mục "chờ tôi", "xem để biết" (luôn rỗng). */
  readonly thamGiaXuLy = computed(() => this.coVaiTro(THAM_GIA_XU_LY));
  readonly nhomHienThi = computed(() =>
    this.nhom
      .filter(n => this.coVaiTro(n.vaiTro))
      .map(n => ({ ...n, muc: n.muc.filter(m => this.coVaiTro(m.vaiTro)) }))
      // nhóm không còn mục nào cho vai trò này thì ẩn hẳn
      .filter(n => n.muc.length > 0),
  );
  readonly moMenuTk = signal(false);
  /** ngăn kéo menu trái trên màn hình nhỏ */
  readonly moMenuTrai = signal(false);
  readonly tuKhoa = signal('');
  readonly moThongBao = signal(false);
  /** Việc đang chờ tôi, theo từng loại (chỉ loại còn việc) – nội dung hộp thông báo ở chuông. */
  readonly viecCho = computed(() => {
    const t = this.qt.thongKe();
    if (!t) {
      return [];
    }
    return [
      { icon: 'draw', ten: 'Văn bản đi chờ tôi ký / duyệt', so: t.choToiKy, link: '/van-ban-di/cho-toi-xu-ly' },
      { icon: 'rate_review', ten: 'Văn bản đi cần cho ý kiến', so: t.choYKienDi, link: '/van-ban-di/cho-toi-xu-ly' },
      { icon: 'move_to_inbox', ten: 'Văn bản đến chờ tiếp nhận', so: t.choTiepNhan, link: '/van-ban-den/cho-tiep-nhan' },
      { icon: 'assignment', ten: 'Văn bản đến chờ tôi xử lý', so: t.choXuLyDen, link: '/van-ban-den/cho-xu-ly' },
      { icon: 'forum', ten: 'Văn bản đến cần cho ý kiến', so: t.choYKienDen, link: '/van-ban-den/cho-xu-ly' },
      { icon: 'visibility', ten: 'Văn bản xem để biết chưa đọc', so: t.xemDeBietChuaDoc, link: '/xem-de-biet' },
      { icon: 'tag', ten: 'Chờ rà soát, cấp số', so: t.choCapSo, link: '/van-ban-di/cho-cap-so' },
      { icon: 'approval', ten: 'Đã cấp số, chờ đóng dấu / phát hành', so: t.choPhatHanh, link: '/van-ban-di/cho-phat-hanh' },
    ].filter(v => v.so > 0);
  });
  readonly soThongBao = computed(() => this.viecCho().reduce((s, v) => s + v.so, 0));
  readonly chuCaiDau = computed(() => {
    const ten = this.qt.toi()?.hoTen ?? this.account()?.login ?? '';
    return ten.trim().split(' ').pop()?.charAt(0).toUpperCase() ?? '';
  });

  private readonly router = inject(Router);
  private readonly loginService = inject(LoginService);
  private readonly url = toSignal(
    this.router.events.pipe(
      filter(e => e instanceof NavigationEnd),
      map(e => (e as NavigationEnd).urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );
  /** Nhóm người dùng tự mở/đóng; mặc định mở nhóm chứa trang hiện tại. */
  private readonly nhomTuyChon = signal<Record<string, boolean>>({});

  readonly nhomDangDung = computed(() => {
    const url = this.url();
    return this.nhomHienThi().find(n => n.muc.some(m => url.startsWith(m.link)))?.ma ?? '';
  });

  constructor() {
    // chuyển trang thì đóng ngăn kéo menu (màn hình nhỏ)
    effect(() => {
      this.url();
      this.moMenuTrai.set(false);
    });
    effect(() => {
      if (this.account()) {
        this.qt.taiThongTinToi();
        this.qt.lamMoiThongKe();
      }
    });
    effect(() => {
      this.url();
      this.nhomTuyChon.set({});
      this.moMenuTk.set(false);
      this.moThongBao.set(false);
    });
  }

  dangMo(ma: string): boolean {
    return this.nhomTuyChon()[ma] ?? this.nhomDangDung() === ma;
  }

  private coVaiTro(vaiTro?: Authority[]): boolean {
    const authorities = this.account()?.authorities ?? [];
    return !vaiTro || vaiTro.some(v => authorities.includes(v));
  }

  doiNhom(ma: string): void {
    const mo = this.dangMo(ma);
    this.nhomTuyChon.update(s => ({ ...s, [ma]: !mo }));
  }

  dem(m: MucMenu): number {
    const t = this.qt.thongKe();
    return t && m.dem ? m.dem(t) : 0;
  }

  demNhom(n: NhomMenu): number {
    return n.muc.filter(m => m.link !== '/ky-so/ky-lo').reduce((s, m) => s + this.dem(m), 0);
  }

  timKiem(e: Event): void {
    e.preventDefault();
    this.router.navigate(['/tim-kiem'], { queryParams: { q: this.tuKhoa().trim() || null } });
  }

  dangXuat(): void {
    this.loginService.logout();
    this.qt.toi.set(null);
    this.router.navigate(['/login']);
  }
}
