import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'qlvbApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'don-vi',
    data: { pageTitle: 'qlvbApp.donVi.home.title' },
    loadChildren: () => import('./don-vi/don-vi.routes'),
  },
  {
    path: 'chuc-vu',
    data: { pageTitle: 'qlvbApp.chucVu.home.title' },
    loadChildren: () => import('./chuc-vu/chuc-vu.routes'),
  },
  {
    path: 'nguoi-dung',
    data: { pageTitle: 'qlvbApp.nguoiDung.home.title' },
    loadChildren: () => import('./nguoi-dung/nguoi-dung.routes'),
  },
  {
    path: 'chung-thu-so',
    data: { pageTitle: 'qlvbApp.chungThuSo.home.title' },
    loadChildren: () => import('./chung-thu-so/chung-thu-so.routes'),
  },
  {
    path: 'so-van-ban',
    data: { pageTitle: 'qlvbApp.soVanBan.home.title' },
    loadChildren: () => import('./so-van-ban/so-van-ban.routes'),
  },
  {
    path: 'van-ban',
    data: { pageTitle: 'qlvbApp.vanBan.home.title' },
    loadChildren: () => import('./van-ban/van-ban.routes'),
  },
  {
    path: 'tep-van-ban',
    data: { pageTitle: 'qlvbApp.tepVanBan.home.title' },
    loadChildren: () => import('./tep-van-ban/tep-van-ban.routes'),
  },
  {
    path: 'nguoi-ky',
    data: { pageTitle: 'qlvbApp.nguoiKy.home.title' },
    loadChildren: () => import('./nguoi-ky/nguoi-ky.routes'),
  },
  {
    path: 'phien-ban-tep',
    data: { pageTitle: 'qlvbApp.phienBanTep.home.title' },
    loadChildren: () => import('./phien-ban-tep/phien-ban-tep.routes'),
  },
  {
    path: 'lich-su-ky',
    data: { pageTitle: 'qlvbApp.lichSuKy.home.title' },
    loadChildren: () => import('./lich-su-ky/lich-su-ky.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'userManagement.home.title' },
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'don-vi-nhan',
    data: { pageTitle: 'qlvbApp.donViNhan.home.title' },
    loadChildren: () => import('./don-vi-nhan/don-vi-nhan.routes'),
  },
  {
    path: 'luan-chuyen',
    data: { pageTitle: 'qlvbApp.luanChuyen.home.title' },
    loadChildren: () => import('./luan-chuyen/luan-chuyen.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
