package qlvb.service.dulieumau;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.config.ApplicationProperties;
import qlvb.domain.*;
import qlvb.domain.enumeration.*;
import qlvb.kyso.CaThuNghiem;
import qlvb.kyso.KhoaKy;
import qlvb.repository.*;
import qlvb.security.AuthoritiesConstants;
import qlvb.service.LuuTruTepService;
import qlvb.service.QuyTrinhVanBanService;
import qlvb.service.dto.QuyTrinhDTO.CapSo;
import qlvb.service.dto.QuyTrinhDTO.ChuyenXuLy;
import qlvb.service.dto.QuyTrinhDTO.YeuCauDongDau;
import qlvb.service.dto.QuyTrinhDTO.PhatHanh;
import qlvb.service.dto.QuyTrinhDTO.RaSoatTheThuc;
import qlvb.service.dto.QuyTrinhDTO.TiepNhan;

/**
 * Dữ liệu mẫu cho bản demo (chỉ chạy khi {@code application.ky-so.tao-du-lieu-mau=true} và bảng đơn vị còn trống).
 * Toàn bộ tên cơ quan, cán bộ là giả định. Văn bản mẫu được đưa qua đúng các bước của quy trình
 * (ký thật bằng chứng thư thử nghiệm) để có đủ các trạng thái trên giao diện.
 */
@Service
public class DuLieuMauService {

    private static final Logger LOG = LoggerFactory.getLogger(DuLieuMauService.class);
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final ApplicationProperties properties;
    private final DonViRepository donViRepository;
    private final ChucVuRepository chucVuRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ChungThuSoRepository chungThuSoRepository;
    private final SoVanBanRepository soVanBanRepository;
    private final VanBanRepository vanBanRepository;
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final LuuTruTepService luuTru;
    private final QuyTrinhVanBanService quyTrinh;

    private final Map<String, DonVi> donVi = new LinkedHashMap<>();
    private final Map<String, ChucVu> chucVu = new LinkedHashMap<>();
    private final Map<String, NguoiDung> canBo = new LinkedHashMap<>();
    private final Map<String, SoVanBan> so = new LinkedHashMap<>();
    private int soVanBanMau = 0;

