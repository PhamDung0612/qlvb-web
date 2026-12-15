/**
 * Lớp phủ "Mất kết nối" dựng bằng DOM thuần. Lúc mạng rớt, Angular không tải thêm được mã trang nào – kể cả trang lỗi
 * (bộ định tuyến phải tải các nhánh route lười để so đường dẫn) – nên không đi qua router mà vẽ thẳng lên trang hiện tại.
 * Có mạng lại (máy chủ trả lời) thì tải lại đúng trang người dùng định mở.
 */
let dangHien = false;

export function hienMatKetNoi(trangDich: string): void {
  if (dangHien) {
    return;
  }
  dangHien = true;
  const dich = trangDich.startsWith('/') && !trangDich.startsWith('/error') ? trangDich : '/';

  const nen = document.createElement('div');
  nen.setAttribute('role', 'alertdialog');
  nen.setAttribute('aria-live', 'assertive');
  nen.style.cssText =
    'position:fixed;inset:0;z-index:2000;background:rgba(15,23,42,.45);display:flex;align-items:center;justify-content:center;padding:16px;font-family:inherit';
  // nội dung tĩnh, không chèn dữ liệu người dùng
  nen.innerHTML = `
    <div style="background:#fff;color:#14233b;border-radius:16px;max-width:420px;width:100%;padding:28px;text-align:center;box-shadow:0 12px 40px rgba(0,0,0,.25)">
      <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="#b45309" stroke-width="2" stroke-linecap="round" aria-hidden="true" style="margin-bottom:8px">
        <path d="M2 8.8a15 15 0 0 1 20 0M5 12.5a10 10 0 0 1 14 0M8.5 16a5 5 0 0 1 7 0"/><circle cx="12" cy="19.5" r="1" fill="#b45309"/><path d="M3 3l18 18"/>
      </svg>
      <div style="font-size:20px;font-weight:700;margin-bottom:6px">Mất kết nối tới máy chủ</div>
      <div style="font-size:14px;color:#55657d;margin-bottom:18px">Mạng đang chập chờn nên chưa mở được trang. Có mạng lại hệ thống sẽ tự mở tiếp (thử lại sau <b data-dem>10</b> giây).</div>
      <button type="button" style="background:#1b539e;color:#fff;border:0;border-radius:8px;padding:9px 20px;font-size:14px;font-weight:600;cursor:pointer">Thử lại ngay</button>
    </div>`;
  document.body.appendChild(nen);

  const thuLai = (): void => {
    fetch('/management/health', { cache: 'no-store' })
      .then(r => {
        if (r.ok) {
          location.assign(dich);
        }
      })
      .catch(() => undefined);
  };
  const dem = nen.querySelector('[data-dem]');
  let con = 10;
  setInterval(() => {
    con--;
    if (con <= 0) {
      con = 10;
      thuLai();
    }
    if (dem) {
      dem.textContent = String(con);
    }
  }, 1000);
  window.addEventListener('online', thuLai);
  nen.querySelector('button')?.addEventListener('click', thuLai);
}
