package qlvb.service.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import qlvb.domain.enumeration.DoKhan;
import qlvb.domain.enumeration.DoMat;
import qlvb.domain.enumeration.HanhDongLuanChuyen;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.domain.enumeration.KetQuaKiemTra;
import qlvb.domain.enumeration.KetQuaKy;
import qlvb.domain.enumeration.LoaiKy;
import qlvb.domain.enumeration.TrangThaiKyTep;
import qlvb.domain.enumeration.TrangThaiNhan;
import qlvb.domain.enumeration.TrangThaiVanBan;

/** Dữ liệu trao đổi của các màn hình quy trình ký số (khác với DTO CRUD do JHipster sinh). */
public final class QuyTrinhDTO {

    private QuyTrinhDTO() {}

    public record CanBo(
        Long id,
        String login,
        String hoTen,
        String chucVu,
        Integer capBac,
        Long donViId,
        String donVi,
        Long coQuanId,
        String coQuan,
        String maCoQuan,
        List<String> vaiTro,
        String chungThu,
        String chungThuToChucCap,
        Instant chungThuHetHan,
        /** chứng thư đang dùng nằm ngoài hệ thống (VNPT SmartCA): ký bằng cách tải về – ký trên ứng dụng – tải lên */
        boolean kySmartCa
    ) {}

    public record VanBanTomTat(
        Long id,
        String ma,
        HuongVanBan huong,
        String trichYeu,
        String hinhThuc,
        DoKhan doKhan,
        DoMat doMat,
        String soKyHieu,
        LocalDate ngayVanBan,
        LocalDate hanXuLy,
        Instant ngayTao,
        TrangThaiVanBan trangThai,
        String coQuan,
        String donViSoan,
        String nguoiTao,
        String nguoiKyChinh,
        String chucVuNguoiKyChinh,
        String buocHienTai,
        String buocTiepTheo,
        boolean luotCuaToi,
        /** đến lượt tôi và còn tệp tôi chưa ký */
        boolean conPhaiKy,
        int soTep,
        int soKyNhay,
        int daKy,
        int tongKy,
        /** vai trò của tôi trên văn bản trong danh sách "chờ xử lý": XLC (xử lý chính), PH (phối hợp), XDB (xem để biết) */
        String vaiTro
    ) {}

    public record NguoiKyTep(
        Long id,
        Long nguoiDungId,
        String hoTen,
        String chucVu,
        LoaiKy loaiKy,
        int thuTu,
        boolean daKy,
        Instant thoiGianKy,
        boolean denLuot
    ) {}

    public record PhienBan(int phienBan, String nguoiTao, Instant taoLuc, String maBam, boolean hienTai) {}

    public record Tep(
        Long id,
        String tenTep,
        Long kichThuoc,
        String maBam,
        TrangThaiKyTep trangThaiKy,
        List<NguoiKyTep> nguoiKy,
        List<PhienBan> phienBan,
        LoaiKy luotCuaToi,
        /** giao dịch ký ngoài (SmartCA) tôi đang mở trên tệp này, null nếu không có */
        Long kyNgoaiId,
        Instant kyNgoaiHan
    ) {}

    /** Một lượt ký ngoài hệ thống đang chờ tải lên. */
    public record KyNgoai(Long id, Long tepId, String tenTep, Instant hanLuc, String maBam) {}

    public record LichSu(
        Long id,
        Long vanBanId,
        String trichYeu,
        Long tepId,
        String tenTep,
        String nguoiKy,
        LoaiKy loaiKy,
        Instant thoiGian,
        KetQuaKy ketQua,
        String thongBao,
        String soSerial,
        String maBamTruoc,
        String maBamSau
    ) {}

    public record NoiNhan(
        Long id,
        Long donViId,
        String donVi,
        TrangThaiNhan trangThai,
        Instant ngayGui,
        Instant ngayNhan,
        KetQuaKiemTra ketQuaKiemTra,
        String ghiChu,
        Long vanBanDenId
    ) {}

