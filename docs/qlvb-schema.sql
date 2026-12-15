-- *********************************************************************
-- Update Database Script
-- *********************************************************************
-- Change Log: config/liquibase/master.xml
-- Ran at: 12/1/26, 2:05 PM
-- Against: PostgreSQL (sinh offline, khong can ket noi CSDL)
-- Liquibase version: 5.0.3
-- *********************************************************************

-- Changeset config/liquibase/changelog/00000000000000_initial_schema.xml::00000000000000::jhipster
CREATE SEQUENCE  IF NOT EXISTS sequence_generator START WITH 1050 INCREMENT BY 50;

-- Changeset config/liquibase/changelog/00000000000000_initial_schema.xml::00000000000001::jhipster
CREATE TABLE jhi_user (id BIGINT NOT NULL, login VARCHAR(50) NOT NULL, password_hash VARCHAR(60), first_name VARCHAR(50), last_name VARCHAR(50), email VARCHAR(191), image_url VARCHAR(256), activated BOOLEAN NOT NULL, lang_key VARCHAR(10), activation_key VARCHAR(20), reset_key VARCHAR(20), created_by VARCHAR(50) NOT NULL, created_date TIMESTAMP WITHOUT TIME ZONE, reset_date TIMESTAMP WITHOUT TIME ZONE, last_modified_by VARCHAR(50), last_modified_date TIMESTAMP WITHOUT TIME ZONE, CONSTRAINT jhi_user_pkey PRIMARY KEY (id), CONSTRAINT ux_user_login UNIQUE (login), CONSTRAINT ux_user_email UNIQUE (email));

CREATE TABLE jhi_authority (name VARCHAR(50) NOT NULL, CONSTRAINT jhi_authority_pkey PRIMARY KEY (name));

CREATE TABLE jhi_user_authority (user_id BIGINT NOT NULL, authority_name VARCHAR(50) NOT NULL);

ALTER TABLE jhi_user_authority ADD PRIMARY KEY (user_id, authority_name);

ALTER TABLE jhi_user_authority ADD CONSTRAINT fk_authority_name FOREIGN KEY (authority_name) REFERENCES jhi_authority (name);

ALTER TABLE jhi_user_authority ADD CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES jhi_user (id);

ALTER TABLE jhi_user ALTER COLUMN  password_hash SET NOT NULL;

ALTER TABLE jhi_user ALTER COLUMN created_date DROP DEFAULT;

-- Changeset config/liquibase/changelog/20231223220556_added_entity_DonVi.xml::20231223220556-1::jhipster
CREATE TABLE don_vi (id BIGINT NOT NULL, ma VARCHAR(50) NOT NULL, ten VARCHAR(255) NOT NULL, thu_tu INTEGER, parent_id BIGINT, CONSTRAINT don_vi_pkey PRIMARY KEY (id), CONSTRAINT ux_don_vi__ma UNIQUE (ma));

COMMENT ON TABLE don_vi IS 'Cây đơn vị: mỗi đơn vị giữ đơn vị cha (parent)';

-- Changeset config/liquibase/changelog/20231223220656_added_entity_ChucVu.xml::20231223220656-1::jhipster
CREATE TABLE chuc_vu (id BIGINT NOT NULL, ma VARCHAR(50) NOT NULL, ten VARCHAR(255) NOT NULL, cap_bac INTEGER NOT NULL, CONSTRAINT chuc_vu_pkey PRIMARY KEY (id), CONSTRAINT ux_chuc_vu__ma UNIQUE (ma));

COMMENT ON TABLE chuc_vu IS 'Chức vụ, capBac nhỏ = cấp cao hơn (giám đốc = 1)';

-- Changeset config/liquibase/changelog/20231223220756_added_entity_NguoiDung.xml::20231223220756-1::jhipster
CREATE TABLE nguoi_dung (id BIGINT NOT NULL, ho_ten VARCHAR(255) NOT NULL, so_dien_thoai VARCHAR(20), user_id BIGINT, don_vi_id BIGINT, chuc_vu_id BIGINT, CONSTRAINT nguoi_dung_pkey PRIMARY KEY (id), CONSTRAINT ux_nguoi_dung__user_id UNIQUE (user_id));

