@echo off
rem Mo link https://qlvb.dungpt.id.vn ve app dang chay o cong 8080 (Cloudflare Tunnel "qlvb").
rem Chay sau khi da bat CSDL (bat-csdl.cmd) va app. Bam Ctrl+C de dong link.
rem Dung http2 (TCP) thay QUIC (UDP): mang chap chon thi QUIC hay rot ket noi, trang bao loi 502 cua Cloudflare.
"C:\Program Files (x86)\cloudflared\cloudflared.exe" tunnel run --protocol http2 --url http://localhost:8080 qlvb
