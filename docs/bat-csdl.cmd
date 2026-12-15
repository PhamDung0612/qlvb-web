@echo off
rem Bat PostgreSQL rieng cua qlvb (cum du lieu C:\Users\PC\pgdata-qlvb, cong 5432)
rem Khong chay cung luc voi service postgresql-x64-17 vi trung cong 5432
"C:\Program Files\PostgreSQL\17\bin\pg_ctl.exe" -D "C:\Users\PC\pgdata-qlvb" -l "C:\Users\PC\pgdata-qlvb\server.log" -w start