COMMENT ON TABLE nguoi_dung IS 'Hồ sơ cán bộ, gắn 1-1 với tài khoản đăng nhập (User của JHipster)';

-- Changeset config/liquibase/changelog/20231223220856_added_entity_ChungThuSo.xml::20231223220856-1::jhipster
CREATE TABLE chung_thu_so (id BIGINT NOT NULL, so_serial VARCHAR(100) NOT NULL, chu_the VARCHAR(500), to_chuc_cap VARCHAR(500), hieu_luc_tu TIMESTAMP WITHOUT TIME ZONE, hieu_luc_den TIMESTAMP WITHOUT TIME ZONE, duong_dan_tep VARCHAR(500), mat_khau_tep VARCHAR(500), trang_thai VARCHAR(255) NOT NULL, nguoi_dung_id BIGINT NOT NULL, CONSTRAINT chung_thu_so_pkey PRIMARY KEY (id), CONSTRAINT ux_chung_thu_so__so_serial UNIQUE (so_serial));

COMMENT ON TABLE chung_thu_so IS 'Chứng thư số của người ký; tệp .p12 nằm trên máy chủ, không trả ra API';

ALTER TABLE chung_thu_so ALTER COLUMN hieu_luc_tu DROP DEFAULT;

ALTER TABLE chung_thu_so ALTER COLUMN hieu_luc_den DROP DEFAULT;

-- Changeset config/liquibase/changelog/20231223220956_added_entity_SoVanBan.xml::20231223220956-1::jhipster
CREATE TABLE so_van_ban (id BIGINT NOT NULL, ten VARCHAR(255) NOT NULL, loai VARCHAR(255) NOT NULL, nam INTEGER NOT NULL, so_hien_tai INTEGER NOT NULL, don_vi_id BIGINT NOT NULL, CONSTRAINT so_van_ban_pkey PRIMARY KEY (id));

COMMENT ON TABLE so_van_ban IS 'Sổ văn bản đi/đến theo đơn vị và năm; soHienTai tăng khi cấp số (khóa dòng)';

-- Changeset config/liquibase/changelog/20231223221056_added_entity_VanBan.xml::20231223221056-1::jhipster
CREATE TABLE van_ban (id BIGINT NOT NULL, huong VARCHAR(255) NOT NULL, trich_yeu VARCHAR(1000) NOT NULL, so INTEGER, so_ky_hieu VARCHAR(100), ngay_van_ban date, trang_thai VARCHAR(255) NOT NULL, ly_do_tra_lai VARCHAR(1000), co_quan_ban_hanh VARCHAR(255), ngay_den date, don_vi_id BIGINT NOT NULL, so_van_ban_id BIGINT, nguoi_tao_id BIGINT, CONSTRAINT van_ban_pkey PRIMARY KEY (id));

COMMENT ON TABLE van_ban IS 'Văn bản đi và đến dùng chung một bảng, phân biệt bằng huong; so = số đi hoặc số đến';

-- Changeset config/liquibase/changelog/20231223221156_added_entity_TepVanBan.xml::20231223221156-1::jhipster
CREATE TABLE tep_van_ban (id BIGINT NOT NULL, ten_tep VARCHAR(255) NOT NULL, duong_dan VARCHAR(500) NOT NULL, kich_thuoc BIGINT, ma_bam VARCHAR(64), trang_thai_ky VARCHAR(255) NOT NULL, van_ban_id BIGINT NOT NULL, CONSTRAINT tep_van_ban_pkey PRIMARY KEY (id));

COMMENT ON TABLE tep_van_ban IS 'Tệp PDF của văn bản';

-- Changeset config/liquibase/changelog/20231223221256_added_entity_NguoiKy.xml::20231223221256-1::jhipster
CREATE TABLE nguoi_ky (id BIGINT NOT NULL, loai_ky VARCHAR(255) NOT NULL, thu_tu INTEGER NOT NULL, da_ky BOOLEAN NOT NULL, thoi_gian_thiet_lap TIMESTAMP WITHOUT TIME ZONE, thoi_gian_ky TIMESTAMP WITHOUT TIME ZONE, tep_van_ban_id BIGINT NOT NULL, nguoi_dung_id BIGINT NOT NULL, CONSTRAINT nguoi_ky_pkey PRIMARY KEY (id));

