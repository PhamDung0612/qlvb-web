package qlvb.service.dto;

import java.time.Instant;
import java.util.List;
import qlvb.domain.enumeration.TrangThaiChungThu;

/** Dữ liệu cho các màn quản trị (cán bộ & tài khoản, chứng thư số, tổng quan). */
public final class QuanTriDTO {

    private QuanTriDTO() {}

    public record ChungThuTomTat(Long id, String soSerial, Instant hieuLucDen, TrangThaiChungThu trangThai) {}

    /** Một cán bộ kèm tài khoản đăng nhập, vai trò và chứng thư đang dùng. */
    public record CanBoQuanTri(
        Long id,
        String hoTen,
        String soDienThoai,
        Long donViId,
        String donVi,
        Long coQuanId,
        String coQuan,
        Long chucVuId,
        String chucVu,
        Integer capBac,
        String login,
        String email,
        boolean kichHoat,
        List<String> vaiTro,
        ChungThuTomTat chungThu
    ) {}

    /** Thêm / sửa cán bộ; login + matKhau chỉ dùng khi tạo tài khoản mới. */
    public record LuuCanBo(
        String hoTen,
        String soDienThoai,
        Long donViId,
        Long chucVuId,
        String login,
        String email,
        String matKhau,
        List<String> vaiTro,
        Boolean kichHoat
    ) {}

    public record DatMatKhau(String matKhau) {}

    public record ChungThuQuanTri(
        Long id,
        String soSerial,
        String chuThe,
        String toChucCap,
        Instant hieuLucTu,
        Instant hieuLucDen,
        TrangThaiChungThu trangThai,
        Long nguoiDungId,
        String nguoiDung,
        String chucVu,
        String coQuan,
        boolean laDauCoQuan,
        /** khóa nằm ngoài hệ thống (VNPT SmartCA), không có tệp .p12 trên máy chủ */
        boolean ngoaiHeThong
    ) {}

    /** Cấp chứng thư thử nghiệm: dấu cơ quan (cho văn thư) hoặc cá nhân (lãnh đạo). */
    public record CapChungThu(Long nguoiDungId, Boolean laDauCoQuan) {}

    public record DoiTrangThai(TrangThaiChungThu trangThai) {}

    public record TongQuan(
        long soCoQuan,
        long soPhongBan,
        long soCanBo,
        long soTaiKhoanKhoa,
        long soChungThuHoatDong,
        long soChungThuSapHetHan,
        long soChungThuKhongDung,
        long soLanhDaoChuaCoChungThu,
        long soSoVanBan,
        List<ChungThuQuanTri> canChuY
    ) {}
}
