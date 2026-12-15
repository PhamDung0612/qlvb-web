package qlvb.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.domain.Authority;
import qlvb.domain.ChucVu;
import qlvb.domain.ChungThuSo;
import qlvb.domain.DonVi;
import qlvb.domain.NguoiDung;
import qlvb.domain.User;
import qlvb.domain.enumeration.TrangThaiChungThu;
import qlvb.kyso.CaThuNghiem;
import qlvb.kyso.KhoaKy;
import qlvb.repository.AuthorityRepository;
import qlvb.repository.ChucVuRepository;
import qlvb.repository.ChungThuSoRepository;
import qlvb.repository.DonViRepository;
import qlvb.repository.NguoiDungRepository;
import qlvb.repository.SoVanBanRepository;
import qlvb.repository.UserRepository;
import qlvb.security.AuthoritiesConstants;
import qlvb.security.SecurityUtils;
import qlvb.service.dto.QuanTriDTO.*;

/**
 * Nghiệp vụ của các màn quản trị: cán bộ gắn tài khoản và vai trò, cấp / thu hồi chứng thư số thử nghiệm, tổng quan.
 * Đơn vị, chức vụ, sổ văn bản dùng thẳng API CRUD (chỉ quản trị gọi được).
 */
@Service
@Transactional
public class QuanTriService {

    /** Vai trò nghiệp vụ được gán từ màn quản trị (ROLE_USER luôn được thêm). */
    public static final List<String> VAI_TRO = List.of(
        AuthoritiesConstants.CHUYEN_VIEN,
        AuthoritiesConstants.LANH_DAO,
        AuthoritiesConstants.VAN_THU,
        AuthoritiesConstants.ADMIN
    );

    private static final Duration SAP_HET_HAN = Duration.ofDays(30);
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final NguoiDungRepository nguoiDungRepository;
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final DonViRepository donViRepository;
    private final ChucVuRepository chucVuRepository;
    private final ChungThuSoRepository chungThuSoRepository;
    private final SoVanBanRepository soVanBanRepository;
    private final PasswordEncoder passwordEncoder;
    private final LuuTruTepService luuTru;
    private final QuyTrinhVanBanService quyTrinh;