COMMENT ON TABLE nguoi_ky IS 'Thiết lập người ký cho từng tệp, ký theo thuTu';

ALTER TABLE nguoi_ky ALTER COLUMN thoi_gian_thiet_lap DROP DEFAULT;

ALTER TABLE nguoi_ky ALTER COLUMN thoi_gian_ky DROP DEFAULT;

-- Changeset config/liquibase/changelog/20231223221356_added_entity_PhienBanTep.xml::20231223221356-1::jhipster
CREATE TABLE phien_ban_tep (id BIGINT NOT NULL, phien_ban INTEGER NOT NULL, duong_dan VARCHAR(500) NOT NULL, ma_bam VARCHAR(64), tao_luc TIMESTAMP WITHOUT TIME ZONE, tep_van_ban_id BIGINT NOT NULL, nguoi_tao_id BIGINT, CONSTRAINT phien_ban_tep_pkey PRIMARY KEY (id));

COMMENT ON TABLE phien_ban_tep IS 'Phiên bản tệp lưu lại trước mỗi lần ký';

ALTER TABLE phien_ban_tep ALTER COLUMN tao_luc DROP DEFAULT;

-- Changeset config/liquibase/changelog/20231223221456_added_entity_LichSuKy.xml::20231223221456-1::jhipster
CREATE TABLE lich_su_ky (id BIGINT NOT NULL, loai_ky VARCHAR(255), thoi_gian TIMESTAMP WITHOUT TIME ZONE NOT NULL, ma_bam_truoc VARCHAR(64), ma_bam_sau VARCHAR(64), ket_qua VARCHAR(255) NOT NULL, thong_bao VARCHAR(1000), tep_van_ban_id BIGINT NOT NULL, nguoi_dung_id BIGINT NOT NULL, chung_thu_so_id BIGINT, CONSTRAINT lich_su_ky_pkey PRIMARY KEY (id));

COMMENT ON TABLE lich_su_ky IS 'Lịch sử các lần ký, cả thành công và thất bại';

ALTER TABLE lich_su_ky ALTER COLUMN thoi_gian DROP DEFAULT;

-- Changeset config/liquibase/changelog/20261201065403_added_entity_DonViNhan.xml::20261201065403-1::jhipster
CREATE TABLE don_vi_nhan (id BIGINT NOT NULL, trang_thai VARCHAR(255) NOT NULL, ngay_gui TIMESTAMP WITHOUT TIME ZONE, ngay_nhan TIMESTAMP WITHOUT TIME ZONE, ket_qua_kiem_tra VARCHAR(255) NOT NULL, ghi_chu VARCHAR(1000), van_ban_di_id BIGINT NOT NULL, don_vi_id BIGINT NOT NULL, van_ban_den_id BIGINT, CONSTRAINT don_vi_nhan_pkey PRIMARY KEY (id));

COMMENT ON TABLE don_vi_nhan IS 'Liên thông nội bộ: văn bản đi gửi tới đơn vị nhận; khi tiếp nhận sinh văn bản đến và kiểm tra chữ ký';

ALTER TABLE don_vi_nhan ALTER COLUMN ngay_gui DROP DEFAULT;

ALTER TABLE don_vi_nhan ALTER COLUMN ngay_nhan DROP DEFAULT;

-- Changeset config/liquibase/changelog/20231223220556_added_entity_constraints_DonVi.xml::20231223220556-2::jhipster
ALTER TABLE don_vi ADD CONSTRAINT fk_don_vi__parent_id FOREIGN KEY (parent_id) REFERENCES don_vi (id);

-- Changeset config/liquibase/changelog/20231223220756_added_entity_constraints_NguoiDung.xml::20231223220756-2::jhipster
ALTER TABLE nguoi_dung ADD CONSTRAINT fk_nguoi_dung__user_id FOREIGN KEY (user_id) REFERENCES jhi_user (id);

ALTER TABLE nguoi_dung ADD CONSTRAINT fk_nguoi_dung__don_vi_id FOREIGN KEY (don_vi_id) REFERENCES don_vi (id);

