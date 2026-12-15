"""
Chạy sau mỗi lần `npx jhipster jdl qlvb.jdl ...` (JHipster ghi đè các tệp này khi sinh lại):
  1. Dịch nhãn các màn quản trị (Đơn vị, Chức vụ, Cán bộ, Chứng thư số, Sổ văn bản) sang tiếng Việt có dấu.
  2. Che mật khẩu tệp khóa ký số (.p12) trên màn Chứng thư số: danh sách / chi tiết hiện ••••••, ô sửa dạng mật khẩu.
Chạy lại nhiều lần không sao (idempotent).   Cách chạy:  python docs/sau-khi-sinh-jdl.py
"""
import json
import pathlib

GOC = pathlib.Path(__file__).resolve().parent.parent
I18N = GOC / 'src/main/webapp/i18n/vi'
ENT = GOC / 'src/main/webapp/app/entities'

THUC_THE = {
    'donVi': ('Đơn vị', 'đơn vị', {'id': 'ID', 'ma': 'Mã', 'ten': 'Tên đơn vị', 'thuTu': 'Thứ tự', 'parent': 'Đơn vị cấp trên'}),
    'chucVu': ('Chức vụ', 'chức vụ', {'id': 'ID', 'ma': 'Mã', 'ten': 'Tên chức vụ', 'capBac': 'Cấp bậc'}),
    'nguoiDung': ('Cán bộ', 'cán bộ', {
        'id': 'ID', 'hoTen': 'Họ và tên', 'soDienThoai': 'Số điện thoại', 'user': 'Tài khoản đăng nhập', 'donVi': 'Đơn vị', 'chucVu': 'Chức vụ'}),
    'chungThuSo': ('Chứng thư số', 'chứng thư số', {
        'id': 'ID', 'soSerial': 'Số serial', 'chuThe': 'Chủ thể', 'toChucCap': 'Tổ chức cấp', 'hieuLucTu': 'Hiệu lực từ',
        'hieuLucDen': 'Hiệu lực đến', 'duongDanTep': 'Tệp khóa (.p12)', 'matKhauTep': 'Mật khẩu tệp khóa', 'trangThai': 'Trạng thái',
        'nguoiDung': 'Cán bộ'}),
    'soVanBan': ('Sổ văn bản', 'sổ văn bản', {'id': 'ID', 'ten': 'Tên sổ', 'loai': 'Loại sổ', 'nam': 'Năm', 'soHienTai': 'Số hiện tại', 'donVi': 'Cơ quan'}),
}

MENU = {
    'donVi': 'Đơn vị', 'chucVu': 'Chức vụ', 'nguoiDung': 'Cán bộ', 'chungThuSo': 'Chứng thư số', 'soVanBan': 'Sổ văn bản',
    'vanBan': 'Văn bản', 'tepVanBan': 'Tệp văn bản', 'nguoiKy': 'Người ký', 'phienBanTep': 'Phiên bản tệp', 'lichSuKy': 'Lịch sử ký',
    'donViNhan': 'Đơn vị nhận', 'luanChuyen': 'Luân chuyển',
}

ENUM = {
    'huongVanBan': ('HuongVanBan', {'DI': 'Văn bản đi', 'DEN': 'Văn bản đến'}),
    'trangThaiChungThu': ('TrangThaiChungThu', {'HOAT_DONG': 'Hoạt động', 'THU_HOI': 'Thu hồi'}),
}


def doc(p):
    return json.loads(p.read_text(encoding='utf-8'))


def ghi(p, d):
    p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def dich():
    for ma, (ten, ten_thuong, truong) in THUC_THE.items():
        p = I18N / f'{ma}.json'
        d = doc(p)
        e = d['qlvbApp'][ma]
        e['home'].update({
            'title': ten,
            'refreshListLabel': 'Tải lại',
            'createLabel': f'Thêm {ten_thuong}',
            'createOrEditLabel': f'Thêm mới / sửa {ten_thuong}',
            'notFound': f'Chưa có {ten_thuong} nào',
        })
        e['created'] = f'Đã thêm {ten_thuong} (ID {{{{ param }}}})'
        e['updated'] = f'Đã cập nhật {ten_thuong} (ID {{{{ param }}}})'
        e['deleted'] = f'Đã xóa {ten_thuong} (ID {{{{ param }}}})'
        e['delete'] = {'question': f'Bạn chắc chắn muốn xóa {ten_thuong} {{{{ id }}}}?'}
        e['detail'] = {'title': ten}
        e.update(truong)
        ghi(p, d)

    p = I18N / 'global.json'
    d = doc(p)
    d['global']['menu']['entities'].update(MENU)
    ghi(p, d)

    for tep, (khoa, nhan) in ENUM.items():
        p = I18N / f'{tep}.json'
        d = doc(p)
        d['qlvbApp'][khoa].update(nhan)
        ghi(p, d)

    p = I18N / 'user-management.json'
    d = doc(p)
    d['userManagement']['home']['refreshListLabel'] = 'Tải lại'
    ghi(p, d)


def che_mat_khau():
    thay = [
        (ENT / 'chung-thu-so/list/chung-thu-so.html',
         '{{ chungThuSo.matKhauTep }}', "{{ chungThuSo.matKhauTep ? '••••••' : '' }}"),
        (ENT / 'chung-thu-so/detail/chung-thu-so-detail.html',
         '{{ chungThuSoRef.matKhauTep }}', "{{ chungThuSoRef.matKhauTep ? '••••••' : '' }}"),
    ]
    for p, cu, moi in thay:
        s = p.read_text(encoding='utf-8')
        if cu in s:
            p.write_text(s.replace(cu, moi), encoding='utf-8')
    # ô nhập mật khẩu tệp khóa: dạng mật khẩu, không gợi ý tự điền
    p = ENT / 'chung-thu-so/update/chung-thu-so-update.html'
    s = p.read_text(encoding='utf-8')
    i = s.find('id="field_matKhauTep"')
    if i >= 0:
        dau = s.rfind('<input', 0, i)
        cuoi = s.find('/>', i)
        the = s[dau:cuoi]
        moi = the.replace('type="text"', 'type="password" autocomplete="new-password"')
        if moi != the:
            s = s[:dau] + moi + s[cuoi:]
            p.write_text(s, encoding='utf-8')


if __name__ == '__main__':
    dich()
    che_mat_khau()
    print('Đã dịch nhãn màn quản trị và che mật khẩu tệp khóa.')
