@echo off
rem Chay ban prod de mo ra ngoai (link qlvb.dungpt.id.vn): giao dien da nen, tat cong cu phat trien, khoa JWT rieng.
rem Lan dau / sau khi sua code: build bang  mvnw -Pprod -DskipTests package
rem Bi mat (tai khoan CSDL, khoa ky token) doc tu luu-tru\prod.env – thu muc luu-tru khong dua len git.
rem Can bat CSDL truoc (bat-csdl.cmd). Sau do mo link bang mo-tunnel.cmd.
cd /d "%~dp0.."
if not exist "luu-tru\prod.env" (
  echo Thieu luu-tru\prod.env
  exit /b 1
)
for /f "usebackq tokens=1,* delims==" %%a in ("luu-tru\prod.env") do set "%%a=%%b"
java -jar target\qlvb-0.0.1-SNAPSHOT.jar
