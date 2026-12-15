import { Routes } from '@angular/router';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority, QUYEN_SOAN_VAN_BAN } from 'app/shared/jhipster/constants';

/** Các màn quy trình ký số (đặt trước route CRUD của JHipster). */
const routes: Routes = [
  { path: '', pathMatch: 'full', loadComponent: () => import('./trang-chu/trang-chu'), title: 'Trang chủ' },
  { path: 'xem-de-biet', loadComponent: () => import('./xem-de-biet/xem-de-biet'), title: 'VB xem để biết' },
  // mục "Phối hợp / Xem để biết" cũ: phối hợp nay nằm trong "Chờ tôi xử lý" (như iOffice), giữ đường dẫn cũ cho dấu trang
  { path: 'van-ban-di/phoi-hop', redirectTo: 'van-ban-di/cho-toi-xu-ly' },
  { path: 'van-ban-den/phoi-hop', redirectTo: 'van-ban-den/cho-xu-ly' },
  { path: 'tim-kiem', loadComponent: () => import('./tim-kiem/tim-kiem'), title: 'Tìm kiếm' },
  {
    path: 'van-ban-di/soan',
    loadComponent: () => import('./van-ban-di/soan'),
    title: 'Soạn văn bản',
    canActivate: [UserRouteAccessService],
    data: { authorities: QUYEN_SOAN_VAN_BAN },
  },
  {
    path: 'van-ban-di/soan/:id',
    loadComponent: () => import('./van-ban-di/soan'),
    title: 'Sửa dự thảo',
    canActivate: [UserRouteAccessService],
    data: { authorities: QUYEN_SOAN_VAN_BAN },
  },
  {
    path: 'van-ban-di/:loai',
    loadComponent: () => import('./van-ban-di/danh-sach'),
    title: 'Văn bản đi',
  },
  { path: 'van-ban/:id', loadComponent: () => import('./van-ban/chi-tiet'), title: 'Chi tiết văn bản' },
  {
    path: 'ky-so/ky-lo',
    loadComponent: () => import('./ky-so/ky-lo'),
    title: 'Ký lô',
    canActivate: [UserRouteAccessService],
    data: { authorities: [Authority.LANH_DAO] },
  },
  { path: 'ky-so/kiem-tra', loadComponent: () => import('./ky-so/kiem-tra'), title: 'Kiểm tra chữ ký số' },
  { path: 'ky-so/lich-su', loadComponent: () => import('./ky-so/lich-su'), title: 'Lịch sử ký' },
  {
    path: 'van-ban-den/cho-tiep-nhan',
    loadComponent: () => import('./van-ban-den/danh-sach-den'),
    title: 'Văn bản đến chờ tiếp nhận',
    canActivate: [UserRouteAccessService],
    data: { loai: 'cho-tiep-nhan', authorities: [Authority.VAN_THU] },
  },
  {
    path: 'van-ban-den/vao-so/:id',
    loadComponent: () => import('./van-ban-den/vao-so'),
    title: 'Vào sổ văn bản đến',
    canActivate: [UserRouteAccessService],
    data: { authorities: [Authority.VAN_THU] },
  },
  {
    path: 'van-ban-den/tu-choi',
    loadComponent: () => import('./van-ban-den/danh-sach-den'),
    title: 'Văn bản đến bị từ chối',
    canActivate: [UserRouteAccessService],
    data: { loai: 'tu-choi', authorities: [Authority.VAN_THU] },
  },
  {
    // màn quản trị riêng (không bị JHipster ghi đè khi sinh lại code)
    path: 'quan-tri',
    canActivate: [UserRouteAccessService],
    data: { authorities: [Authority.ADMIN] },
    children: [
      { path: '', pathMatch: 'full', loadComponent: () => import('./quan-tri/tong-quan'), title: 'Quản trị hệ thống' },
      { path: 'don-vi', loadComponent: () => import('./quan-tri/don-vi'), title: 'Đơn vị' },
      { path: 'chuc-vu', loadComponent: () => import('./quan-tri/chuc-vu'), title: 'Chức vụ' },
      { path: 'can-bo', loadComponent: () => import('./quan-tri/can-bo'), title: 'Cán bộ & tài khoản' },
      { path: 'chung-thu', loadComponent: () => import('./quan-tri/chung-thu'), title: 'Chứng thư số' },
      { path: 'so-van-ban', loadComponent: () => import('./quan-tri/so-van-ban'), title: 'Sổ văn bản' },
    ],
  },
  { path: 'van-ban-den/:loai', loadComponent: () => import('./van-ban-den/danh-sach-den'), title: 'Văn bản đến' },
];

export default routes;