    public DuLieuMauService(
        ApplicationProperties properties,
        DonViRepository donViRepository,
        ChucVuRepository chucVuRepository,
        NguoiDungRepository nguoiDungRepository,
        ChungThuSoRepository chungThuSoRepository,
        SoVanBanRepository soVanBanRepository,
        VanBanRepository vanBanRepository,
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder,
        LuuTruTepService luuTru,
        QuyTrinhVanBanService quyTrinh
    ) {
        this.properties = properties;
        this.donViRepository = donViRepository;
        this.chucVuRepository = chucVuRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.chungThuSoRepository = chungThuSoRepository;
        this.soVanBanRepository = soVanBanRepository;
        this.vanBanRepository = vanBanRepository;
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.luuTru = luuTru;
        this.quyTrinh = quyTrinh;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void taoNeuChuaCo() throws Exception {
        if (!properties.getKySo().isTaoDuLieuMau()) {
            return;
        }
        if (donViRepository.count() > 0) {
            boSungTaiKhoanThieu();
            return;
        }
        LOG.info("Tạo dữ liệu mẫu cho bản demo ký số...");
        taoDonViChucVu();
        String matKhau = taoTaiKhoan();
        taoChungThu();
        taoSoVanBan();
        taoVanBan();
        Path ghiChu = luuTru.thuMucGoc().resolve("TAI-KHOAN-DEMO.txt");
        Files.writeString(
            ghiChu,
            "Tài khoản demo (mật khẩu chung): " + matKhau + System.lineSeparator() +
            canBo
                .entrySet()
                .stream()
                // admin là tài khoản có sẵn của JHipster, giữ mật khẩu riêng, không dùng mật khẩu chung
                .map(e -> e.getKey() + " - " + e.getValue().getHoTen() + ("admin".equals(e.getKey()) ? " (mật khẩu riêng, không theo mật khẩu chung)" : ""))
                .collect(Collectors.joining(System.lineSeparator()))
        );
        LOG.info("Đã tạo dữ liệu mẫu; danh sách tài khoản ở {}", ghiChu);
    }

    private void taoDonViChucVu() {
        dv("STTTT", "Sở Thông tin và Truyền thông tỉnh An Bình", 1, null);
        dv("VP", "Văn phòng Sở", 1, "STTTT");
        dv("KHTC", "Phòng Kế hoạch – Tài chính", 2, "STTTT");
        dv("CNTT", "Phòng Công nghệ thông tin", 3, "STTTT");
        dv("SNV", "Sở Nội vụ tỉnh An Bình", 2, null);
        dv("VPSNV", "Văn phòng Sở Nội vụ", 1, "SNV");
        dv("STC", "Sở Tài chính tỉnh An Bình", 3, null);
        dv("VPSTC", "Văn phòng Sở Tài chính", 1, "STC");

        cv("GD", "Giám đốc", 1);
        cv("PGD", "Phó Giám đốc", 2);
        cv("TP", "Trưởng phòng", 3);
        cv("CV", "Chuyên viên", 5);
        cv("VT", "Văn thư", 6);
    }

    private void dv(String ma, String ten, int thuTu, String cha) {
        DonVi d = new DonVi().ma(ma).ten(ten).thuTu(thuTu).parent(cha == null ? null : donVi.get(cha));
        donVi.put(ma, donViRepository.save(d));
    }

    private void cv(String ma, String ten, int capBac) {
        chucVu.put(ma, chucVuRepository.save(new ChucVu().ma(ma).ten(ten).capBac(capBac)));
    }

    /** Tạo tài khoản đăng nhập + hồ sơ cán bộ; trả về mật khẩu chung (ghi ra tệp, không in ra log). */
    private String taoTaiKhoan() {
        String matKhau = "Demo@" + (1000 + NGAU_NHIEN.nextInt(9000));
        String maHoa = passwordEncoder.encode(matKhau);
        tk("chuyenvien", "Nguyễn Văn An", "CNTT", "CV", maHoa, AuthoritiesConstants.CHUYEN_VIEN);
        tk("truongphong", "Trần Thị Bình", "CNTT", "TP", maHoa, AuthoritiesConstants.LANH_DAO);
        tk("phogiamdoc", "Đặng Quốc Huy", "STTTT", "PGD", maHoa, AuthoritiesConstants.LANH_DAO);
        tk("giamdoc", "Lê Minh Cường", "STTTT", "GD", maHoa, AuthoritiesConstants.LANH_DAO);
        tk("vanthu", "Đỗ Thu Hà", "VP", "VT", maHoa, AuthoritiesConstants.VAN_THU);
        tk("chuyenviennv", "Vũ Thị Hoa", "VPSNV", "CV", maHoa, AuthoritiesConstants.CHUYEN_VIEN);
        tk("giamdocnv", "Ngô Thị Mai", "SNV", "GD", maHoa, AuthoritiesConstants.LANH_DAO);
        tk("phogiamdocnv", "Trịnh Văn Long", "SNV", "PGD", maHoa, AuthoritiesConstants.LANH_DAO);
        tk("vanthunv", "Hoàng Văn Nam", "VPSNV", "VT", maHoa, AuthoritiesConstants.VAN_THU);
        tk("chuyenvientc", "Lý Văn Khoa", "VPSTC", "CV", maHoa, AuthoritiesConstants.CHUYEN_VIEN);
        tk("giamdoctc", "Phan Văn Tài", "STC", "GD", maHoa, AuthoritiesConstants.LANH_DAO);
        tk("vanthutc", "Bùi Thị Lan", "VPSTC", "VT", maHoa, AuthoritiesConstants.VAN_THU);
        userRepository
            .findOneByLogin("admin")
            .ifPresent(admin -> canBo.put("admin", nguoiDungRepository.save(new NguoiDung().hoTen("Quản trị hệ thống").user(admin).donVi(donVi.get("VP")))));
        return matKhau;
    }

    /**
     * Dữ liệu cũ (tạo trước khi có tài khoản Phó Giám đốc Sở Nội vụ): bổ sung tài khoản này để văn bản đến ở Sở Nội vụ
     * có lãnh đạo khác để chuyển. Dùng chung mật khẩu với tài khoản giamdocnv; không cấp chứng thư (chỉ xử lý văn bản đến).
     */
    private void boSungTaiKhoanThieu() throws IOException {
        if (userRepository.findOneByLogin("phogiamdocnv").isPresent()) {
            return;
        }
        Optional<User> mau = userRepository.findOneByLogin("giamdocnv");
        Optional<DonVi> snv = donViRepository.findAll().stream().filter(d -> "SNV".equals(d.getMa())).findFirst();
        Optional<ChucVu> pgd = chucVuRepository.findAll().stream().filter(c -> "PGD".equals(c.getMa())).findFirst();
        if (mau.isEmpty() || snv.isEmpty() || pgd.isEmpty()) {
            return;
        }
        donVi.put("SNV", snv.get());
        chucVu.put("PGD", pgd.get());
        tk("phogiamdocnv", "Trịnh Văn Long", "SNV", "PGD", mau.get().getPassword(), AuthoritiesConstants.LANH_DAO);
        Path ghiChu = luuTru.thuMucGoc().resolve("TAI-KHOAN-DEMO.txt");
        if (Files.exists(ghiChu)) {
            Files.writeString(ghiChu, System.lineSeparator() + "phogiamdocnv - Trịnh Văn Long", java.nio.file.StandardOpenOption.APPEND);
        }
        LOG.info("Đã bổ sung tài khoản phogiamdocnv (Phó Giám đốc Sở Nội vụ)");
    }

    private void tk(String login, String hoTen, String maDonVi, String maChucVu, String matKhauMaHoa, String vaiTro) {
        User u = new User();
        u.setLogin(login);
        u.setPassword(matKhauMaHoa);
        int cach = hoTen.lastIndexOf(' ');
        u.setLastName(hoTen.substring(0, cach));
        u.setFirstName(hoTen.substring(cach + 1));
        u.setEmail(login + "@qlvb.demo");
        u.setActivated(true);
        u.setLangKey("vi");
        u.setAuthorities(
            Set.of(AuthoritiesConstants.USER, vaiTro).stream().map(a -> authorityRepository.findById(a).orElseThrow()).collect(Collectors.toSet())
        );
        userRepository.save(u);
        canBo.put(login, nguoiDungRepository.save(new NguoiDung().hoTen(hoTen).user(u).donVi(donVi.get(maDonVi)).chucVu(chucVu.get(maChucVu))));
    }

    /** CA thử nghiệm + chứng thư cá nhân cho lãnh đạo và chứng thư tổ chức (dấu cơ quan) cho văn thư. */
    private void taoChungThu() throws IOException, GeneralSecurityException {
        Path thuMuc = luuTru.thuMucGoc().resolve("chung-thu");
        CaThuNghiem ca = CaThuNghiem.taoMoi("CA thử nghiệm QLVB");
        ca.luuChungThuCa(thuMuc.resolve("ca.crt"));
        // lưu mật khẩu khóa CA để màn quản trị cấp thêm chứng thư thử nghiệm về sau
        String matKhauCa = matKhauNgauNhien();
        ca.luuP12(thuMuc.resolve("ca.p12"), matKhauCa.toCharArray());
        Files.writeString(thuMuc.resolve("ca.matkhau"), matKhauCa, java.nio.charset.StandardCharsets.UTF_8);
        for (Map.Entry<String, NguoiDung> e : canBo.entrySet()) {
            NguoiDung nd = e.getValue();
            if (nd.getChucVu() == null || "CV".equals(nd.getChucVu().getMa())) {
                continue;
            }
            DonVi cq = QuyTrinhVanBanService.coQuan(nd.getDonVi());
            KhoaKy khoa = "VT".equals(nd.getChucVu().getMa())
                ? ca.capChungThu(cq.getTen(), null, null, cq.getTen())
                : ca.capChungThu(nd.getHoTen(), nd.getChucVu().getTen(), nd.getDonVi().getTen(), cq.getTen());
            String matKhau = matKhauNgauNhien();
            String duongDan = "chung-thu/" + e.getKey() + ".p12";
            CaThuNghiem.luuP12(khoa, luuTru.giaiDuongDan(duongDan), matKhau.toCharArray());
            chungThuSoRepository.save(
                new ChungThuSo()
                    .soSerial(khoa.chungThu().getSerialNumber().toString(16).toUpperCase())
                    .chuThe(khoa.chungThu().getSubjectX500Principal().getName())
                    .toChucCap(khoa.chungThu().getIssuerX500Principal().getName())
                    .hieuLucTu(khoa.chungThu().getNotBefore().toInstant())
                    .hieuLucDen(khoa.chungThu().getNotAfter().toInstant())
                    .duongDanTep(duongDan)
                    .matKhauTep(matKhau)
                    .trangThai(TrangThaiChungThu.HOAT_DONG)
                    .nguoiDung(nd)
            );
        }
    }

    private static String matKhauNgauNhien() {
        byte[] b = new byte[12];
        NGAU_NHIEN.nextBytes(b);
        return HexFormat.of().formatHex(b);
    }

    private void taoSoVanBan() {
        int nam = java.time.LocalDate.now(QuyTrinhVanBanService.MUI_GIO).getYear();
        int[] soDaCo = { 41, 17, 23 };
        String[] coQuan = { "STTTT", "SNV", "STC" };
        for (int i = 0; i < coQuan.length; i++) {
            DonVi cq = donVi.get(coQuan[i]);
            so.put(coQuan[i] + "_DI", soVanBanRepository.save(new SoVanBan().ten("Sổ văn bản đi năm " + nam).loai(HuongVanBan.DI).nam(nam).soHienTai(soDaCo[i]).donVi(cq)));
            so.put(coQuan[i] + "_DEN", soVanBanRepository.save(new SoVanBan().ten("Sổ văn bản đến năm " + nam).loai(HuongVanBan.DEN).nam(nam).soHienTai(soDaCo[i] * 3).donVi(cq)));
        }
    }

    /**
     * Văn bản mẫu được đưa qua đúng các bước chuyển xử lý (trình → ký nháy → trình tiếp → ký chính → chuyển văn thư
     * → phát hành → tiếp nhận) bằng chính các hàm nghiệp vụ, nên nhật ký luân chuyển và chữ ký đều là thật.
     */
    private void taoVanBan() throws IOException {
        NguoiDung cv = canBo.get("chuyenvien");
        NguoiDung tp = canBo.get("truongphong");
        NguoiDung pgd = canBo.get("phogiamdoc");
        NguoiDung gd = canBo.get("giamdoc");
        NguoiDung vt = canBo.get("vanthu");

        // 1. Đã ban hành, gửi Sở Nội vụ (đã vào sổ) và Sở Tài chính (chờ tiếp nhận)
        VanBan v1 = vanBan("Kế hoạch tổ chức tập huấn an toàn thông tin cho cán bộ, công chức năm 2026", cv, gd);
        trinh(v1, cv, tp, "Kính trình Trưởng phòng xem xét");
        ky(v1, tp);
        trinh(v1, tp, gd, "Phòng đã rà soát nội dung, kính trình Giám đốc ký ban hành");
        ky(v1, gd);
        quyTrinh.chuyenVanThu(v1, gd, new ChuyenXuLy(vt.getId(), "Đề nghị Văn phòng phát hành"));
        vanThuPhatHanh(v1, so.get("STTTT_DI"), "KH-STTTT", List.of(donVi.get("SNV").getId(), donVi.get("STC").getId()), vt);
        var denSnv = quyTrinh.tiepNhan(timNoiNhan(v1, "SNV").getId(), new TiepNhan(so.get("SNV_DEN").getId()), canBo.get("vanthunv"));
        VanBan vbDenSnv = vanBanRepository.findById(denSnv.vanBanDenId()).orElseThrow();
        quyTrinh.dongDauDen(quyTrinh.tepCua(vbDenSnv).get(0).getId(), null, canBo.get("vanthunv"));
        quyTrinh.chuyenXuLyDen(vbDenSnv, canBo.get("vanthunv"), new ChuyenXuLy(canBo.get("giamdocnv").getId(), "Kính trình Giám đốc chỉ đạo cử cán bộ tham dự"));

        // 2. Phó Giám đốc đã ký chính và chuyển văn thư: chờ cấp số, đóng dấu
        VanBan v2 = vanBan("Thông báo lịch bảo trì hệ thống thư điện tử công vụ tháng 12 năm 2026", cv, pgd);
        quyTrinh.datDuKienNhan(v2, List.of(donVi.get("SNV").getId(), donVi.get("STC").getId()));
        trinh(v2, cv, tp, null);
        ky(v2, tp);
        trinh(v2, tp, pgd, "Kính trình Phó Giám đốc phụ trách");
        ky(v2, pgd);
        quyTrinh.chuyenVanThu(v2, pgd, new ChuyenXuLy(vt.getId(), null));

        // 3. Trưởng phòng đã ký nháy và trình tiếp: chờ Giám đốc ký chính
        VanBan v3 = vanBan("Báo cáo kết quả vận hành hệ thống quản lý văn bản và điều hành quý IV năm 2026", cv, gd);
        quyTrinh.datDuKienNhan(v3, List.of(donVi.get("SNV").getId()));
        trinh(v3, cv, tp, "Kính trình Trưởng phòng");
        ky(v3, tp);
        trinh(v3, tp, gd, "Đã ký nháy, kính trình Giám đốc");

        // 4. Vừa trình: chờ Trưởng phòng duyệt, ký nháy
        VanBan v4 = vanBan("Kế hoạch triển khai chuyển đổi số tại Sở Thông tin và Truyền thông năm 2027", cv, gd);
        trinh(v4, cv, tp, "Kính trình Trưởng phòng cho ý kiến");

        // 5. Trưởng phòng trả lại người soạn kèm ý kiến
        VanBan v5 = vanBan("Tờ trình đề xuất mua sắm thiết bị lưu trữ dự phòng cho trung tâm dữ liệu", cv, gd);
        trinh(v5, cv, tp, null);
        dangNhapLa(tp, () -> quyTrinh.traLai(v5.getId(), "Bổ sung bảng dự toán chi tiết và báo giá của ít nhất 3 nhà cung cấp"));

        // 6. Dự thảo chưa trình
        vanBan("Công văn về việc rà soát chứng thư số đã cấp cho cán bộ, công chức", cv, pgd);

        // 7. Văn bản liên thông từ Sở Nội vụ gửi Sở TT&TT: hợp lệ
        NguoiDung gdnv = canBo.get("giamdocnv");
        VanBan nv = vanBan("Công văn về việc cử cán bộ tham gia lớp bồi dưỡng kỹ năng chuyển đổi số", canBo.get("chuyenviennv"), gdnv);
        trinh(nv, canBo.get("chuyenviennv"), gdnv, null);
        ky(nv, gdnv);
        quyTrinh.chuyenVanThu(nv, gdnv, new ChuyenXuLy(canBo.get("vanthunv").getId(), null));
        vanThuPhatHanh(nv, so.get("SNV_DI"), "SNV-CCVC", List.of(donVi.get("STTTT").getId()), canBo.get("vanthunv"));

        // 8. Văn bản liên thông từ Sở Tài chính: tệp bị sửa sau khi ký để minh họa tự động từ chối
        NguoiDung gdtc = canBo.get("giamdoctc");
        VanBan tc = vanBan("Công văn về việc đề nghị cung cấp số liệu quyết toán ngân sách năm 2026", canBo.get("chuyenvientc"), gdtc);
        trinh(tc, canBo.get("chuyenvientc"), gdtc, null);
        ky(tc, gdtc);
        quyTrinh.chuyenVanThu(tc, gdtc, new ChuyenXuLy(canBo.get("vanthutc").getId(), null));
        vanThuPhatHanh(tc, so.get("STC_DI"), "STC-QLNS", List.of(donVi.get("STTTT").getId()), canBo.get("vanthutc"));
        TepVanBan tepTc = quyTrinh.tepCua(tc).get(0);
        Path tepBiSua = luuTru.giaiDuongDan(tepTc.getDuongDan());
        byte[] noiDung = Files.readAllBytes(tepBiSua);
        noiDung[11] = (byte) (noiDung[11] ^ 0x01);
        Files.write(tepBiSua, noiDung);
        tepTc.setMaBam(LuuTruTepService.sha256(noiDung));
    }

    /** Dự thảo do {@code nguoiSoan} soạn, có tệp PDF mẫu in sẵn họ tên lãnh đạo dự kiến ký chính. */
    private VanBan vanBan(String trichYeu, NguoiDung nguoiSoan, NguoiDung kyChinhDuKien) {
        int i = soVanBanMau++;
        DoKhan[] doKhan = { DoKhan.THUONG, DoKhan.THUONG, DoKhan.HOA_TOC, DoKhan.KHAN, DoKhan.THUONG, DoKhan.THUONG_KHAN, DoKhan.THUONG, DoKhan.KHAN };
        int[] hanSauNgay = { 5, 3, 2, -1, 6, 10, 4, 7 };
        java.time.LocalDate homNay = java.time.LocalDate.now(QuyTrinhVanBanService.MUI_GIO);
        VanBan v = vanBanRepository.save(
            new VanBan()
                .huong(HuongVanBan.DI)
                .trichYeu(trichYeu)
                .hinhThuc(trichYeu.split(" ")[0] + " " + trichYeu.split(" ")[1])
                .doKhan(doKhan[i % doKhan.length])
                .hanXuLy(homNay.plusDays(hanSauNgay[i % hanSauNgay.length]))
                .ngayTao(java.time.Instant.now().minus(java.time.Duration.ofHours(30L * (8 - i))))
                .nguoiXuLy(nguoiSoan)
                .trangThai(TrangThaiVanBan.DU_THAO)
                .donVi(QuyTrinhVanBanService.coQuan(nguoiSoan.getDonVi()))
                .nguoiTao(nguoiSoan)
        );
        quyTrinh.themTep(v, "du-thao-" + v.getId() + ".pdf", quyTrinh.taoPdfMau(v, kyChinhDuKien, List.of()), nguoiSoan);
        return v;
    }

    /** Văn thư làm đủ 3 bước: cấp số, ký đóng dấu từng tệp (tệp chính điền số và ngày), phát hành. */
    private void vanThuPhatHanh(VanBan v, SoVanBan so, String kyHieu, List<Long> noiNhan, NguoiDung vanThu) {
        quyTrinh.raSoatTheThuc(v.getId(), new RaSoatTheThuc(true, null, null, null), vanThu);
        quyTrinh.capSo(v.getId(), new CapSo(so.getId(), kyHieu), vanThu);
        for (TepVanBan t : quyTrinh.tepCua(v)) {
            quyTrinh.dongDau(t.getId(), new YeuCauDongDau(null, null, null, true), vanThu);
        }
        quyTrinh.phatHanh(v.getId(), new PhatHanh(noiNhan), vanThu);
    }

    private void trinh(VanBan v, NguoiDung gui, NguoiDung nhan, String yKien) {
        quyTrinh.trinh(v, gui, new ChuyenXuLy(nhan.getId(), yKien));
    }

    /** Ký tất cả tệp của văn bản; loại ký theo chức vụ (Trưởng phòng ký nháy, Giám đốc/Phó ký chính). */
    private void ky(VanBan v, NguoiDung nguoiKy) {
        for (TepVanBan t : quyTrinh.tepCua(v)) {
            quyTrinh.ky(t.getId(), nguoiKy);
        }
    }

    /** Một số thao tác lấy người dùng từ phiên đăng nhập; dữ liệu mẫu chạy tạm dưới tên cán bộ đó. */
    private void dangNhapLa(NguoiDung nd, Runnable viec) {
        org.springframework.security.core.context.SecurityContext cu = org.springframework.security.core.context.SecurityContextHolder.getContext();
        org.springframework.security.core.context.SecurityContext tam = org.springframework.security.core.context.SecurityContextHolder.createEmptyContext();
        tam.setAuthentication(
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(nd.getUser().getLogin(), null, List.of())
        );
        org.springframework.security.core.context.SecurityContextHolder.setContext(tam);
        try {
            viec.run();
        } finally {
            org.springframework.security.core.context.SecurityContextHolder.setContext(cu);
        }
    }

    private DonViNhan timNoiNhan(VanBan v, String maDonVi) {
        return quyTrinh.noiNhanCua(v).stream().filter(d -> d.getDonVi().getMa().equals(maDonVi)).findFirst().orElseThrow();
    }
}