    public QuanTriService(
        NguoiDungRepository nguoiDungRepository,
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        DonViRepository donViRepository,
        ChucVuRepository chucVuRepository,
        ChungThuSoRepository chungThuSoRepository,
        SoVanBanRepository soVanBanRepository,
        PasswordEncoder passwordEncoder,
        LuuTruTepService luuTru,
        QuyTrinhVanBanService quyTrinh
    ) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.donViRepository = donViRepository;
        this.chucVuRepository = chucVuRepository;
        this.chungThuSoRepository = chungThuSoRepository;
        this.soVanBanRepository = soVanBanRepository;
        this.passwordEncoder = passwordEncoder;
        this.luuTru = luuTru;
        this.quyTrinh = quyTrinh;
    }

    // =====================================================================
    // Cán bộ & tài khoản
    // =====================================================================

    @Transactional(readOnly = true)
    public List<CanBoQuanTri> canBo() {
        Map<Long, ChungThuSo> chungThu = chungThuDangDung();
        return nguoiDungRepository
            .findAllWithToOneRelationships()
            .stream()
            .sorted(
                Comparator.comparing((NguoiDung n) -> tenCoQuan(n.getDonVi()))
                    .thenComparing(n -> n.getChucVu() == null || n.getChucVu().getCapBac() == null ? 99 : n.getChucVu().getCapBac())
                    .thenComparing(NguoiDung::getHoTen)
            )
            .map(n -> canBo(n, chungThu.get(n.getId())))
            .toList();
    }

    public CanBoQuanTri taoCanBo(LuuCanBo yc) {
        NguoiDung nd = new NguoiDung();
        apDungHoSo(nd, yc);
        if (yc.login() != null && !yc.login().isBlank()) {
            nd.setUser(taoTaiKhoan(yc));
        }
        nguoiDungRepository.save(nd);
        return canBo(nd, null);
    }

    public CanBoQuanTri suaCanBo(Long id, LuuCanBo yc) {
        NguoiDung nd = nguoiDungRepository.findOneWithToOneRelationships(id).orElseThrow(() -> new NghiepVuException("Không tìm thấy cán bộ"));
        apDungHoSo(nd, yc);
        User u = nd.getUser();
        if (u == null) {
            if (yc.login() != null && !yc.login().isBlank()) {
                nd.setUser(taoTaiKhoan(yc));
            }
        } else {
            u = userRepository.findOneWithAuthoritiesByLogin(u.getLogin()).orElseThrow();
            boolean laToi = SecurityUtils.getCurrentUserLogin().map(u.getLogin()::equals).orElse(false);
            if (yc.email() != null) {
                String email = yc.email().trim().toLowerCase();
                userRepository
                    .findOneByEmailIgnoreCase(email)
                    .filter(khac -> !khac.getId().equals(nd.getUser().getId()))
                    .ifPresent(khac -> {
                        throw new NghiepVuException("Email đã được dùng cho tài khoản " + khac.getLogin());
                    });
                u.setEmail(email.isEmpty() ? null : email);
            }
            if (yc.vaiTro() != null) {
                Set<String> moi = kiemTraVaiTro(yc.vaiTro());
                if (laToi && !moi.contains(AuthoritiesConstants.ADMIN)) {
                    throw new NghiepVuException("Không tự bỏ quyền quản trị của chính mình");
                }
                u.setAuthorities(quyen(moi));
            }
            if (yc.kichHoat() != null) {
                if (laToi && !yc.kichHoat()) {
                    throw new NghiepVuException("Không tự khóa tài khoản đang đăng nhập");
                }
                u.setActivated(yc.kichHoat());
            }
            tachHoTen(u, nd.getHoTen());
        }
        return canBo(nd, chungThuDangDung().get(nd.getId()));
    }

    public void datMatKhau(Long id, String matKhau) {
        NguoiDung nd = nguoiDungRepository.findById(id).orElseThrow(() -> new NghiepVuException("Không tìm thấy cán bộ"));
        if (nd.getUser() == null) {
            throw new NghiepVuException("Cán bộ chưa có tài khoản đăng nhập");
        }
        kiemTraMatKhau(matKhau);
        User u = userRepository.findById(nd.getUser().getId()).orElseThrow();
        u.setPassword(passwordEncoder.encode(matKhau));
        u.setResetKey(null);
        u.setResetDate(null);
    }

    private void apDungHoSo(NguoiDung nd, LuuCanBo yc) {
        if (yc.hoTen() == null || yc.hoTen().isBlank()) {
            throw new NghiepVuException("Chưa nhập họ tên");
        }
        if (yc.donViId() == null) {
            throw new NghiepVuException("Chưa chọn đơn vị");
        }
        DonVi dv = donViRepository.findById(yc.donViId()).orElseThrow(() -> new NghiepVuException("Đơn vị không tồn tại"));
        ChucVu cv = yc.chucVuId() == null
            ? null
            : chucVuRepository.findById(yc.chucVuId()).orElseThrow(() -> new NghiepVuException("Chức vụ không tồn tại"));
        nd.setHoTen(yc.hoTen().trim());
        nd.setSoDienThoai(yc.soDienThoai() == null || yc.soDienThoai().isBlank() ? null : yc.soDienThoai().trim());
        nd.setDonVi(dv);
        nd.setChucVu(cv);
    }

    private User taoTaiKhoan(LuuCanBo yc) {
        String login = yc.login().trim().toLowerCase();
        if (!login.matches("^[a-z0-9._-]{3,50}$")) {
            throw new NghiepVuException("Tên đăng nhập 3–50 ký tự, chỉ gồm chữ thường không dấu, số và . _ -");
        }
        if (userRepository.findOneByLogin(login).isPresent()) {
            throw new NghiepVuException("Tên đăng nhập " + login + " đã tồn tại");
        }
        String email = yc.email() == null || yc.email().isBlank() ? login + "@qlvb.demo" : yc.email().trim().toLowerCase();
        if (userRepository.findOneByEmailIgnoreCase(email).isPresent()) {
            throw new NghiepVuException("Email " + email + " đã được dùng");
        }
        kiemTraMatKhau(yc.matKhau());
        User u = new User();
        u.setLogin(login);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(yc.matKhau()));
        u.setActivated(yc.kichHoat() == null || yc.kichHoat());
        u.setLangKey("vi");
        u.setAuthorities(quyen(kiemTraVaiTro(yc.vaiTro() == null ? List.of() : yc.vaiTro())));
        tachHoTen(u, yc.hoTen().trim());
        return userRepository.save(u);
    }

    private static void kiemTraMatKhau(String matKhau) {
        if (matKhau == null || matKhau.length() < 8 || matKhau.length() > 100) {
            throw new NghiepVuException("Mật khẩu phải từ 8 đến 100 ký tự");
        }
    }

    private static Set<String> kiemTraVaiTro(List<String> vaiTro) {
        Set<String> ds = new java.util.HashSet<>(vaiTro);
        if (!VAI_TRO.containsAll(ds)) {
            throw new NghiepVuException("Vai trò không hợp lệ");
        }
        if (ds.isEmpty()) {
            throw new NghiepVuException("Chọn ít nhất một vai trò");
        }
        return ds;
    }

    private Set<Authority> quyen(Set<String> vaiTro) {
        return Stream.concat(vaiTro.stream(), Stream.of(AuthoritiesConstants.USER))
            .map(a -> authorityRepository.findById(a).orElseThrow(() -> new NghiepVuException("Thiếu vai trò " + a)))
            .collect(Collectors.toSet());
    }

    private static void tachHoTen(User u, String hoTen) {
        int cach = hoTen.lastIndexOf(' ');
        u.setLastName(cach > 0 ? hoTen.substring(0, cach) : null);
        u.setFirstName(cach > 0 ? hoTen.substring(cach + 1) : hoTen);
    }

    private CanBoQuanTri canBo(NguoiDung n, ChungThuSo ct) {
        User u = n.getUser() == null ? null : userRepository.findOneWithAuthoritiesByLogin(n.getUser().getLogin()).orElse(null);
        DonVi cq = n.getDonVi() == null ? null : QuyTrinhVanBanService.coQuan(n.getDonVi());
        return new CanBoQuanTri(
            n.getId(),
            n.getHoTen(),
            n.getSoDienThoai(),
            n.getDonVi() == null ? null : n.getDonVi().getId(),
            n.getDonVi() == null ? null : n.getDonVi().getTen(),
            cq == null ? null : cq.getId(),
            cq == null ? null : cq.getTen(),
            n.getChucVu() == null ? null : n.getChucVu().getId(),
            n.getChucVu() == null ? null : n.getChucVu().getTen(),
            n.getChucVu() == null ? null : n.getChucVu().getCapBac(),
            u == null ? null : u.getLogin(),
            u == null ? null : u.getEmail(),
            u != null && u.isActivated(),
            u == null
                ? List.of()
                : u.getAuthorities().stream().map(Authority::getName).filter(VAI_TRO::contains).sorted().toList(),
            ct == null ? null : new ChungThuTomTat(ct.getId(), ct.getSoSerial(), ct.getHieuLucDen(), ct.getTrangThai())
        );
    }

    private static String tenCoQuan(DonVi dv) {
        return dv == null ? "" : Objects.toString(QuyTrinhVanBanService.coQuan(dv).getTen(), "");
    }

    /** Chứng thư mới nhất của từng cán bộ (ưu tiên đang hoạt động). */
    private Map<Long, ChungThuSo> chungThuDangDung() {
        return chungThuSoRepository
            .findAll()
            .stream()
            .filter(c -> c.getNguoiDung() != null)
            .collect(
                Collectors.toMap(
                    c -> c.getNguoiDung().getId(),
                    Function.identity(),
                    (a, b) -> uuTien(a).compareTo(uuTien(b)) >= 0 ? a : b
                )
            );
    }

    private static String uuTien(ChungThuSo c) {
        return (c.getTrangThai() == TrangThaiChungThu.HOAT_DONG ? "1" : "0") + Objects.toString(c.getHieuLucDen(), "");
    }

    // =====================================================================
    // Chứng thư số
    // =====================================================================

    @Transactional(readOnly = true)
    public List<ChungThuQuanTri> chungThu() {
        return chungThuSoRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparing((ChungThuSo c) -> c.getTrangThai() != TrangThaiChungThu.HOAT_DONG).thenComparing(ChungThuSo::getHieuLucDen))
            .map(this::chungThu)
            .toList();
    }

    /** Cấp chứng thư thử nghiệm mới; chứng thư đang hoạt động trước đó của cán bộ chuyển sang thu hồi. */
    public ChungThuQuanTri capChungThu(CapChungThu yc) {
        NguoiDung nd = yc.nguoiDungId() == null
            ? null
            : nguoiDungRepository.findOneWithToOneRelationships(yc.nguoiDungId()).orElse(null);
        if (nd == null) {
            throw new NghiepVuException("Chọn cán bộ nhận chứng thư");
        }
        if (nd.getDonVi() == null) {
            throw new NghiepVuException("Cán bộ chưa thuộc đơn vị nào");
        }
        boolean dau = Boolean.TRUE.equals(yc.laDauCoQuan());
        if (!dau && nd.getChucVu() == null) {
            throw new NghiepVuException("Chứng thư cá nhân cần cán bộ có chức vụ");
        }
        DonVi cq = QuyTrinhVanBanService.coQuan(nd.getDonVi());
        try {
            CaThuNghiem ca = caCapPhat();
            KhoaKy khoa = dau
                ? ca.capChungThu(cq.getTen(), null, null, cq.getTen())
                : ca.capChungThu(nd.getHoTen(), nd.getChucVu().getTen(), nd.getDonVi().getTen(), cq.getTen());
            String serial = khoa.chungThu().getSerialNumber().toString(16).toUpperCase();
            String matKhau = ngauNhien();
            String duongDan = "chung-thu/" + (nd.getUser() != null ? nd.getUser().getLogin() : "cb" + nd.getId()) + "-" + serial + ".p12";
            CaThuNghiem.luuP12(khoa, luuTru.giaiDuongDan(duongDan), matKhau.toCharArray());
            chungThuSoRepository
                .findAll()
                .stream()
                .filter(c -> nd.equals(c.getNguoiDung()) && c.getTrangThai() == TrangThaiChungThu.HOAT_DONG)
                .forEach(c -> c.setTrangThai(TrangThaiChungThu.THU_HOI));
            ChungThuSo moi = chungThuSoRepository.save(
                new ChungThuSo()
                    .soSerial(serial)
                    .chuThe(khoa.chungThu().getSubjectX500Principal().getName())
                    .toChucCap(khoa.chungThu().getIssuerX500Principal().getName())
                    .hieuLucTu(khoa.chungThu().getNotBefore().toInstant())
                    .hieuLucDen(khoa.chungThu().getNotAfter().toInstant())
                    .duongDanTep(duongDan)
                    .matKhauTep(matKhau)
                    .trangThai(TrangThaiChungThu.HOAT_DONG)
                    .nguoiDung(nd)
            );
            return chungThu(moi);
        } catch (IOException | GeneralSecurityException e) {
            throw new NghiepVuException("Không cấp được chứng thư: " + e.getMessage());
        }
    }

    /**
     * Đăng ký chứng thư VNPT SmartCA (khóa nằm ở VNPT, hệ thống không giữ khóa) cho một cán bộ, đọc từ tệp PDF chính cán bộ
     * đó đã ký bằng ứng dụng SmartCA: lấy serial, chủ thể, CA cấp, thời hạn từ chữ ký cuối. Chữ ký phải toàn vẹn, dẫn về CA
     * công cộng được tin (đặt chứng thư CA trong luu-tru/chung-thu/cong-cong) và đúng họ tên cán bộ. Chứng thư đang hoạt động
     * trước đó của cán bộ chuyển sang thu hồi (mỗi người một chứng thư đang dùng, quyết định hình thức ký).
     */
    public ChungThuQuanTri dangKyChungThuNgoai(Long nguoiDungId, byte[] pdf) {
        NguoiDung nd = nguoiDungId == null ? null : nguoiDungRepository.findOneWithToOneRelationships(nguoiDungId).orElse(null);
        if (nd == null) {
            throw new NghiepVuException("Chọn cán bộ");
        }
        if (pdf == null || pdf.length == 0) {
            throw new NghiepVuException("Chọn tệp PDF cán bộ đã ký bằng VNPT SmartCA");
        }
        var kq = quyTrinh.kiemTra(pdf, "chung-thu-smartca.pdf");
        if (kq.chuKy().isEmpty()) {
            throw new NghiepVuException("Tệp không có chữ ký số");
        }
        var cuoi = kq.chuKy().get(kq.chuKy().size() - 1);
        if (!cuoi.toanVen()) {
            throw new NghiepVuException("Chữ ký trong tệp không toàn vẹn");
        }
        if (!cuoi.tinCay()) {
            throw new NghiepVuException(
                "Chữ ký không dẫn về CA tin cậy (" + cuoi.toChucCap() + " cấp) – cần đặt chứng thư CA của nhà cung cấp vào luu-tru/chung-thu/cong-cong"
            );
        }
        if (!cuoi.caCongCong()) {
            throw new NghiepVuException("Đây là chứng thư thử nghiệm của hệ thống, không phải chứng thư của CA công cộng");
        }
        if (!cungTen(cuoi.nguoiKy(), nd.getHoTen())) {
            throw new NghiepVuException("Chủ thể chứng thư (" + cuoi.nguoiKy() + ") không trùng họ tên cán bộ (" + nd.getHoTen() + ")");
        }
        if (chungThuSoRepository.findAll().stream().anyMatch(c -> cuoi.soSerial().equalsIgnoreCase(c.getSoSerial()))) {
            throw new NghiepVuException("Chứng thư này đã được đăng ký trong hệ thống");
        }
        chungThuSoRepository
            .findAll()
            .stream()
            .filter(c -> nd.equals(c.getNguoiDung()) && c.getTrangThai() == TrangThaiChungThu.HOAT_DONG)
            .forEach(c -> c.setTrangThai(TrangThaiChungThu.THU_HOI));
        ChungThuSo moi = chungThuSoRepository.save(
            new ChungThuSo()
                .soSerial(cuoi.soSerial())
                .chuThe("CN=" + cuoi.nguoiKy())
                .toChucCap("CN=" + cuoi.toChucCap())
                .hieuLucTu(cuoi.hieuLucTu())
                .hieuLucDen(cuoi.hieuLucDen())
                .trangThai(TrangThaiChungThu.HOAT_DONG)
                .nguoiDung(nd)
        );
        return chungThu(moi);
    }

    /** So họ tên không phân biệt hoa thường, khoảng trắng (chứng thư VNPT ghi chữ in hoa). */
    private static boolean cungTen(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        // NFC: cùng chữ "ũ" có thể mã hóa thành 1 hoặc 2 ký tự Unicode tùy nơi nhập
        java.util.function.Function<String, String> chuan = x ->
            java.text.Normalizer.normalize(x, java.text.Normalizer.Form.NFC).trim().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT);
        return chuan.apply(a).equals(chuan.apply(b));
    }

    public ChungThuQuanTri doiTrangThai(Long id, TrangThaiChungThu trangThai) {
        ChungThuSo c = chungThuSoRepository.findById(id).orElseThrow(() -> new NghiepVuException("Không tìm thấy chứng thư"));
        if (trangThai == null) {
            throw new NghiepVuException("Chưa chọn trạng thái");
        }
        if (trangThai == TrangThaiChungThu.HOAT_DONG && c.getHieuLucDen() != null && c.getHieuLucDen().isBefore(Instant.now())) {
            throw new NghiepVuException("Chứng thư đã hết hạn, không khôi phục được – hãy cấp chứng thư mới");
        }
        c.setTrangThai(trangThai);
        return chungThu(c);
    }

    private ChungThuQuanTri chungThu(ChungThuSo c) {
        NguoiDung nd = c.getNguoiDung();
        DonVi cq = nd == null || nd.getDonVi() == null ? null : QuyTrinhVanBanService.coQuan(nd.getDonVi());
        String cn = tenCN(c.getChuThe());
        return new ChungThuQuanTri(
            c.getId(),
            c.getSoSerial(),
            cn,
            tenCN(c.getToChucCap()),
            c.getHieuLucTu(),
            c.getHieuLucDen(),
            c.getTrangThai(),
            nd == null ? null : nd.getId(),
            nd == null ? null : nd.getHoTen(),
            nd == null || nd.getChucVu() == null ? null : nd.getChucVu().getTen(),
            cq == null ? null : cq.getTen(),
            cq != null && Objects.equals(cn, cq.getTen()),
            c.getDuongDanTep() == null
        );
    }

    /** Lấy CN từ tên X.500 (CN=...,O=...). */
    private static String tenCN(String x500) {
        if (x500 == null) {
            return null;
        }
        for (String phan : x500.split(",(?=\\s*[A-Z]+=)")) {
            String p = phan.trim();
            if (p.startsWith("CN=")) {
                return p.substring(3).replace("\\,", ",");
            }
        }
        return x500;
    }

    /**
     * CA dùng để cấp chứng thư từ màn quản trị. Dữ liệu mẫu cũ không lưu mật khẩu khóa CA, nên lần đầu cấp sẽ tạo
     * một "CA cấp bổ sung" (lưu kèm mật khẩu) và thêm vào danh sách CA tin cậy; chữ ký cũ vẫn hợp lệ.
     */
    private synchronized CaThuNghiem caCapPhat() throws IOException, GeneralSecurityException {
        Path thuMuc = luuTru.thuMucGoc().resolve("chung-thu");
        Files.createDirectories(thuMuc);
        for (String ten : List.of("ca", "ca-cap-bo-sung")) {
            Path p12 = thuMuc.resolve(ten + ".p12");
            Path mk = thuMuc.resolve(ten + ".matkhau");
            if (Files.isRegularFile(p12) && Files.isRegularFile(mk)) {
                return CaThuNghiem.docP12(p12, Files.readString(mk, StandardCharsets.UTF_8).trim().toCharArray());
            }
        }
        CaThuNghiem ca = CaThuNghiem.taoMoi("CA thử nghiệm QLVB – cấp bổ sung");
        String matKhau = ngauNhien();
        ca.luuP12(thuMuc.resolve("ca-cap-bo-sung.p12"), matKhau.toCharArray());
        Files.writeString(thuMuc.resolve("ca-cap-bo-sung.matkhau"), matKhau, StandardCharsets.UTF_8);
        ca.luuChungThuCa(thuMuc.resolve("ca-cap-bo-sung.crt"));
        quyTrinh.xoaBoNhoCa();
        return ca;
    }

    private static String ngauNhien() {
        byte[] b = new byte[12];
        NGAU_NHIEN.nextBytes(b);
        return HexFormat.of().formatHex(b);
    }

    // =====================================================================
    // Tổng quan
    // =====================================================================

    @Transactional(readOnly = true)
    public TongQuan tongQuan() {
        List<DonVi> donVi = donViRepository.findAll();
        List<NguoiDung> canBo = nguoiDungRepository.findAllWithToOneRelationships();
        List<ChungThuSo> chungThu = chungThuSoRepository.findAll();
        Instant bayGio = Instant.now();
        Instant moc = bayGio.plus(SAP_HET_HAN);
        long khoa = canBo.stream().filter(n -> n.getUser() != null && !n.getUser().isActivated()).count();
        List<ChungThuSo> hoatDong = chungThu
            .stream()
            .filter(c -> c.getTrangThai() == TrangThaiChungThu.HOAT_DONG && (c.getHieuLucDen() == null || c.getHieuLucDen().isAfter(bayGio)))
            .toList();
        List<ChungThuSo> sapHet = hoatDong.stream().filter(c -> c.getHieuLucDen() != null && c.getHieuLucDen().isBefore(moc)).toList();
        Set<Long> coChungThu = hoatDong.stream().filter(c -> c.getNguoiDung() != null).map(c -> c.getNguoiDung().getId()).collect(Collectors.toSet());
        long lanhDaoChuaCo = canBo
            .stream()
            .filter(n -> n.getUser() != null && n.getUser().isActivated() && !coChungThu.contains(n.getId()))
            .filter(n ->
                userRepository
                    .findOneWithAuthoritiesByLogin(n.getUser().getLogin())
                    .map(u -> u.getAuthorities().stream().anyMatch(a -> AuthoritiesConstants.LANH_DAO.equals(a.getName())))
                    .orElse(false)
            )
            .count();
        return new TongQuan(
            donVi.stream().filter(d -> d.getParent() == null).count(),
            donVi.stream().filter(d -> d.getParent() != null).count(),
            canBo.size(),
            khoa,
            hoatDong.size(),
            sapHet.size(),
            chungThu.size() - hoatDong.size(),
            lanhDaoChuaCo,
            soVanBanRepository.count(),
            sapHet.stream().sorted(Comparator.comparing(ChungThuSo::getHieuLucDen)).map(this::chungThu).limit(10).toList()
        );
    }

    public Optional<NguoiDung> timCanBo(Long id) {
        return nguoiDungRepository.findById(id);
    }
}