ALTER TABLE nguoi_dung ADD CONSTRAINT fk_nguoi_dung__chuc_vu_id FOREIGN KEY (chuc_vu_id) REFERENCES chuc_vu (id);

-- Changeset config/liquibase/changelog/20231223220856_added_entity_constraints_ChungThuSo.xml::20231223220856-2::jhipster
ALTER TABLE chung_thu_so ADD CONSTRAINT fk_chung_thu_so__nguoi_dung_id FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung (id);

-- Changeset config/liquibase/changelog/20231223220956_added_entity_constraints_SoVanBan.xml::20231223220956-2::jhipster
ALTER TABLE so_van_ban ADD CONSTRAINT fk_so_van_ban__don_vi_id FOREIGN KEY (don_vi_id) REFERENCES don_vi (id);

-- Changeset config/liquibase/changelog/20231223221056_added_entity_constraints_VanBan.xml::20231223221056-2::jhipster
ALTER TABLE van_ban ADD CONSTRAINT fk_van_ban__don_vi_id FOREIGN KEY (don_vi_id) REFERENCES don_vi (id);

ALTER TABLE van_ban ADD CONSTRAINT fk_van_ban__so_van_ban_id FOREIGN KEY (so_van_ban_id) REFERENCES so_van_ban (id);

ALTER TABLE van_ban ADD CONSTRAINT fk_van_ban__nguoi_tao_id FOREIGN KEY (nguoi_tao_id) REFERENCES nguoi_dung (id);

-- Changeset config/liquibase/changelog/20231223221156_added_entity_constraints_TepVanBan.xml::20231223221156-2::jhipster
ALTER TABLE tep_van_ban ADD CONSTRAINT fk_tep_van_ban__van_ban_id FOREIGN KEY (van_ban_id) REFERENCES van_ban (id);

-- Changeset config/liquibase/changelog/20231223221256_added_entity_constraints_NguoiKy.xml::20231223221256-2::jhipster
ALTER TABLE nguoi_ky ADD CONSTRAINT fk_nguoi_ky__tep_van_ban_id FOREIGN KEY (tep_van_ban_id) REFERENCES tep_van_ban (id);

ALTER TABLE nguoi_ky ADD CONSTRAINT fk_nguoi_ky__nguoi_dung_id FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung (id);

-- Changeset config/liquibase/changelog/20231223221356_added_entity_constraints_PhienBanTep.xml::20231223221356-2::jhipster
ALTER TABLE phien_ban_tep ADD CONSTRAINT fk_phien_ban_tep__tep_van_ban_id FOREIGN KEY (tep_van_ban_id) REFERENCES tep_van_ban (id);

ALTER TABLE phien_ban_tep ADD CONSTRAINT fk_phien_ban_tep__nguoi_tao_id FOREIGN KEY (nguoi_tao_id) REFERENCES nguoi_dung (id);

-- Changeset config/liquibase/changelog/20231223221456_added_entity_constraints_LichSuKy.xml::20231223221456-2::jhipster
ALTER TABLE lich_su_ky ADD CONSTRAINT fk_lich_su_ky__tep_van_ban_id FOREIGN KEY (tep_van_ban_id) REFERENCES tep_van_ban (id);

ALTER TABLE lich_su_ky ADD CONSTRAINT fk_lich_su_ky__nguoi_dung_id FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung (id);

ALTER TABLE lich_su_ky ADD CONSTRAINT fk_lich_su_ky__chung_thu_so_id FOREIGN KEY (chung_thu_so_id) REFERENCES chung_thu_so (id);

-- Changeset config/liquibase/changelog/20261201065403_added_entity_constraints_DonViNhan.xml::20261201065403-2::jhipster
ALTER TABLE don_vi_nhan ADD CONSTRAINT fk_don_vi_nhan__van_ban_di_id FOREIGN KEY (van_ban_di_id) REFERENCES van_ban (id);

ALTER TABLE don_vi_nhan ADD CONSTRAINT fk_don_vi_nhan__don_vi_id FOREIGN KEY (don_vi_id) REFERENCES don_vi (id);

ALTER TABLE don_vi_nhan ADD CONSTRAINT fk_don_vi_nhan__van_ban_den_id FOREIGN KEY (van_ban_den_id) REFERENCES van_ban (id);

