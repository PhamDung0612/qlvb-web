export const MESSAGE_ALERT_HEADER_NAME = 'x-qlvbapp-alert';
export const MESSAGE_ERROR_HEADER_NAME = 'x-qlvbapp-error';
export const MESSAGE_PARAM_HEADER_NAME = 'x-qlvbapp-params';

export const AUTHENTICATION_TOKEN_KEY = 'jhi-authenticationToken';

export enum Authority {
  ADMIN = 'ROLE_ADMIN',
  USER = 'ROLE_USER',
  CHUYEN_VIEN = 'ROLE_CHUYEN_VIEN',
  LANH_DAO = 'ROLE_LANH_DAO',
  VAN_THU = 'ROLE_VAN_THU',
}

export const QUYEN_SOAN_VAN_BAN = [Authority.CHUYEN_VIEN, Authority.LANH_DAO];