    public record QuyenThaoTac(
        boolean sua,
        boolean trinh,
        boolean traLai,
        boolean phatHanh,
        boolean khoiPhuc,
        boolean chuyenVanThu,
        boolean capSo,
        boolean dongDau,
        boolean layLai,
        boolean dongDauDen,
        boolean chuyenDen,
        boolean ketThuc,
        boolean choYKien,
        /** văn thư rà soát thể thức (trước khi cấp số) */
        boolean raSoat,
        /** văn bản đến đã kết thúc: người kết thúc hoặc văn thư mở lại */
        boolean xuLyLai
    ) {}

    /** Một lần chuyển văn bản: trình, trả lại, chuyển văn thư, phát hành. */
    public record LuanChuyenDTO(
        Long id,
        HanhDongLuanChuyen hanhDong,
        String nguoiGui,
        String chucVuGui,
        String nguoiNhan,
        String chucVuNhan,
        String yKien,
        Instant thoiGian,
        Instant thoiGianXem,
        Instant thoiGianXuLy
    ) {}

    public record ChiTietVanBan(
        Long id,
        String ma,
        HuongVanBan huong,
        String trichYeu,
        String hinhThuc,
        DoKhan doKhan,
        DoMat doMat,
        String linhVuc,
        LocalDate hanXuLy,
        Instant ngayTao,
        String donViSoan,
        Integer so,
        String soKyHieu,
        LocalDate ngayVanBan,
        TrangThaiVanBan trangThai,
        String lyDoTraLai,
        String coQuanBanHanh,
        LocalDate ngayDen,
        String coQuan,
        String soVanBan,
        String nguoiTao,
        Long vanBanDiId,
        String nguoiXuLy,
        String chucVuNguoiXuLy,
        /** người đã ký chính; văn bản đến lấy theo văn bản đi gốc */
        String nguoiKyChinh,
        String chucVuNguoiKyChinh,
        List<Tep> tep,
        List<NoiNhan> noiNhan,
        List<LichSu> lichSu,
        List<LuanChuyenDTO> luanChuyen,
        QuyenThaoTac quyen
    ) {}

    public record VanBanDen(
        Long donViNhanId,
        Long vanBanDiId,
        Long vanBanDenId,
        String trichYeu,
        String soKyHieu,
        LocalDate ngayVanBan,
        String coQuanBanHanh,
        Instant ngayGui,
        Instant ngayNhan,
        TrangThaiNhan trangThai,
        KetQuaKiemTra ketQuaKiemTra,
        String ghiChu,
        Integer soDen,
        String soVanBan,
        /** XLC (xử lý chính) hoặc PH (phối hợp) trong danh sách "chờ tôi xử lý" */
        String vaiTro
    ) {}

    public record ChuKy(
        int stt,
        String nguoiKy,
        String toChucCap,
        String soSerial,
        Instant thoiDiemKy,
        boolean toanVen,
        boolean phuToanTep,
        boolean conHan,
        boolean tinCay,
        boolean hopLe,
        String loi,
        String chucVu,
        String donVi,
        Instant hieuLucTu,
        Instant hieuLucDen,
        /** chứng thư đã bị thu hồi: do quản trị hệ thống, hoặc CA công cộng báo qua OCSP */
        boolean thuHoi,
        /** chuỗi chứng thư dẫn về CA công cộng (vd VNPT SmartCA), không phải CA thử nghiệm */
        boolean caCongCong,
        /** kết quả hỏi OCSP: TOT, THU_HOI: …, KHONG_CO_DICH_VU, KHONG_RO: …; null khi không hỏi */
        String ocsp,
        /** trang có hình chữ ký (đếm từ 1); null khi chữ ký ẩn */
        Integer trang
    ) {}

