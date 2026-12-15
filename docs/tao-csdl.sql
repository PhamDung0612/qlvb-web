-- Tạo tài khoản và CSDL cho môi trường dev (chạy 1 lần bằng tài khoản postgres,
-- ví dụ trong pgAdmin/DBeaver hoặc: psql -U postgres -f docs/tao-csdl.sql)
-- Mật khẩu ở đây khớp với src/main/resources/config/application-dev.yml

CREATE ROLE qlvb LOGIN PASSWORD 'qlvb';
CREATE DATABASE qlvb OWNER qlvb ENCODING 'UTF8';