    /**
     * Kết quả kiểm tra một tệp PDF. tatCaHopLe chỉ đúng khi mọi chữ ký hợp lệ, chữ ký cuối phủ toàn tệp (không ai nối
     * thêm nội dung sau đó) và – với tệp lưu trong hệ thống – tệp trên máy chủ khớp mã băm đã ghi ở lượt ký/đóng dấu cuối.
     */
    public record KetQuaKiemTraTep(
        String tenTep,
        long kichThuoc,
        String maBam,
        boolean tatCaHopLe,
        List<ChuKy> chuKy,
        /** có nội dung được nối thêm sau chữ ký cuối (không chữ ký nào phủ toàn tệp) */
        boolean noiThemSauChuKy,
        /** tệp trên máy chủ khớp mã băm trong nhật ký; null khi kiểm tra tệp tải lên từ ngoài */
        Boolean khopNhatKy,
        /**
         * Phần nối sau chữ ký cuối do chính hệ thống thêm và đã ghi nhật ký (vd dấu ĐẾN khi vào sổ): mô tả cho người xem;
         * null khi không có phần thêm hoặc phần thêm không truy được nguồn (khi đó vẫn là cảnh báo).
         */
        String phanThemDaGhiNhan
    ) {}

    public record ChoKy(
        Long tepId,
        String tenTep,
        Long vanBanId,
        String trichYeu,
        String nguoiTao,
        LoaiKy loaiKy,
        Instant thoiGianThietLap
    ) {}

    public record ThongKe(long choToiKy, long duThao, long dangTrinh, long choCapSo, long choPhatHanh, long daBanHanh, long choTiepNhan, long choXuLyDen, long daVaoSo, long luotKy, long choYKienDi, long choYKienDen, long choKyLo, long xemDeBietChuaDoc) {}

    /** Một văn bản (đi hoặc đến) gửi tôi để xem để biết / phát hành nội bộ. */
    public record XemDeBiet(Long luanChuyenId, VanBanTomTat vanBan, String nguoiGui, String yKien, Instant thoiGian, Instant thoiGianXem, boolean noiBo) {}

    public record LuaChon(Long id, String ten, String phu) {}

    // ---- Dữ liệu gửi lên ----

    public record SoanVanBan(String trichYeu, String hinhThuc, DoKhan doKhan, LocalDate hanXuLy, DoMat doMat, String linhVuc) {}

    /** Vị trí ký tự động trên trang (đơn vị pt, gốc tọa độ góc dưới trái như PDF) để giao diện vẽ khung xem trước. */
    public record ViTriKyDTO(
        int trang,
        int soTrang,
        float rongTrang,
        float caoTrang,
        float x,
        float y,
        float rong,
        float cao,
        boolean timThay,
        String moTa,
        LoaiKy loaiKy
    ) {}

    /** kyNhay: ô tích "Ký nháy" khi ký (null = theo chức vụ: cấp phó trở lên ký chính, còn lại ký nháy). */
    public record YeuCauKy(Integer trang, Float x, Float y, Boolean kyNhay) {}

    /** Trình / chuyển tiếp / chuyển văn thư: người nhận và ý kiến kèm theo. */
    public record ChuyenXuLy(Long nguoiNhanId, String yKien, List<Long> phoiHopIds, List<Long> xemDeBietIds) {
        public ChuyenXuLy(Long nguoiNhanId, String yKien) {
            this(nguoiNhanId, yKien, null, null);
        }
    }

    public record TraLai(String lyDo) {}

    public record YKien(String yKien) {}

    public record CapSo(Long soVanBanId, String kyHieu) {}

    /** Văn thư ký đóng dấu một tệp: vị trí tự chọn (có thể rỗng) và ô tích "Điền số KH ngày VB". */
    public record YeuCauDongDau(Integer trang, Float x, Float y, Boolean dienSoKyHieu) {}

    /** Phát hành: cơ quan nhận liên thông (null = theo nơi nhận dự kiến) và cán bộ nhận nội bộ. */
    public record PhatHanh(List<Long> donViNhanIds, List<Long> noiBoIds) {
        public PhatHanh(List<Long> donViNhanIds) {
            this(donViNhanIds, null);
        }
    }

    public record TuChoi(String lyDo) {}

    public record TiepNhan(Long soVanBanId) {}

    /** Kết quả rà soát thể thức của văn thư. */
    public record RaSoatTheThuc(Boolean dat, String loiTheThuc, String loiDienTu, String ghiChu) {}

    /** Vào sổ văn bản đến: sổ đến, có đóng dấu đến không, và (tùy chọn) chuyển ngay người xử lý. */
    public record VaoSo(Long soVanBanId, Boolean dongDauDen, ChuyenXuLy chuyen) {}
}
