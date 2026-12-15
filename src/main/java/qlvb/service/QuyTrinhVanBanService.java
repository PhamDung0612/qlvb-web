package qlvb.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qlvb.config.ApplicationProperties;
import qlvb.domain.Authority;
import qlvb.domain.ChucVu;
import qlvb.domain.ChungThuSo;
import qlvb.domain.GiaoDichKyNgoai;
import qlvb.domain.DonVi;
import qlvb.domain.DonViNhan;
import qlvb.domain.LichSuKy;
import qlvb.domain.LuanChuyen;
import qlvb.domain.NguoiDung;
import qlvb.domain.NguoiKy;
import qlvb.domain.PhienBanTep;
import qlvb.domain.SoVanBan;
import qlvb.domain.TepVanBan;
import qlvb.domain.VanBan;
import qlvb.domain.enumeration.DoKhan;
import qlvb.domain.enumeration.DoMat;
import qlvb.domain.enumeration.HanhDongLuanChuyen;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.domain.enumeration.KetQuaKiemTra;
import qlvb.domain.enumeration.KetQuaKy;
import qlvb.domain.enumeration.LoaiKy;
import qlvb.domain.enumeration.TrangThaiChungThu;
import qlvb.domain.enumeration.TrangThaiKyTep;
import qlvb.domain.enumeration.TrangThaiNhan;
import qlvb.domain.enumeration.TrangThaiVanBan;
import qlvb.kyso.ChuKyVerifier;
import qlvb.kyso.KiemTraOcsp;
import qlvb.kyso.ChuKyVerifier.KetQuaChuKy;
import qlvb.kyso.KhoaKy;
import qlvb.kyso.P12KySoProvider;
import qlvb.kyso.PdfSigner;
import qlvb.kyso.PdfSigner.ThongTinHienThi;
import qlvb.kyso.VanBanMauPdf;
import qlvb.kyso.ViTriKyFinder;
import qlvb.kyso.ViTriKyFinder.LoaiChuKy;
import qlvb.kyso.ViTriKyFinder.ViTriKy;
import qlvb.security.AuthoritiesConstants;
import qlvb.security.SecurityUtils;
import qlvb.service.dto.QuyTrinhDTO.CanBo;
import qlvb.service.dto.QuyTrinhDTO.CapSo;
import qlvb.service.dto.QuyTrinhDTO.ChiTietVanBan;
import qlvb.service.dto.QuyTrinhDTO.ChoKy;
import qlvb.service.dto.QuyTrinhDTO.ChuKy;
import qlvb.service.dto.QuyTrinhDTO.ChuyenXuLy;
import qlvb.service.dto.QuyTrinhDTO.KetQuaKiemTraTep;
import qlvb.service.dto.QuyTrinhDTO.KyNgoai;
import qlvb.service.dto.QuyTrinhDTO.LichSu;
import qlvb.service.dto.QuyTrinhDTO.LuaChon;
import qlvb.service.dto.QuyTrinhDTO.LuanChuyenDTO;
import qlvb.service.dto.QuyTrinhDTO.NguoiKyTep;
import qlvb.service.dto.QuyTrinhDTO.NoiNhan;
import qlvb.service.dto.QuyTrinhDTO.PhatHanh;
import qlvb.service.dto.QuyTrinhDTO.PhienBan;
import qlvb.service.dto.QuyTrinhDTO.QuyenThaoTac;
import qlvb.service.dto.QuyTrinhDTO.RaSoatTheThuc;
import qlvb.service.dto.QuyTrinhDTO.SoanVanBan;
import qlvb.service.dto.QuyTrinhDTO.Tep;
import qlvb.service.dto.QuyTrinhDTO.ThongKe;
import qlvb.service.dto.QuyTrinhDTO.TiepNhan;
import qlvb.service.dto.QuyTrinhDTO.VanBanDen;
import qlvb.service.dto.QuyTrinhDTO.VanBanTomTat;
import qlvb.service.dto.QuyTrinhDTO.VaoSo;
import qlvb.service.dto.QuyTrinhDTO.XemDeBiet;
import qlvb.service.dto.QuyTrinhDTO.ViTriKyDTO;
import qlvb.service.dto.QuyTrinhDTO.YeuCauDongDau;
import qlvb.service.dto.QuyTrinhDTO.YeuCauKy;

/**
 * Quy trình văn bản đi có ký số và tiếp nhận văn bản đến qua liên thông:
 * soạn → thiết lập người ký → trình → ký nháy → ký chính → văn thư cấp số, ký đóng dấu, phát hành
 * → đơn vị nhận tự kiểm tra chữ ký → vào sổ văn bản đến.
 */
@Service
@Transactional
public class QuyTrinhVanBanService {

    private static final Logger LOG = LoggerFactory.getLogger(QuyTrinhVanBanService.class);
    public static final ZoneId MUI_GIO = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EntityManager em;
    private final LuuTruTepService luuTru;
    private final File tepFont;
    private final ViTriKyFinder timViTri = new ViTriKyFinder();
    private final PdfSigner pdfSigner;

    public QuyTrinhVanBanService(EntityManager em, LuuTruTepService luuTru, ApplicationProperties properties) {
        this.em = em;
        this.luuTru = luuTru;
        this.tepFont = new File(properties.getKySo().getTepFont());
        this.pdfSigner = new PdfSigner(tepFont);
    }

    // =====================================================================
    // Người dùng hiện tại
    // =====================================================================

    @Transactional(readOnly = true)
    public CanBo thongTinToi() {
        return canBo(toi());
    }

    public NguoiDung toi() {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new NghiepVuException("Chưa đăng nhập"));
        return timTheoLogin(login).orElseThrow(() ->
            new NghiepVuException("Tài khoản " + login + " chưa được gắn hồ sơ cán bộ (Quản trị → Cán bộ)")
        );
    }

    public Optional<NguoiDung> timTheoLogin(String login) {
        return em
            .createQuery(
                "select n from NguoiDung n join fetch n.user u left join fetch n.donVi left join fetch n.chucVu where u.login = :login",
                NguoiDung.class
            )
            .setParameter("login", login)
            .getResultStream()
            .findFirst();
    }

    /** Cơ quan của một đơn vị = đơn vị gốc của cây (Sở); phòng ban là đơn vị con. */
    public static DonVi coQuan(DonVi donVi) {
        DonVi dv = donVi;
        while (dv != null && dv.getParent() != null) {
            dv = dv.getParent();
        }
        return dv;
    }

    private DonVi coQuanCua(NguoiDung nd) {
        DonVi cq = coQuan(nd.getDonVi());
        if (cq == null) {
            throw new NghiepVuException("Cán bộ " + nd.getHoTen() + " chưa thuộc đơn vị nào");
        }
        return cq;
    }

    private static boolean coVaiTro(NguoiDung nd, String vaiTro) {
        return nd.getUser() != null && nd.getUser().getAuthorities().stream().anyMatch(a -> vaiTro.equals(a.getName()));
    }

    private static boolean duocSoan(NguoiDung nd) {
        return coVaiTro(nd, AuthoritiesConstants.CHUYEN_VIEN) || coVaiTro(nd, AuthoritiesConstants.LANH_DAO);
    }

    private static boolean duocChonKy(NguoiDung nd, DonVi cq) {
        return cq != null && coVaiTro(nd, AuthoritiesConstants.LANH_DAO) && nd.getUser().isActivated() && cq.equals(coQuan(nd.getDonVi()));
    }

    private CanBo canBo(NguoiDung nd) {
        DonVi cq = coQuan(nd.getDonVi());
        List<String> vaiTro = nd.getUser() == null
            ? List.of()
            : nd.getUser().getAuthorities().stream().map(Authority::getName).sorted().toList();
        Optional<ChungThuSo> ct = chungThuHieuLuc(nd);
        return new CanBo(
            nd.getId(),
            nd.getUser() != null ? nd.getUser().getLogin() : null,
            nd.getHoTen(),
            nd.getChucVu() != null ? nd.getChucVu().getTen() : null,
            nd.getChucVu() != null ? nd.getChucVu().getCapBac() : null,
            nd.getDonVi() != null ? nd.getDonVi().getId() : null,
            nd.getDonVi() != null ? nd.getDonVi().getTen() : null,
            cq != null ? cq.getId() : null,
            cq != null ? cq.getTen() : null,
            cq != null ? cq.getMa() : null,
            vaiTro,
            ct.map(ChungThuSo::getSoSerial).orElse(null),
            ct.map(c -> layCN(c.getToChucCap())).orElse(null),
            ct.map(ChungThuSo::getHieuLucDen).orElse(null),
            ct.map(QuyTrinhVanBanService::laChungThuNgoai).orElse(false)
        );
    }

    private static String layCN(String dn) {
        if (dn == null) {
            return null;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("CN=([^,]+)").matcher(dn);
        return m.find() ? m.group(1) : dn;
    }

    private Optional<ChungThuSo> chungThuHieuLuc(NguoiDung nd) {
        return em
            .createQuery(
                "select c from ChungThuSo c where c.nguoiDung = :nd and c.trangThai = :tt and (c.hieuLucDen is null or c.hieuLucDen > :bayGio) order by c.hieuLucDen desc",
                ChungThuSo.class
            )
            .setParameter("nd", nd)
            .setParameter("tt", TrangThaiChungThu.HOAT_DONG)
            .setParameter("bayGio", Instant.now())
            .getResultStream()
            .findFirst();
    }

    // =====================================================================
    // Danh mục cho các ô chọn
    // =====================================================================

    /** Lãnh đạo cùng cơ quan để chọn làm người ký nháy / ký chính, cấp cao xếp trước. */
    @Transactional(readOnly = true)
    public List<CanBo> nguoiKyKhaDung() {
        DonVi cq = coQuanCua(toi());
        return em
            .createQuery("select n from NguoiDung n join fetch n.user left join fetch n.donVi left join fetch n.chucVu", NguoiDung.class)
            .getResultList()
            .stream()
            .filter(n -> duocChonKy(n, cq))
            .sorted(Comparator.comparing(n -> n.getChucVu() != null ? n.getChucVu().getCapBac() : 99))
            .map(this::canBo)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<LuaChon> soVanBan(HuongVanBan loai) {
        DonVi cq = coQuanCua(toi());
        return em
            .createQuery("select s from SoVanBan s where s.donVi = :cq and s.loai = :loai order by s.nam desc, s.id", SoVanBan.class)
            .setParameter("cq", cq)
            .setParameter("loai", loai)
            .getResultList()
            .stream()
            .map(s -> new LuaChon(s.getId(), s.getTen(), "Số tiếp theo: " + (s.getSoHienTai() + 1)))
            .toList();
    }

    /** Các cơ quan khác (đơn vị gốc) để chọn làm nơi nhận liên thông. */
    @Transactional(readOnly = true)
    public List<LuaChon> coQuanNhan() {
        DonVi cq = coQuanCua(toi());
        return em
            .createQuery("select d from DonVi d where d.parent is null and d <> :cq order by d.thuTu, d.ten", DonVi.class)
            .setParameter("cq", cq)
            .getResultList()
            .stream()
            .map(d -> new LuaChon(d.getId(), d.getTen(), d.getMa()))
            .toList();
    }

    // =====================================================================
    // Danh sách và chi tiết văn bản đi
    // =====================================================================

    @Transactional(readOnly = true)
    public List<VanBanTomTat> danhSachVanBanDi(String loai) {
        NguoiDung toi = toi();
        DonVi cq = coQuanCua(toi);
        if ("cho-toi-xu-ly".equals(loai)) {
            // như "VB đi chờ xử lý" của iOffice: văn bản chờ tôi ký/duyệt (XLC) và văn bản tôi được mời phối hợp (PH)
            List<VanBan> chinh = vanBanChoToiKy(toi);
            List<VanBanTomTat> kq = new ArrayList<>(chinh.stream().map(v -> tomTat(v, toi, "XLC")).toList());
            phoiHopDangCho(toi, HuongVanBan.DI).stream().filter(v -> !chinh.contains(v)).forEach(v -> kq.add(tomTat(v, toi, "PH")));
            return kq;
        }
        List<VanBan> ds = switch (loai) {
            case "cho-ky" -> vanBanChoToiKy(toi);
            case "cho-cap-so" -> vanBanChoPhatHanh(toi, cq).stream().filter(v -> v.getSoKyHieu() == null).toList();
            case "cho-phat-hanh" -> vanBanChoPhatHanh(toi, cq).stream().filter(v -> v.getSoKyHieu() != null).toList();
            case "cho-xu-ly" -> {
                List<VanBan> gop = new ArrayList<>(vanBanChoToiKy(toi));
                gop.addAll(vanBanChoPhatHanh(toi, cq));
                yield gop;
            }
            case "du-thao" -> em
                .createQuery("select v from VanBan v where v.huong = :di and v.nguoiTao = :toi and v.trangThai in :tt order by v.id desc", VanBan.class)
                .setParameter("di", HuongVanBan.DI)
                .setParameter("toi", toi)
                .setParameter("tt", List.of(TrangThaiVanBan.DU_THAO, TrangThaiVanBan.TRA_LAI))
                .getResultList();
            case "da-trinh" -> vanBanDaGui(toi);
            case "phoi-hop" -> em
                .createQuery(
                    "select v from VanBan v where v.huong = :di and exists (select l from LuanChuyen l where l.vanBan = v and l.nguoiNhan = :toi and l.hanhDong in :hd) order by v.id desc",
                    VanBan.class
                )
                .setParameter("di", HuongVanBan.DI)
                .setParameter("toi", toi)
                .setParameter("hd", DONG_GUI)
                .getResultList();
            case "da-ban-hanh" -> em
                .createQuery("select v from VanBan v where v.huong = :di and v.donVi = :cq and v.trangThai = :tt order by v.ngayVanBan desc, v.id desc", VanBan.class)
                .setParameter("di", HuongVanBan.DI)
                .setParameter("cq", cq)
                .setParameter("tt", TrangThaiVanBan.DA_BAN_HANH)
                .getResultList();
            default -> em
                .createQuery("select v from VanBan v where v.huong = :di and v.donVi = :cq order by v.id desc", VanBan.class)
                .setParameter("di", HuongVanBan.DI)
                .setParameter("cq", cq)
                .getResultList();
        };
        return ds.stream().map(v -> tomTat(v, toi)).toList();
    }

    /**
     * Tìm kiếm chung (ô tìm kiếm trên thanh trên): văn bản đi và văn bản đến của cơ quan tôi – đúng phạm vi được xem
     * chi tiết – theo trích yếu, số ký hiệu, mã văn bản; gõ không dấu cũng được. Dự thảo chỉ hiện của chính tôi.
     */
    @Transactional(readOnly = true)
    public List<VanBanTomTat> timKiem(String q) {
        String tu = khongDau(q == null ? "" : q).trim();
        if (tu.length() < 2) {
            return List.of();
        }
        NguoiDung toi = toi();
        return em
            .createQuery("select v from VanBan v where v.donVi = :cq order by v.id desc", VanBan.class)
            .setParameter("cq", coQuanCua(toi))
            .getResultStream()
            .filter(v -> !dangSoan(v) || toi.equals(v.getNguoiTao()))
            .filter(v -> khongDau(String.join(" ", v.getTrichYeu(), Objects.toString(v.getSoKyHieu(), ""), maVanBan(v))).contains(tu))
            .limit(100)
            .map(v -> tomTat(v, toi))
            .toList();
    }

    /** Chữ thường, bỏ dấu tiếng Việt – để so khớp tìm kiếm. */
    static String khongDau(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .toLowerCase(Locale.ROOT);
    }

    /** Văn bản đang nằm ở tôi (người xử lý hiện tại) và chờ ký/duyệt. */
    private List<VanBan> vanBanChoToiKy(NguoiDung toi) {
        if (!coVaiTro(toi, AuthoritiesConstants.LANH_DAO)) {
            return List.of();
        }
        return em
            .createQuery("select v from VanBan v where v.nguoiXuLy = :toi and v.trangThai = :tt order by v.id desc", VanBan.class)
            .setParameter("toi", toi)
            .setParameter("tt", TrangThaiVanBan.CHO_KY)
            .getResultList();
    }

    /** Văn bản lãnh đạo đã chuyển văn thư: mọi văn thư của cơ quan đều thấy và phát hành được. */
    private List<VanBan> vanBanChoPhatHanh(NguoiDung toi, DonVi cq) {
        if (!coVaiTro(toi, AuthoritiesConstants.VAN_THU)) {
            return List.of();
        }
        return em
            .createQuery("select v from VanBan v where v.huong = :di and v.donVi = :cq and v.trangThai = :tt order by v.id desc", VanBan.class)
            .setParameter("di", HuongVanBan.DI)
            .setParameter("cq", cq)
            .setParameter("tt", TrangThaiVanBan.DA_KY)
            .getResultList();
    }

    /** Văn bản tôi đã trình/chuyển đi và hiện đang ở người khác (để theo dõi). */
    private List<VanBan> vanBanDaGui(NguoiDung toi) {
        return em
            .createQuery(
                "select v from VanBan v where v.huong = :di and v.trangThai in :tt and (v.nguoiXuLy is null or v.nguoiXuLy <> :toi) " +
                "and exists (select l from LuanChuyen l where l.vanBan = v and l.nguoiGui = :toi and l.hanhDong <> :cyk) order by v.id desc",
                VanBan.class
            )
            .setParameter("cyk", HanhDongLuanChuyen.CHO_Y_KIEN)
            .setParameter("di", HuongVanBan.DI)
            .setParameter("tt", List.of(TrangThaiVanBan.CHO_KY, TrangThaiVanBan.DA_KY))
            .setParameter("toi", toi)
            .getResultList();
    }

    private VanBanTomTat tomTat(VanBan v, NguoiDung toi) {
        return tomTat(v, toi, null);
    }

    private VanBanTomTat tomTat(VanBan v, NguoiDung toi, String vaiTro) {
        List<TepVanBan> tep = tepCua(v);
        List<NguoiKy> chuKyTepChinh = tep.isEmpty() ? List.of() : nguoiKyCua(tep.get(0));
        int soKyNhay = (int) chuKyTepChinh.stream().filter(n -> n.getDaKy() && n.getLoaiKy() == LoaiKy.KY_NHAY).count();
        Optional<NguoiDung> kyChinh = nguoiKyChinhCua(v, tep);
        // Cột "Người ký": người đã ký chính, nếu chưa có thì lãnh đạo đang giữ văn bản
        Optional<NguoiDung> nguoiKyHienThi = kyChinh.or(() ->
            v.getTrangThai() == TrangThaiVanBan.CHO_KY ? Optional.ofNullable(v.getNguoiXuLy()) : Optional.empty()
        );
        boolean luotCuaToi = laLuotCuaToi(v, toi);
        // đang giữ văn bản nhưng đã ký xong mọi tệp: bước tiếp là chuyển đi, không phải ký
        boolean conPhaiKy = luotCuaToi && v.getTrangThai() == TrangThaiVanBan.CHO_KY && tep.stream().anyMatch(t -> coTheKyTep(t, toi));
        boolean daTrinh = v.getTrangThai() != TrangThaiVanBan.DU_THAO && v.getTrangThai() != TrangThaiVanBan.TRA_LAI;
        int buocXong = (daTrinh ? 1 : 0) + (kyChinh.isPresent() ? 1 : 0) + (v.getTrangThai() == TrangThaiVanBan.DA_BAN_HANH ? 1 : 0);
        return new VanBanTomTat(
            v.getId(),
            maVanBan(v),
            v.getHuong(),
            v.getTrichYeu(),
            v.getHinhThuc(),
            v.getDoKhan(),
            Optional.ofNullable(v.getDoMat()).orElse(DoMat.THUONG),
            v.getSoKyHieu(),
            v.getNgayVanBan(),
            v.getHanXuLy(),
            v.getNgayTao(),
            v.getTrangThai(),
            v.getDonVi() != null ? v.getDonVi().getTen() : null,
            donViSoan(v),
            v.getNguoiTao() != null ? v.getNguoiTao().getHoTen() : null,
            nguoiKyHienThi.map(NguoiDung::getHoTen).orElse(null),
            nguoiKyHienThi.map(n -> n.getChucVu() != null ? n.getChucVu().getTen() : null).orElse(null),
            buocHienTai(v, kyChinh.isPresent()),
            buocTiepTheo(v, kyChinh.isPresent()),
            luotCuaToi,
            conPhaiKy,
            tep.size(),
            soKyNhay,
            buocXong,
            3,
            vaiTro
        );
    }

    /** Văn bản đang chờ đúng tôi xử lý: lãnh đạo đang giữ văn bản, hoặc văn thư của cơ quan khi đã chuyển văn thư. */
    private boolean laLuotCuaToi(VanBan v, NguoiDung toi) {
        if (toi == null) {
            return false;
        }
        if (v.getHuong() == HuongVanBan.DEN) {
            return v.getTrangThai() == TrangThaiVanBan.DA_VAO_SO && toi.equals(v.getNguoiXuLy());
        }
        if (v.getTrangThai() == TrangThaiVanBan.CHO_KY) {
            return toi.equals(v.getNguoiXuLy()) && duocChonKy(toi, v.getDonVi());
        }
        return (
            v.getTrangThai() == TrangThaiVanBan.DA_KY &&
            coVaiTro(toi, AuthoritiesConstants.VAN_THU) &&
            v.getDonVi() != null &&
            v.getDonVi().equals(coQuan(toi.getDonVi()))
        );
    }

    /** Mã văn bản hiển thị: VBDI-năm-số thứ tự. */
    private static String maVanBan(VanBan v) {
        int nam = v.getNgayTao() != null ? v.getNgayTao().atZone(MUI_GIO).getYear() : LocalDate.now(MUI_GIO).getYear();
        return (v.getHuong() == HuongVanBan.DEN ? "VBDEN-" : "VBDI-") + nam + "-" + String.format("%05d", v.getId());
    }

    /** Đơn vị soạn thảo = phòng của người soạn. */
    private String donViSoan(VanBan v) {
        if (v.getHuong() == HuongVanBan.DEN) {
            // văn bản đến: đơn vị soạn là phòng soạn ở cơ quan gửi, không phải phòng của văn thư vào sổ
            Long diId = vanBanDiCua(v);
            VanBan di = diId == null ? null : em.find(VanBan.class, diId);
            return di == null ? null : donViSoan(di);
        }
        return v.getNguoiTao() != null && v.getNguoiTao().getDonVi() != null ? v.getNguoiTao().getDonVi().getTen() : null;
    }

    private String buocTiepTheo(VanBan v, boolean daKyChinh) {
        return switch (v.getTrangThai()) {
            case DU_THAO, TRA_LAI -> "Trình lãnh đạo";
            case CHO_KY -> daKyChinh
                ? "Chuyển văn thư"
                : "Duyệt, ký – " + (v.getNguoiXuLy() != null && v.getNguoiXuLy().getChucVu() != null ? vietTat(v.getNguoiXuLy().getChucVu().getTen()) : "LĐ");
            case DA_KY -> v.getSoKyHieu() == null ? (daRaSoatDat(v) ? "Cấp số" : "Rà soát thể thức") : "Ký đóng dấu, phát hành";
            case DA_BAN_HANH -> "Hoàn thành";
            default -> "";
        };
    }

    private static String vietTat(String chucVu) {
        return switch (chucVu) {
            case "Giám đốc" -> "GĐ";
            case "Phó Giám đốc" -> "PGĐ";
            case "Trưởng phòng" -> "TP";
            default -> chucVu;
        };
    }

    private String buocHienTai(VanBan v, boolean daKyChinh) {
        return switch (v.getTrangThai()) {
            case DU_THAO -> "Đang soạn thảo";
            case TRA_LAI -> "Bị trả lại: " + Objects.toString(v.getLyDoTraLai(), "");
            case CHO_KY -> (daKyChinh ? "Đã ký chính, chờ chuyển văn thư – " : "Đang xử lý – ") +
            (v.getNguoiXuLy() != null ? v.getNguoiXuLy().getHoTen() : "");
            case DA_KY -> v.getSoKyHieu() == null
                ? ketQuaRaSoat(v).map(dat -> dat ? "Rà soát thể thức đạt, chờ cấp số" : "Rà soát thể thức không đạt").orElse("Chờ văn thư rà soát thể thức")
                : "Đã cấp số " + v.getSoKyHieu() + ", chờ đóng dấu và phát hành";
            case DA_BAN_HANH -> "Đã phát hành";
            case DA_VAO_SO -> v.getNguoiXuLy() != null
                ? "Đang xử lý – " + v.getNguoiXuLy().getHoTen()
                : daKetThuc(v) ? "Đã kết thúc xử lý" : "Đã vào sổ";
            default -> v.getTrangThai().name();
        };
    }

    /** Văn bản đến đã kết thúc: lượt kết thúc / xử lý lại gần nhất là kết thúc. */
    private boolean daKetThuc(VanBan v) {
        return luanChuyenCua(v)
            .stream()
            .filter(l -> l.getHanhDong() == HanhDongLuanChuyen.KET_THUC || l.getHanhDong() == HanhDongLuanChuyen.XU_LY_LAI)
            .reduce((a, b) -> b)
            .map(l -> l.getHanhDong() == HanhDongLuanChuyen.KET_THUC)
            .orElse(false);
    }

    /** Người đã ký chính; văn bản đến không có lượt ký riêng nên lấy theo văn bản đi gốc. */
    private Optional<NguoiDung> nguoiKyChinhCua(VanBan v, List<TepVanBan> tepCuaV) {
        VanBan goc = v;
        List<TepVanBan> tep = tepCuaV;
        if (v.getHuong() == HuongVanBan.DEN) {
            Long diId = vanBanDiCua(v);
            goc = diId != null ? em.find(VanBan.class, diId) : null;
            tep = goc == null ? List.of() : tepCua(goc);
        }
        return tep.isEmpty()
            ? Optional.empty()
            : nguoiKyCua(tep.get(0)).stream().filter(n -> n.getDaKy() && n.getLoaiKy() == LoaiKy.KY_CHINH).map(NguoiKy::getNguoiDung).findFirst();
    }

    public static String tenLoaiKy(LoaiKy loai) {
        return switch (loai) {
            case KY_NHAY -> "Ký nháy";
            case KY_CHINH -> "Ký chính";
            case KY_DONG_DAU -> "Ký đóng dấu";
        };
    }

    @Transactional
    public ChiTietVanBan chiTiet(Long id) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(id);
        kiemTraDuocXem(v, toi);
        danhDauDaXem(v, toi);
        danhDauDongGuiDaXem(v, toi);
        boolean laNguoiSoan = duocSoan(toi) && toi.equals(v.getNguoiTao()) && dangSoan(v);
        boolean dangGiu = v.getTrangThai() == TrangThaiVanBan.CHO_KY && laLuotCuaToi(v, toi);
        List<TepVanBan> dsTep = tepCua(v);
        List<Tep> tep = new ArrayList<>();
        for (TepVanBan t : dsTep) {
            List<NguoiKy> nk = nguoiKyCua(t);
            LoaiKy luot = null;
            if (dangGiu && coTheKyTep(t, toi)) {
                luot = Optional.ofNullable(tuDongLoaiKy(t, toi)).orElse(LoaiKy.KY_CHINH);
            } else if (v.getTrangThai() == TrangThaiVanBan.DA_KY && v.getSoKyHieu() != null && laLuotCuaToi(v, toi) && !daDongDau(t)) {
                luot = LoaiKy.KY_DONG_DAU;
            }
            List<PhienBanTep> pb = phienBanCua(t);
            Optional<GiaoDichKyNgoai> kyNgoai = kyNgoaiDangCho(t).filter(g -> g.getNguoiDung().equals(toi));
            tep.add(
                new Tep(
                    t.getId(),
                    t.getTenTep(),
                    t.getKichThuoc(),
                    t.getMaBam(),
                    t.getTrangThaiKy(),
                    nk.stream().map(this::nguoiKyTep).toList(),
                    pb
                        .stream()
                        .map(p ->
                            new PhienBan(
                                p.getPhienBan(),
                                p.getNguoiTao() != null ? p.getNguoiTao().getHoTen() : null,
                                p.getTaoLuc(),
                                p.getMaBam(),
                                // chỉ bản mới nhất là "hiện tại" (bản khôi phục trùng tệp với bản cũ vẫn chỉ đánh dấu một dòng)
                                p.getPhienBan() == pb.stream().mapToInt(PhienBanTep::getPhienBan).max().orElse(0)
                            )
                        )
                        .toList(),
                    luot,
                    kyNgoai.map(GiaoDichKyNgoai::getId).orElse(null),
                    kyNgoai.map(GiaoDichKyNgoai::getHanLuc).orElse(null)
                )
            );
        }
        boolean coTheTrinh = (laNguoiSoan && !dsTep.isEmpty()) || dangGiu;
        boolean chuyenVanThu = dangGiu && !dsTep.isEmpty() && daKyChinh(dsTep.get(0));
        boolean vanThuGiu = v.getTrangThai() == TrangThaiVanBan.DA_KY && laLuotCuaToi(v, toi);
        boolean raSoat = vanThuGiu && v.getSoKyHieu() == null;
        boolean capSo = raSoat && daRaSoatDat(v);
        boolean daDongDauTepChinh = !dsTep.isEmpty() && daDongDau(dsTep.get(0));
        boolean dongDau = vanThuGiu && v.getSoKyHieu() != null && dsTep.stream().anyMatch(t -> !daDongDau(t));
        boolean phatHanh = vanThuGiu && v.getSoKyHieu() != null && daDongDauTepChinh;
        boolean laDen = v.getHuong() == HuongVanBan.DEN;
        boolean giuDen = laDen && laLuotCuaToi(v, toi);
        boolean laLanhDao = coVaiTro(toi, AuthoritiesConstants.LANH_DAO);
        boolean coNguoiChuyenDen = luanChuyenCua(v).stream().anyMatch(l -> l.getHanhDong() == HanhDongLuanChuyen.TRINH && toi.equals(l.getNguoiNhan()));
        boolean traLai = dangGiu || (vanThuGiu && !daDongDauTepChinh) || (giuDen && laLanhDao && coNguoiChuyenDen);
        boolean layLai = lanChuyenLayLaiDuoc(v, toi).isPresent();
        boolean dongDauDen = giuDen && coVaiTro(toi, AuthoritiesConstants.VAN_THU) && !dsTep.isEmpty() && !daDongDauDen(dsTep.get(0));
        NguoiDung xuLy = v.getNguoiXuLy();
        Long vanBanDiId = vanBanDiCua(v);
        Optional<NguoiDung> kyChinh = nguoiKyChinhCua(v, dsTep);
        return new ChiTietVanBan(
            v.getId(),
            maVanBan(v),
            v.getHuong(),
            v.getTrichYeu(),
            v.getHinhThuc(),
            v.getDoKhan(),
            Optional.ofNullable(v.getDoMat()).orElse(DoMat.THUONG),
            v.getLinhVuc(),
            v.getHanXuLy(),
            v.getNgayTao(),
            donViSoan(v),
            v.getSo(),
            v.getSoKyHieu(),
            v.getNgayVanBan(),
            v.getTrangThai(),
            v.getLyDoTraLai(),
            v.getCoQuanBanHanh(),
            v.getNgayDen(),
            v.getDonVi() != null ? v.getDonVi().getTen() : null,
            v.getSoVanBan() != null ? v.getSoVanBan().getTen() : null,
            v.getNguoiTao() != null ? v.getNguoiTao().getHoTen() : null,
            vanBanDiId,
            v.getTrangThai() == TrangThaiVanBan.DA_KY ? "Văn thư cơ quan" : xuLy != null ? xuLy.getHoTen() : null,
            v.getTrangThai() == TrangThaiVanBan.DA_KY ? null : xuLy != null && xuLy.getChucVu() != null ? xuLy.getChucVu().getTen() : null,
            kyChinh.map(NguoiDung::getHoTen).orElse(null),
            kyChinh.map(n -> n.getChucVu() != null ? n.getChucVu().getTen() : null).orElse(null),
            tep,
            noiNhanCua(v).stream().map(this::noiNhan).toList(),
            lichSuCua(v).stream().map(this::lichSu).toList(),
            luanChuyenCua(v).stream().map(QuyTrinhVanBanService::luanChuyen).toList(),
            new QuyenThaoTac(laNguoiSoan, coTheTrinh, traLai, phatHanh, laNguoiSoan, chuyenVanThu, capSo, dongDau, layLai, dongDauDen, giuDen, giuDen && laLanhDao, phoiHopChoYKien(v, toi).isPresent(), raSoat, duocXuLyLai(v, toi))
        );
    }

    private List<LuanChuyen> luanChuyenCua(VanBan v) {
        return em
            .createQuery(
                "select l from LuanChuyen l join fetch l.nguoiGui left join fetch l.nguoiNhan where l.vanBan = :v order by l.thoiGian, l.id",
                LuanChuyen.class
            )
            .setParameter("v", v)
            .getResultList();
    }

    private static LuanChuyenDTO luanChuyen(LuanChuyen l) {
        NguoiDung gui = l.getNguoiGui();
        NguoiDung nhan = l.getNguoiNhan();
        return new LuanChuyenDTO(
            l.getId(),
            l.getHanhDong(),
            gui.getHoTen(),
            gui.getChucVu() != null ? gui.getChucVu().getTen() : null,
            nhan != null ? nhan.getHoTen() : null,
            nhan != null && nhan.getChucVu() != null ? nhan.getChucVu().getTen() : null,
            l.getyKien(),
            l.getThoiGian(),
            l.getThoiGianXem(),
            l.getThoiGianXuLy()
        );
    }

    private Long vanBanDiCua(VanBan den) {
        if (den.getHuong() != HuongVanBan.DEN) {
            return null;
        }
        return em
            .createQuery("select d.vanBanDi.id from DonViNhan d where d.vanBanDen = :v", Long.class)
            .setParameter("v", den)
            .getResultStream()
            .findFirst()
            .orElse(null);
    }

    private void kiemTraDuocXem(VanBan v, NguoiDung toi) {
        DonVi cq = coQuanCua(toi);
        if (cq.equals(v.getDonVi())) {
            return;
        }
        long laNoiNhan = em
            .createQuery("select count(d) from DonViNhan d where d.vanBanDi = :v and d.donVi = :cq", Long.class)
            .setParameter("v", v)
            .setParameter("cq", cq)
            .getSingleResult();
        if (laNoiNhan == 0) {
            throw new NghiepVuException("Bạn không có quyền xem văn bản này");
        }
    }

    private static boolean dangSoan(VanBan v) {
        return v.getTrangThai() == TrangThaiVanBan.DU_THAO || v.getTrangThai() == TrangThaiVanBan.TRA_LAI;
    }

    private NguoiKyTep nguoiKyTep(NguoiKy n) {
        NguoiDung nd = n.getNguoiDung();
        return new NguoiKyTep(
            n.getId(),
            nd.getId(),
            nd.getHoTen(),
            nd.getChucVu() != null ? nd.getChucVu().getTen() : null,
            n.getLoaiKy(),
            n.getThuTu(),
            n.getDaKy(),
            n.getThoiGianKy(),
            false
        );
    }

    private NoiNhan noiNhan(DonViNhan d) {
        return new NoiNhan(
            d.getId(),
            d.getDonVi().getId(),
            d.getDonVi().getTen(),
            d.getTrangThai(),
            d.getNgayGui(),
            d.getNgayNhan(),
            d.getKetQuaKiemTra(),
            d.getGhiChu(),
            d.getVanBanDen() != null ? d.getVanBanDen().getId() : null
        );
    }

    private LichSu lichSu(LichSuKy l) {
        TepVanBan t = l.getTepVanBan();
        return new LichSu(
            l.getId(),
            t.getVanBan().getId(),
            t.getVanBan().getTrichYeu(),
            t.getId(),
            t.getTenTep(),
            l.getNguoiDung().getHoTen(),
            l.getLoaiKy(),
            l.getThoiGian(),
            l.getKetQua(),
            l.getThongBao(),
            l.getChungThuSo() != null ? l.getChungThuSo().getSoSerial() : null,
            l.getMaBamTruoc(),
            l.getMaBamSau()
        );
    }

    // =====================================================================
    // Soạn thảo
    // =====================================================================

    public Long soan(SoanVanBan yeuCau) {
        NguoiDung toi = toi();
        if (!duocSoan(toi)) {
            throw new NghiepVuException("Tài khoản chưa được phân quyền soạn văn bản");
        }
        if (yeuCau.trichYeu() == null || yeuCau.trichYeu().isBlank()) {
            throw new NghiepVuException("Chưa nhập trích yếu");
        }
        kiemTraHanXuLy(yeuCau.hanXuLy());
        VanBan v = new VanBan()
            .huong(HuongVanBan.DI)
            .trichYeu(yeuCau.trichYeu().trim())
            .hinhThuc(yeuCau.hinhThuc() != null ? yeuCau.hinhThuc() : tachLoaiVanBan(yeuCau.trichYeu().trim())[0])
            .doKhan(yeuCau.doKhan() != null ? yeuCau.doKhan() : DoKhan.THUONG)
            .doMat(yeuCau.doMat() != null ? yeuCau.doMat() : DoMat.THUONG)
            .linhVuc(yeuCau.linhVuc() == null || yeuCau.linhVuc().isBlank() ? null : yeuCau.linhVuc().trim())
            .hanXuLy(yeuCau.hanXuLy())
            .ngayTao(Instant.now())
            .trangThai(TrangThaiVanBan.DU_THAO)
            .donVi(coQuanCua(toi))
            .nguoiTao(toi)
            .nguoiXuLy(toi);
        em.persist(v);
        return v.getId();
    }

    /** Hạn xử lý không được nằm trong quá khứ (chỉ kiểm tra khi người soạn đặt / đổi hạn). */
    private static void kiemTraHanXuLy(LocalDate han) {
        if (han != null && han.isBefore(LocalDate.now(MUI_GIO))) {
            throw new NghiepVuException("Hạn xử lý không được trước ngày hiện tại");
        }
    }

    public void suaTrichYeu(Long vanBanId, SoanVanBan yeuCau) {
        VanBan v = vanBanDangSoanCuaToi(vanBanId);
        if (yeuCau.trichYeu() == null || yeuCau.trichYeu().isBlank()) {
            throw new NghiepVuException("Chưa nhập trích yếu");
        }
        v.setTrichYeu(yeuCau.trichYeu().trim());
        if (yeuCau.hinhThuc() != null) {
            v.setHinhThuc(yeuCau.hinhThuc());
        }
        if (yeuCau.doKhan() != null) {
            v.setDoKhan(yeuCau.doKhan());
        }
        if (yeuCau.doMat() != null) {
            v.setDoMat(yeuCau.doMat());
        }
        v.setLinhVuc(yeuCau.linhVuc() == null || yeuCau.linhVuc().isBlank() ? null : yeuCau.linhVuc().trim());
        if (!Objects.equals(v.getHanXuLy(), yeuCau.hanXuLy())) {
            kiemTraHanXuLy(yeuCau.hanXuLy());
        }
        v.setHanXuLy(yeuCau.hanXuLy());
    }

    public Long taiLenTep(Long vanBanId, String tenTep, byte[] noiDung) {
        VanBan v = vanBanDangSoanCuaToi(vanBanId);
        try (PDDocument doc = Loader.loadPDF(noiDung)) {
            if (doc.getNumberOfPages() == 0) {
                throw new NghiepVuException("Tệp PDF không có trang nào");
            }
        } catch (IOException e) {
            throw new NghiepVuException("Tệp " + tenTep + " không phải PDF hợp lệ");
        }
        return themTep(v, tenTep, noiDung, toi()).getId();
    }

    /** Sinh dự thảo PDF theo mẫu có sẵn họ tên người ký chính, để demo không cần chuẩn bị tệp. */
    public Long sinhTepMau(Long vanBanId, Long nguoiKyChinhId) {
        VanBan v = vanBanDangSoanCuaToi(vanBanId);
        NguoiDung ky = em.find(NguoiDung.class, nguoiKyChinhId);
        if (ky == null || !duocChonKy(ky, v.getDonVi())) {
            throw new NghiepVuException("Hãy chọn lãnh đạo có tài khoản hoạt động trong cơ quan");
        }
        byte[] pdf = taoPdfMau(v, ky, List.of());
        return themTep(v, tenTepTuTrichYeu(v.getTrichYeu()), pdf, toi()).getId();
    }

    /** Viết thường chữ cái đầu để ghép sau "về việc"; giữ nguyên nếu từ đầu là chữ viết tắt (VD: "UBND", "CNTT"). */
    static String thuongChuDau(String s) {
        if (s.isEmpty() || (s.length() > 1 && Character.isUpperCase(s.charAt(1)))) {
            return s;
        }
        return s.substring(0, 1).toLowerCase(Locale.ROOT) + s.substring(1);
    }

    public byte[] taoPdfMau(VanBan v, NguoiDung nguoiKyChinh, List<String> noiNhanThem) {
        DonVi cq = v.getDonVi();
        String[] loai = tachLoaiVanBan(v.getTrichYeu());
        List<String> chucDanh = new ArrayList<>();
        ChucVu cv = nguoiKyChinh.getChucVu();
        String tenCv = cv != null ? cv.getTen() : "Thủ trưởng";
        if (cv == null || cv.getCapBac() <= 1) {
            chucDanh.add(tenCv);
        } else if (cv.getCapBac() == 2) {
            chucDanh.add("KT. Giám đốc");
            chucDanh.add(tenCv);
        } else {
            chucDanh.add("TL. Giám đốc");
            chucDanh.add(tenCv);
        }
        List<String> noiNhan = new ArrayList<>(noiNhanThem);
        noiNhan.add("Giám đốc, các Phó Giám đốc Sở;");
        noiNhan.add("Các phòng, đơn vị thuộc Sở;");
        noiNhan.add("Lưu: VT, " + (nguoiKyChinh.getDonVi() != null ? nguoiKyChinh.getDonVi().getMa() : "VP") + ".");
        String noiDung = thuongChuDau(loai[1]);
        VanBanMauPdf.NoiDung nd = new VanBanMauPdf.NoiDung(
            cq.getParent() == null ? "UBND tỉnh An Bình" : coQuan(cq).getTen(),
            cq.getTen(),
            loai[2] + "-" + cq.getMa(),
            "An Bình",
            loai[0],
            loai[1],
            List.of(
                "Căn cứ chức năng, nhiệm vụ được giao và tình hình thực tế tại cơ quan, " + cq.getTen() + " ban hành văn bản về việc " + noiDung + ".",
                "1. Mục đích: thống nhất cách thức tổ chức thực hiện, phân công trách nhiệm cụ thể cho từng phòng, đơn vị; bảo đảm tiến độ, chất lượng và tiết kiệm.",
                "2. Yêu cầu: các phòng, đơn vị chủ động xây dựng kế hoạch chi tiết, bố trí nhân lực, kinh phí; định kỳ báo cáo kết quả thực hiện về Văn phòng Sở để tổng hợp.",
                "3. Tổ chức thực hiện: giao Văn phòng Sở theo dõi, đôn đốc; trong quá trình thực hiện nếu có vướng mắc, các đơn vị phản ánh kịp thời để xem xét, giải quyết"
            ),
            noiNhan,
            chucDanh,
            nguoiKyChinh.getHoTen()
        );
        try {
            return new VanBanMauPdf(tepFont).tao(nd);
        } catch (IOException e) {
            throw new NghiepVuException("Không sinh được tệp mẫu: " + e.getMessage());
        }
    }

    /** Tách "Kế hoạch triển khai..." thành {loại, nội dung trích yếu, mã loại}. */
    private static String[] tachLoaiVanBan(String trichYeu) {
        String[][] loai = {
            { "Kế hoạch", "KH" },
            { "Báo cáo", "BC" },
            { "Quyết định", "QĐ" },
            { "Thông báo", "TB" },
            { "Tờ trình", "TTr" },
            { "Chương trình", "CTr" },
        };
        for (String[] l : loai) {
            if (trichYeu.regionMatches(true, 0, l[0], 0, l[0].length()) && trichYeu.length() > l[0].length() + 1) {
                String conLai = trichYeu.substring(l[0].length()).trim();
                return new String[] { l[0], conLai.substring(0, 1).toUpperCase(Locale.ROOT) + conLai.substring(1), l[1] };
            }
        }
        String vv = trichYeu.toLowerCase(Locale.ROOT).startsWith("v/v") ? trichYeu : "V/v " + thuongChuDau(trichYeu);
        return new String[] { "Công văn", vv, "CV" };
    }

    private static String tenTepTuTrichYeu(String trichYeu) {
        String khongDau = java.text.Normalizer.normalize(trichYeu, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .replaceAll("[^A-Za-z0-9]+", "-")
            .replaceAll("(^-|-$)", "");
        if (khongDau.length() > 60) {
            // cắt ở ranh giới từ (dấu "-") để không cụt giữa chữ/số, VD "nam-2027" thành "nam-202"
            int cat = khongDau.lastIndexOf('-', 60);
            khongDau = khongDau.substring(0, cat > 30 ? cat : 60);
        }
        return khongDau + ".pdf";
    }

    public TepVanBan themTep(VanBan v, String tenTep, byte[] noiDung, NguoiDung nguoiTao) {
        String duongDan = luuTru.luu(v.getId(), noiDung);
        String maBam = LuuTruTepService.sha256(noiDung);
        TepVanBan t = new TepVanBan()
            .tenTep(tenTep)
            .duongDan(duongDan)
            .kichThuoc((long) noiDung.length)
            .maBam(maBam)
            .trangThaiKy(TrangThaiKyTep.CHUA_KY)
            .vanBan(v);
        em.persist(t);
        em.persist(new PhienBanTep().phienBan(1).duongDan(duongDan).maBam(maBam).taoLuc(Instant.now()).tepVanBan(t).nguoiTao(nguoiTao));
        return t;
    }

    public void xoaTep(Long tepId) {
        TepVanBan t = timTep(tepId);
        vanBanDangSoanCuaToi(t.getVanBan().getId());
        long daKy = em.createQuery("select count(l) from LichSuKy l where l.tepVanBan = :t", Long.class).setParameter("t", t).getSingleResult();
        if (daKy > 0) {
            throw new NghiepVuException("Tệp đã có lịch sử ký, không xóa được; hãy khôi phục phiên bản gốc");
        }
        em.createQuery("delete from NguoiKy n where n.tepVanBan = :t").setParameter("t", t).executeUpdate();
        em.createQuery("delete from PhienBanTep p where p.tepVanBan = :t").setParameter("t", t).executeUpdate();
        em.remove(t);
    }

    // =====================================================================
    // Chuyển xử lý: trình lãnh đạo, chuyển tiếp, chuyển văn thư, trả lại
    // =====================================================================

    /**
     * Trình lãnh đạo. Người soạn trình dự thảo (bắt đầu một vòng ký mới), hoặc lãnh đạo đang giữ văn bản
     * chuyển tiếp lên lãnh đạo khác (thường sau khi đã ký nháy). Người nhận trở thành người xử lý hiện tại.
     */
    public void trinh(Long vanBanId, ChuyenXuLy yeuCau) {
        trinh(timVanBan(vanBanId), toi(), yeuCau);
    }

    public void trinh(VanBan v, NguoiDung gui, ChuyenXuLy yeuCau) {
        boolean tuDuThao = dangSoan(v) && gui.equals(v.getNguoiTao()) && duocSoan(gui);
        boolean chuyenTiep = v.getTrangThai() == TrangThaiVanBan.CHO_KY && laLuotCuaToi(v, gui);
        if (!tuDuThao && !chuyenTiep) {
            throw new NghiepVuException("Bạn không phải người đang xử lý văn bản này");
        }
        NguoiDung nhan = yeuCau == null || yeuCau.nguoiNhanId() == null ? null : em.find(NguoiDung.class, yeuCau.nguoiNhanId());
        if (nhan == null || !duocChonKy(nhan, v.getDonVi())) {
            throw new NghiepVuException("Hãy chọn lãnh đạo có tài khoản hoạt động trong cơ quan");
        }
        if (nhan.equals(gui)) {
            throw new NghiepVuException("Không thể trình cho chính mình");
        }
        if (tuDuThao) {
            List<TepVanBan> tep = tepCua(v);
            if (tep.isEmpty()) {
                throw new NghiepVuException("Văn bản chưa có tệp đính kèm");
            }
            for (TepVanBan t : tep) {
                if (t.getTrangThaiKy() != TrangThaiKyTep.CHUA_KY) {
                    throw new NghiepVuException(
                        "Tệp " + t.getTenTep() + " còn chữ ký của lần trình trước; hãy khôi phục phiên bản gốc hoặc tải tệp mới"
                    );
                }
                // vòng ký mới: xóa các lượt ký của lần trình trước
                em.createQuery("delete from NguoiKy n where n.tepVanBan = :t").setParameter("t", t).executeUpdate();
            }
            v.setTrangThai(TrangThaiVanBan.CHO_KY);
            v.setLyDoTraLai(null);
        }
        v.setNguoiXuLy(nhan);
        ghiLuanChuyen(v, HanhDongLuanChuyen.TRINH, gui, nhan, yeuCau.yKien());
        ghiDongGui(v, gui, yeuCau, nhan);
    }

    /** Lãnh đạo đã ký chính chuyển văn thư để cấp số, đóng dấu, phát hành. */
    public void chuyenVanThu(Long vanBanId, ChuyenXuLy yeuCau) {
        chuyenVanThu(timVanBan(vanBanId), toi(), yeuCau);
    }

    public void chuyenVanThu(VanBan v, NguoiDung gui, ChuyenXuLy yeuCau) {
        if (v.getTrangThai() != TrangThaiVanBan.CHO_KY || !laLuotCuaToi(v, gui)) {
            throw new NghiepVuException("Bạn không phải người đang xử lý văn bản này");
        }
        List<TepVanBan> tep = tepCua(v);
        if (tep.isEmpty() || !daKyChinh(tep.get(0))) {
            throw new NghiepVuException("Tệp chính chưa có chữ ký chính, chưa thể chuyển văn thư");
        }
        NguoiDung nhan = yeuCau != null && yeuCau.nguoiNhanId() != null ? em.find(NguoiDung.class, yeuCau.nguoiNhanId()) : null;
        if (nhan != null && (!coVaiTro(nhan, AuthoritiesConstants.VAN_THU) || !v.getDonVi().equals(coQuan(nhan.getDonVi())))) {
            throw new NghiepVuException("Người nhận phải là văn thư của cơ quan");
        }
        v.setTrangThai(TrangThaiVanBan.DA_KY);
        v.setNguoiXuLy(nhan);
        ghiLuanChuyen(v, HanhDongLuanChuyen.CHUYEN_VAN_THU, gui, nhan, yeuCau != null ? yeuCau.yKien() : null);
        ghiDongGui(v, gui, yeuCau, nhan);
    }

    private void ghiLuanChuyen(VanBan v, HanhDongLuanChuyen hanhDong, NguoiDung gui, NguoiDung nhan, String yKien) {
        Instant bayGio = Instant.now();
        for (LuanChuyen l : luanChuyenCua(v)) {
            if (l.getThoiGianXuLy() == null && laLanChuyenToi(l, gui)) {
                if (l.getThoiGianXem() == null) {
                    l.setThoiGianXem(bayGio);
                }
                l.setThoiGianXuLy(bayGio);
            }
        }
        em.persist(
            new LuanChuyen()
                .hanhDong(hanhDong)
                .yKien(yKien == null || yKien.isBlank() ? null : yKien.trim())
                .thoiGian(Instant.now())
                .vanBan(v)
                .nguoiGui(gui)
                .nguoiNhan(nhan)
        );
    }

    /** Văn thư và lãnh đạo dùng để chọn người nhận khi trình / chuyển. */
    @Transactional(readOnly = true)
    public List<CanBo> vanThuCoQuan() {
        DonVi cq = coQuanCua(toi());
        return em
            .createQuery("select n from NguoiDung n join fetch n.user left join fetch n.donVi left join fetch n.chucVu", NguoiDung.class)
            .getResultList()
            .stream()
            .filter(n -> coVaiTro(n, AuthoritiesConstants.VAN_THU) && n.getUser().isActivated() && cq.equals(coQuan(n.getDonVi())))
            .map(this::canBo)
            .toList();
    }

    private static boolean daKyChinh(List<NguoiKy> ds) {
        return ds.stream().anyMatch(n -> n.getDaKy() && n.getLoaiKy() == LoaiKy.KY_CHINH);
    }

    private boolean daKyChinh(TepVanBan t) {
        return daKyChinh(nguoiKyCua(t));
    }

    /** Một người ký một lần trên mỗi tệp trong một vòng; tệp đã có ký chính thì không ký thêm. */
    private boolean coTheKyTep(TepVanBan t, NguoiDung nd) {
        List<NguoiKy> ds = nguoiKyCua(t);
        return !daKyChinh(ds) && ds.stream().noneMatch(n -> n.getDaKy() && n.getNguoiDung().equals(nd));
    }

    /**
     * Quy tắc chọn loại ký: thấy họ tên người ký trên văn bản thì ký chính tại đó; không thấy thì
     * ký nháy vào dấu "./." kết thúc nội dung; không thấy cả hai thì trả null để người dùng tự chọn vị trí.
     */
    private LoaiKy tuDongLoaiKy(byte[] pdf, String hoTen) {
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            if (timViTri.coHoTen(doc, hoTen)) {
                return LoaiKy.KY_CHINH;
            }
            return timViTri.timViTri(doc, LoaiChuKy.KY_NHAY, hoTen).isPresent() ? LoaiKy.KY_NHAY : null;
        } catch (IOException e) {
            return null;
        }
    }

    private LoaiKy tuDongLoaiKy(TepVanBan t, NguoiDung nd) {
        return tuDongLoaiKy(luuTru.doc(t.getDuongDan()), nd.getHoTen());
    }

    public void khoiPhuc(Long tepId, int phienBan) {
        TepVanBan t = timTep(tepId);
        vanBanDangSoanCuaToi(t.getVanBan().getId());
        List<PhienBanTep> ds = phienBanCua(t);
        PhienBanTep cu = ds
            .stream()
            .filter(p -> p.getPhienBan() == phienBan)
            .findFirst()
            .orElseThrow(() -> new NghiepVuException("Không có phiên bản " + phienBan));
        byte[] noiDung = luuTru.doc(cu.getDuongDan());
        int soChuKy;
        try (PDDocument doc = Loader.loadPDF(noiDung)) {
            soChuKy = doc.getSignatureDictionaries().size();
        } catch (IOException e) {
            throw new NghiepVuException("Không đọc được phiên bản " + phienBan);
        }
        int moi = ds.stream().mapToInt(PhienBanTep::getPhienBan).max().orElse(0) + 1;
        em.persist(new PhienBanTep().phienBan(moi).duongDan(cu.getDuongDan()).maBam(cu.getMaBam()).taoLuc(Instant.now()).tepVanBan(t).nguoiTao(toi()));
        t.setDuongDan(cu.getDuongDan());
        t.setMaBam(cu.getMaBam());
        t.setKichThuoc((long) noiDung.length);
        t.setTrangThaiKy(soChuKy == 0 ? TrangThaiKyTep.CHUA_KY : TrangThaiKyTep.DANG_KY);
    }

    // =====================================================================
    // Ký số
    // =====================================================================

    @Transactional(readOnly = true)
    public List<ChoKy> choToiKy() {
        NguoiDung toi = toi();
        List<ChoKy> ketQua = new ArrayList<>();
        for (VanBan v : vanBanChoToiKy(toi)) {
            for (TepVanBan t : tepCua(v)) {
                if (coTheKyTep(t, toi)) {
                    List<LuanChuyen> lc = luanChuyenCua(v);
                    ketQua.add(
                        new ChoKy(
                            t.getId(),
                            t.getTenTep(),
                            v.getId(),
                            v.getTrichYeu(),
                            v.getNguoiTao() != null ? v.getNguoiTao().getHoTen() : null,
                            tuDongLoaiKy(t, toi),
                            lc.isEmpty() ? null : lc.get(lc.size() - 1).getThoiGian()
                        )
                    );
                }
            }
        }
        return ketQua;
    }

    /** Người dùng hiện tại ký một tệp của văn bản đang ở mình. */
    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu ky(Long tepId, YeuCauKy yeuCau) {
        return ky(tepId, toi(), yeuCau);
    }

    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu ky(Long tepId, NguoiDung nguoiKy) {
        return ky(tepId, nguoiKy, null);
    }

    /** yeuCau: vị trí tự chọn (kéo khung) và ô tích "Ký nháy"; null thì vị trí tự động, loại ký theo chức vụ. */
    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu ky(Long tepId, NguoiDung nguoiKy, YeuCauKy yeuCau) {
        TepVanBan t = em.find(TepVanBan.class, tepId, LockModeType.PESSIMISTIC_WRITE);
        if (t == null) {
            throw new NghiepVuException("Không tìm thấy tệp");
        }
        VanBan v = t.getVanBan();
        if (!duocChonKy(nguoiKy, v.getDonVi())) {
            throw new NghiepVuException("Chỉ lãnh đạo của cơ quan được ký văn bản này");
        }
        if (v.getTrangThai() != TrangThaiVanBan.CHO_KY) {
            throw new NghiepVuException("Văn bản không ở trạng thái chờ ký");
        }
        if (!nguoiKy.equals(v.getNguoiXuLy())) {
            throw new NghiepVuException(
                "Văn bản đang ở " + (v.getNguoiXuLy() != null ? v.getNguoiXuLy().getHoTen() : "người khác") + ", bạn chưa thể ký"
            );
        }
        List<NguoiKy> ds = nguoiKyCua(t);
        if (daKyChinh(ds)) {
            throw new NghiepVuException("Tệp đã có chữ ký chính, không ký thêm được");
        }
        if (ds.stream().anyMatch(n -> n.getDaKy() && n.getNguoiDung().equals(nguoiKy))) {
            throw new NghiepVuException("Bạn đã ký tệp này");
        }
        if (kyNgoaiDangCho(t).isPresent()) {
            throw new NghiepVuException("Tệp đang chờ ký bằng VNPT SmartCA (ký ngoài hệ thống) – tải lên bản đã ký hoặc hủy giao dịch trước");
        }
        boolean chonViTri = yeuCau != null && yeuCau.trang() != null && yeuCau.x() != null && yeuCau.y() != null;
        LoaiKy loai = yeuCau != null && yeuCau.kyNhay() != null
            ? (yeuCau.kyNhay() ? LoaiKy.KY_NHAY : LoaiKy.KY_CHINH)
            : tuDongLoaiKy(luuTru.doc(t.getDuongDan()), nguoiKy.getHoTen());
        if (loai == null) {
            if (!chonViTri) {
                throw new NghiepVuException(
                    "Không tìm thấy họ tên của bạn hay dấu \"./.\" trên văn bản – hãy tích \"Chọn vị trí ký số\" rồi kéo khung tới chỗ cần ký"
                );
            }
            loai = LoaiKy.KY_CHINH;
        }

        DonVi cq = coQuanCua(nguoiKy);
        ThongTinHienThi hienThi = loai == LoaiKy.KY_NHAY
            ? new ThongTinHienThi(nguoiKy.getHoTen(), null, null, "Ký nháy")
            : new ThongTinHienThi(nguoiKy.getHoTen(), nguoiKy.getChucVu() != null ? nguoiKy.getChucVu().getTen() : null, cq.getTen(), "Ký ban hành");
        LichSuKy ls = kyVaoTep(t, nguoiKy, loai, nguoiKy.getHoTen(), hienThi, yeuCau);

        em.persist(
            new NguoiKy()
                .loaiKy(loai)
                .thuTu(ds.size() + 1)
                .daKy(true)
                .thoiGianThietLap(ls.getThoiGian())
                .thoiGianKy(ls.getThoiGian())
                .tepVanBan(t)
                .nguoiDung(nguoiKy)
        );
        t.setTrangThaiKy(loai == LoaiKy.KY_CHINH ? TrangThaiKyTep.DA_KY_DU : TrangThaiKyTep.DANG_KY);
        return lichSu(ls);
    }

    /**
     * Ký một lượt vào tệp: đọc chứng thư .p12 của người ký, tìm vị trí ký trên trang, nhúng chữ ký (nối thêm),
     * tự kiểm tra lại chữ ký vừa ký, lưu thành phiên bản mới và ghi lịch sử. Lỗi được ghi lịch sử "thất bại".
     */
    private LichSuKy kyVaoTep(
        TepVanBan t,
        NguoiDung nguoiKy,
        LoaiKy loai,
        String hoTenTrenVanBan,
        ThongTinHienThi hienThi,
        YeuCauKy viTriChon
    ) {
        return kyVaoTep(t, nguoiKy, loai, hoTenTrenVanBan, hienThi, viTriChon, List.of());
    }

    private LichSuKy kyVaoTep(
        TepVanBan t,
        NguoiDung nguoiKy,
        LoaiKy loai,
        String hoTenTrenVanBan,
        ThongTinHienThi hienThi,
        YeuCauKy viTriChon,
        List<PdfSigner.ChuDien> dien
    ) {
        Instant bayGio = Instant.now();
        LichSuKy ls = new LichSuKy().loaiKy(loai).thoiGian(bayGio).maBamTruoc(t.getMaBam()).tepVanBan(t).nguoiDung(nguoiKy);
        try {
            ChungThuSo ct = chungThuHieuLuc(nguoiKy)
                .filter(c -> !laChungThuNgoai(c))
                .orElseThrow(() ->
                    new NghiepVuException(
                        chungThuHieuLuc(nguoiKy).isPresent()
                            ? nguoiKy.getHoTen() + " ký bằng VNPT SmartCA – dùng chức năng \"Ký bằng VNPT SmartCA\" (tải về, ký trên ứng dụng, tải lên)"
                            : nguoiKy.getHoTen() + " chưa có chứng thư số còn hiệu lực"
                    )
                );
            ls.setChungThuSo(ct);
            byte[] pdf = luuTru.doc(t.getDuongDan());
            if (!LuuTruTepService.sha256(pdf).equals(t.getMaBam())) {
                throw new NghiepVuException("Tệp trên máy chủ không khớp mã băm đã lưu (có thể đã bị thay đổi ngoài hệ thống)");
            }
            KhoaKy khoa = KhoaKy.docTepP12(luuTru.giaiDuongDan(ct.getDuongDanTep()), ct.getMatKhauTep().toCharArray());
            ViTriKy viTri = viTriKy(pdf, loai, hoTenTrenVanBan).viTri();
            if (viTriChon != null && viTriChon.trang() != null && viTriChon.x() != null && viTriChon.y() != null) {
                viTri = new ViTriKy(viTriChon.trang(), viTriChon.x(), viTriChon.y(), viTri.rong(), viTri.cao());
            }
            byte[] daKy = pdfSigner.ky(pdf, viTri, hienThi, new P12KySoProvider(khoa), ZonedDateTime.ofInstant(bayGio, MUI_GIO), dien);

            List<KetQuaChuKy> kiemTra = new ChuKyVerifier(khoa.chuoiChungThu()[khoa.chuoiChungThu().length - 1]).kiemTra(daKy);
            KetQuaChuKy cuoi = kiemTra.get(kiemTra.size() - 1);
            if (!cuoi.toanVen() || !cuoi.phuToanTep()) {
                throw new NghiepVuException("Chữ ký vừa tạo không vượt qua bước tự kiểm tra");
            }

            String duongDan = luuTru.luu(t.getVanBan().getId(), daKy);
            String maBam = LuuTruTepService.sha256(daKy);
            int phienBan = phienBanCua(t).stream().mapToInt(PhienBanTep::getPhienBan).max().orElse(0) + 1;
            em.persist(new PhienBanTep().phienBan(phienBan).duongDan(duongDan).maBam(maBam).taoLuc(bayGio).tepVanBan(t).nguoiTao(nguoiKy));
            t.setDuongDan(duongDan);
            t.setMaBam(maBam);
            t.setKichThuoc((long) daKy.length);

            ls.setMaBamSau(maBam);
            ls.setKetQua(KetQuaKy.THANH_CONG);
            ls.setThongBao(tenLoaiKy(loai) + " thành công, trang " + (viTri.trang() + 1) + ", tạo phiên bản " + phienBan);
            em.persist(ls);
            return ls;
        } catch (NghiepVuException e) {
            ghiThatBai(ls, e.getMessage());
            throw e;
        } catch (IOException | GeneralSecurityException | RuntimeException e) {
            LOG.warn("Ký số thất bại trên tệp {}: {}", t.getId(), e.toString());
            ghiThatBai(ls, "Lỗi kỹ thuật: " + e.getMessage());
            throw new NghiepVuException("Ký số thất bại: " + e.getMessage());
        }
    }

    private void ghiThatBai(LichSuKy ls, String thongBao) {
        ls.setKetQua(KetQuaKy.THAT_BAI);
        ls.setThongBao(thongBao);
        em.persist(ls);
    }

    private record KetQuaViTri(ViTriKy viTri, boolean timThay, int soTrang, PDRectangle khoTrang) {}

    private KetQuaViTri viTriKy(byte[] pdf, LoaiKy loai, String hoTen) throws IOException {
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            Optional<ViTriKy> tim = hoTen == null ? Optional.empty() : switch (loai) {
                case KY_NHAY -> timViTri.timViTri(doc, LoaiChuKy.KY_NHAY, hoTen);
                case KY_CHINH -> timViTri.timViTri(doc, LoaiChuKy.KY_CHINH, hoTen);
                // dấu trùm lên chữ ký chính: ưu tiên ô chữ ký thật (kể cả khi người ký tự kéo vị trí), sau đó mới tìm họ tên trên văn bản
                case KY_DONG_DAU -> oChuKyCua(doc, hoTen)
                    .or(() -> {
                        try {
                            return timViTri.timViTri(doc, LoaiChuKy.KY_CHINH, hoTen);
                        } catch (IOException e) {
                            return Optional.empty();
                        }
                    })
                    .map(ViTriKyFinder::khungDongDau);
            };
            ViTriKy viTri;
            if (tim.isPresent()) {
                viTri = tim.get();
            } else {
                // Không tìm thấy mốc trên văn bản: đề xuất góc dưới bên phải trang cuối, người dùng có thể kéo lại
                int trang = doc.getNumberOfPages() - 1;
                PDRectangle kho = doc.getPage(trang).getMediaBox();
                float rong = loai == LoaiKy.KY_NHAY ? ViTriKyFinder.RONG_KY_NHAY : ViTriKyFinder.RONG_KY_CHINH;
                float cao = loai == LoaiKy.KY_NHAY ? ViTriKyFinder.CAO_KY_NHAY : ViTriKyFinder.CAO_KY_CHINH;
                ViTriKy goc = new ViTriKy(trang, kho.getWidth() - 50 - rong, 60, rong, cao);
                viTri = loai == LoaiKy.KY_DONG_DAU ? ViTriKyFinder.khungDongDau(goc) : goc;
            }
            if (loai != LoaiKy.KY_DONG_DAU) {
                viTri = tranhChuKyCu(doc, viTri, loai == LoaiKy.KY_NHAY);
            }
            return new KetQuaViTri(viTri, tim.isPresent(), doc.getNumberOfPages(), doc.getPage(viTri.trang()).getMediaBox());
        }
    }

    /** Vị trí ô chữ ký (widget) gần nhất của một người ký trên tệp, theo tên ghi trong chữ ký. */
    private static Optional<ViTriKy> oChuKyCua(PDDocument doc, String hoTen) {
        PDAcroForm form = doc.getDocumentCatalog().getAcroForm(null);
        if (form == null || hoTen == null) {
            return Optional.empty();
        }
        ViTriKy tim = null;
        for (PDField truong : form.getFieldTree()) {
            if (truong instanceof PDSignatureField chuKy && chuKy.getSignature() != null && hoTen.equals(chuKy.getSignature().getName())) {
                for (PDAnnotationWidget w : chuKy.getWidgets()) {
                    PDRectangle r = w.getRectangle();
                    int trang = w.getPage() == null ? -1 : doc.getPages().indexOf(w.getPage());
                    if (r != null && trang >= 0 && r.getWidth() > 0) {
                        tim = new ViTriKy(trang, r.getLowerLeftX(), r.getLowerLeftY(), r.getWidth(), r.getHeight());
                    }
                }
            }
        }
        return Optional.ofNullable(tim);
    }

    /** Nhiều người cùng ký nháy: dời khung xuống dưới cho tới khi không đè lên chữ ký đã có trên trang. */
    /** Đã có chữ ký trên chỗ đó: ký nháy đặt cạnh, lệch sang phải chữ ký trước (hết chỗ thì xuống hàng); ký chính dời xuống. */
    private static ViTriKy tranhChuKyCu(PDDocument doc, ViTriKy viTri, boolean kyNhay) {
        PDAcroForm form = doc.getDocumentCatalog().getAcroForm(null);
        if (form == null) {
            return viTri;
        }
        PDPage trang = doc.getPage(viTri.trang());
        List<PDRectangle> daCo = new ArrayList<>();
        for (PDField truong : form.getFieldTree()) {
            if (truong instanceof PDSignatureField chuKy) {
                for (PDAnnotationWidget w : chuKy.getWidgets()) {
                    if ((w.getPage() == null || w.getPage().getCOSObject() == trang.getCOSObject()) && w.getRectangle() != null) {
                        daCo.add(w.getRectangle());
                    }
                }
            }
        }
        ViTriKy k = viTri;
        for (int i = 0; i < 6; i++) {
            ViTriKy dangXet = k;
            if (daCo.stream().noneMatch(r -> giaoNhau(r, dangXet))) {
                break;
            }
            float rongTrang = trang.getMediaBox().getWidth();
            if (kyNhay && k.x() + 2 * k.rong() + 4 <= rongTrang - 18) {
                k = new ViTriKy(k.trang(), k.x() + k.rong() + 4, k.y(), k.rong(), k.cao());
            } else {
                k = new ViTriKy(k.trang(), kyNhay ? viTri.x() : k.x(), k.y() - k.cao() - 4, k.rong(), k.cao());
            }
        }
        return k;
    }

    private static boolean giaoNhau(PDRectangle r, ViTriKy k) {
        return (
            r.getLowerLeftX() < k.x() + k.rong() &&
            k.x() < r.getUpperRightX() &&
            r.getLowerLeftY() < k.y() + k.cao() &&
            k.y() < r.getUpperRightY()
        );
    }

    /** Vị trí ký sẽ dùng cho lượt của người dùng hiện tại trên tệp (popup ký vẽ khung nét đứt tại đây). */
    @Transactional(readOnly = true)
    public ViTriKyDTO viTriKyDuKien(Long tepId, Boolean kyNhay) {
        NguoiDung toi = toi();
        TepVanBan t = timTep(tepId);
        kiemTraDuocXem(t.getVanBan(), toi);
        if (t.getVanBan().getHuong() == HuongVanBan.DEN) {
            return viTriDauDen(t);
        }
        List<NguoiKy> ds = nguoiKyCua(t);
        LoaiKy loaiTuDong = kyNhay == null ? tuDongLoaiKy(t, toi) : (kyNhay ? LoaiKy.KY_NHAY : LoaiKy.KY_CHINH);
        LoaiKy loai = t.getVanBan().getTrangThai() == TrangThaiVanBan.DA_KY
            ? LoaiKy.KY_DONG_DAU
            : Optional.ofNullable(loaiTuDong).orElse(LoaiKy.KY_CHINH);
        String hoTen = loai == LoaiKy.KY_DONG_DAU
            ? ds.stream().filter(n -> n.getLoaiKy() == LoaiKy.KY_CHINH).map(n -> n.getNguoiDung().getHoTen()).findFirst().orElse(null)
            : toi.getHoTen();
        try {
            KetQuaViTri kq = viTriKy(luuTru.doc(t.getDuongDan()), loai, hoTen);
            ViTriKy v = kq.viTri();
            String moTa;
            if (!kq.timThay()) {
                moTa = loai == LoaiKy.KY_DONG_DAU
                    ? "Không thấy chữ ký chính – đóng dấu treo ở góc dưới trang cuối, có thể kéo khung"
                    : "Không thấy họ tên của bạn hay dấu \"./.\" – kéo khung tới chỗ cần ký (nhấp đúp để chuyển sang trang đang xem) rồi bấm Ký";
            } else {
                moTa = switch (loai) {
                    case KY_NHAY -> "Ký nháy: đã tìm thấy dấu \"./.\" kết thúc nội dung ở trang " + (v.trang() + 1);
                    case KY_CHINH -> "Ký chính: đã tìm thấy họ tên người ký ở trang " + (v.trang() + 1);
                    case KY_DONG_DAU -> "Đóng dấu: trùm 1/3 chữ ký chính về bên trái, trang " + (v.trang() + 1);
                };
            }
            return new ViTriKyDTO(
                v.trang(),
                kq.soTrang(),
                kq.khoTrang().getWidth(),
                kq.khoTrang().getHeight(),
                v.x(),
                v.y(),
                v.rong(),
                v.cao(),
                kq.timThay(),
                moTa,
                loai
            );
        } catch (IOException e) {
            throw new NghiepVuException("Không đọc được tệp: " + e.getMessage());
        }
    }

    /** Ảnh PNG một trang của phiên bản hiện tại (để xem trước vị trí ký trong popup). */
    @Transactional(readOnly = true)
    public byte[] anhTrang(Long tepId, int trang) {
        TepVanBan t = timTep(tepId);
        kiemTraDuocXem(t.getVanBan(), toi());
        try (PDDocument doc = Loader.loadPDF(luuTru.doc(t.getDuongDan()))) {
            if (trang < 0 || trang >= doc.getNumberOfPages()) {
                throw new NghiepVuException("Trang không tồn tại");
            }
            java.awt.image.BufferedImage anh = new PDFRenderer(doc).renderImageWithDPI(trang, 110);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(anh, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new NghiepVuException("Không dựng được ảnh trang: " + e.getMessage());
        }
    }

    /**
     * Trả lại người đã chuyển văn bản đến mình (theo nhật ký luân chuyển). Về tới người soạn thì văn bản
     * chuyển trạng thái "Bị trả lại"; trả về một lãnh đạo thì văn bản vẫn chờ ký ở lãnh đạo đó.
     */
    public void traLai(Long vanBanId, String lyDo) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(vanBanId);
        if (!laLuotCuaToi(v, toi)) {
            throw new NghiepVuException("Chỉ người đang xử lý văn bản mới được trả lại");
        }
        if (lyDo == null || lyDo.isBlank()) {
            throw new NghiepVuException("Chưa nhập lý do trả lại");
        }
        traLaiNguoiGui(v, toi, lyDo);
    }

    /** Trả văn bản về người đã chuyển đến tôi (văn thư: người chuyển văn thư; lãnh đạo: người trình). */
    private void traLaiNguoiGui(VanBan v, NguoiDung toi, String lyDo) {
        List<LuanChuyen> lc = luanChuyenCua(v);
        NguoiDung nguoiGui = null;
        for (int i = lc.size() - 1; i >= 0; i--) {
            LuanChuyen l = lc.get(i);
            boolean denToi = v.getTrangThai() == TrangThaiVanBan.DA_KY
                ? l.getHanhDong() == HanhDongLuanChuyen.CHUYEN_VAN_THU
                : l.getHanhDong() == HanhDongLuanChuyen.TRINH && toi.equals(l.getNguoiNhan());
            if (denToi) {
                nguoiGui = l.getNguoiGui();
                break;
            }
        }
        if (nguoiGui == null) {
            nguoiGui = v.getNguoiTao();
        }
        if (v.getHuong() == HuongVanBan.DEN) {
            // văn bản đến: chỉ đổi người xử lý, vẫn ở trạng thái đã vào sổ
        } else if (nguoiGui.equals(v.getNguoiTao())) {
            v.setTrangThai(TrangThaiVanBan.TRA_LAI);
            v.setLyDoTraLai(toi.getHoTen() + ": " + lyDo.trim());
        } else {
            v.setTrangThai(TrangThaiVanBan.CHO_KY);
        }
        v.setNguoiXuLy(nguoiGui);
        ghiLuanChuyen(v, HanhDongLuanChuyen.TRA_LAI, toi, nguoiGui, lyDo);
    }

    // =====================================================================
    // Phối hợp, xem để biết, cho ý kiến (đồng gửi khi chuyển xử lý)
    // =====================================================================

    private static final List<HanhDongLuanChuyen> DONG_GUI = List.of(
        HanhDongLuanChuyen.PHOI_HOP,
        HanhDongLuanChuyen.XEM_DE_BIET,
        HanhDongLuanChuyen.PHAT_HANH_NOI_BO
    );

    /** Ghi các người nhận phối hợp / xem để biết của một lần chuyển; không đổi người xử lý chính. */
    private void ghiDongGui(VanBan v, NguoiDung gui, ChuyenXuLy yeuCau, NguoiDung xuLyChinh) {
        if (yeuCau == null) {
            return;
        }
        Set<Long> daGhi = new HashSet<>();
        if (xuLyChinh != null) {
            daGhi.add(xuLyChinh.getId());
        }
        daGhi.add(gui.getId());
        ghiDongGui(v, gui, yeuCau.phoiHopIds(), HanhDongLuanChuyen.PHOI_HOP, yeuCau.yKien(), daGhi);
        ghiDongGui(v, gui, yeuCau.xemDeBietIds(), HanhDongLuanChuyen.XEM_DE_BIET, yeuCau.yKien(), daGhi);
    }

    private void ghiDongGui(VanBan v, NguoiDung gui, List<Long> ids, HanhDongLuanChuyen vaiTro, String yKien, Set<Long> daGhi) {
        for (Long id : Optional.ofNullable(ids).orElse(List.of())) {
            if (!daGhi.add(id)) {
                continue;
            }
            NguoiDung nd = em.find(NguoiDung.class, id);
            if (nd == null || nd.getUser() == null || !nd.getUser().isActivated() || !v.getDonVi().equals(coQuan(nd.getDonVi()))) {
                throw new NghiepVuException("Người nhận phải là cán bộ đang hoạt động của cơ quan");
            }
            em.persist(
                new LuanChuyen()
                    .hanhDong(vaiTro)
                    .yKien(yKien == null || yKien.isBlank() ? null : yKien.trim())
                    .thoiGian(Instant.now())
                    .vanBan(v)
                    .nguoiGui(gui)
                    .nguoiNhan(nd)
            );
        }
    }

    /** Người phối hợp mở văn bản: ghi "đã xem"; người xem để biết / nhận phát hành nội bộ mở là xong. */
    private void danhDauDongGuiDaXem(VanBan v, NguoiDung toi) {
        Instant bayGio = Instant.now();
        for (LuanChuyen l : luanChuyenCua(v)) {
            if (DONG_GUI.contains(l.getHanhDong()) && toi.equals(l.getNguoiNhan()) && l.getThoiGianXem() == null) {
                l.setThoiGianXem(bayGio);
                if (l.getHanhDong() != HanhDongLuanChuyen.PHOI_HOP) {
                    l.setThoiGianXuLy(bayGio);
                }
            }
        }
    }

    private Optional<LuanChuyen> phoiHopChoYKien(VanBan v, NguoiDung toi) {
        return luanChuyenCua(v)
            .stream()
            .filter(l -> l.getHanhDong() == HanhDongLuanChuyen.PHOI_HOP && toi.equals(l.getNguoiNhan()) && l.getThoiGianXuLy() == null)
            .findFirst();
    }

    /**
     * Người được mời phối hợp cho ý kiến. Văn bản đi: ý kiến gửi về người đã mời (người trình tổng hợp trước khi lên lãnh đạo).
     * Văn bản đến: gửi về người đang xử lý chính (lãnh đạo chỉ đạo xử lý); chưa có thì gửi người đã mời.
     */
    public void choYKien(Long vanBanId, String yKien) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(vanBanId);
        LuanChuyen moi = phoiHopChoYKien(v, toi).orElseThrow(() -> new NghiepVuException("Bạn không có yêu cầu phối hợp nào đang chờ trên văn bản này"));
        if (yKien == null || yKien.isBlank()) {
            throw new NghiepVuException("Chưa nhập nội dung ý kiến");
        }
        Instant bayGio = Instant.now();
        if (moi.getThoiGianXem() == null) {
            moi.setThoiGianXem(bayGio);
        }
        moi.setThoiGianXuLy(bayGio);
        NguoiDung nhan = v.getHuong() == HuongVanBan.DEN && v.getNguoiXuLy() != null && !toi.equals(v.getNguoiXuLy())
            ? v.getNguoiXuLy()
            : moi.getNguoiGui();
        ghiLuanChuyen(v, HanhDongLuanChuyen.CHO_Y_KIEN, toi, nhan, yKien);
    }

    /** Văn bản (đi và đến) tôi được mời phối hợp và chưa cho ý kiến – khung "Văn bản cần cho ý kiến" ở trang chủ. */
    @Transactional(readOnly = true)
    public List<VanBanTomTat> canChoYKien() {
        NguoiDung toi = toi();
        return em
            .createQuery(
                "select l.vanBan from LuanChuyen l where l.nguoiNhan = :toi and l.hanhDong = :hd and l.thoiGianXuLy is null order by l.thoiGian desc",
                VanBan.class
            )
            .setParameter("toi", toi)
            .setParameter("hd", HanhDongLuanChuyen.PHOI_HOP)
            .getResultStream()
            .distinct()
            .map(v -> tomTat(v, toi))
            .toList();
    }

    /** Văn bản (đi hoặc đến) tôi được mời phối hợp và chưa cho ý kiến, mới nhất trước. */
    private List<VanBan> phoiHopDangCho(NguoiDung toi, HuongVanBan huong) {
        return em
            .createQuery(
                "select l.vanBan from LuanChuyen l where l.nguoiNhan = :toi and l.hanhDong = :hd and l.thoiGianXuLy is null and l.vanBan.huong = :huong order by l.thoiGian desc",
                VanBan.class
            )
            .setParameter("toi", toi)
            .setParameter("hd", HanhDongLuanChuyen.PHOI_HOP)
            .setParameter("huong", huong)
            .getResultStream()
            .distinct()
            .toList();
    }

    private static final List<HanhDongLuanChuyen> LOAI_XEM_DE_BIET = List.of(HanhDongLuanChuyen.XEM_DE_BIET, HanhDongLuanChuyen.PHAT_HANH_NOI_BO);

    /**
     * Mục "VB xem để biết" (như iOffice): văn bản đi và đến gửi tôi để biết, gồm cả phát hành nội bộ; mỗi văn bản một dòng
     * theo lần gửi mới nhất. Mở văn bản ra là tính đã đọc.
     */
    @Transactional(readOnly = true)
    public List<XemDeBiet> xemDeBiet() {
        NguoiDung toi = toi();
        Set<Long> daCo = new HashSet<>();
        return em
            .createQuery(
                "select l from LuanChuyen l join fetch l.vanBan left join fetch l.nguoiGui where l.nguoiNhan = :toi and l.hanhDong in :hd order by l.thoiGian desc",
                LuanChuyen.class
            )
            .setParameter("toi", toi)
            .setParameter("hd", LOAI_XEM_DE_BIET)
            .getResultStream()
            .filter(l -> daCo.add(l.getVanBan().getId()))
            .map(l ->
                new XemDeBiet(
                    l.getId(),
                    tomTat(l.getVanBan(), toi, "XDB"),
                    l.getNguoiGui() != null ? l.getNguoiGui().getHoTen() : null,
                    l.getyKien(),
                    l.getThoiGian(),
                    l.getThoiGianXem(),
                    l.getHanhDong() == HanhDongLuanChuyen.PHAT_HANH_NOI_BO
                )
            )
            .toList();
    }

    private long demXemDeBietChuaDoc(NguoiDung toi) {
        return em
            .createQuery(
                "select count(distinct l.vanBan) from LuanChuyen l where l.nguoiNhan = :toi and l.hanhDong in :hd and l.thoiGianXem is null",
                Long.class
            )
            .setParameter("toi", toi)
            .setParameter("hd", LOAI_XEM_DE_BIET)
            .getSingleResult();
    }

    /** Toàn bộ cán bộ đang hoạt động của cơ quan (cây đơn vị → cá nhân trong hộp chuyển xử lý). */
    @Transactional(readOnly = true)
    public List<CanBo> canBoCoQuan() {
        DonVi cq = coQuanCua(toi());
        return em
            .createQuery("select n from NguoiDung n join fetch n.user left join fetch n.donVi left join fetch n.chucVu", NguoiDung.class)
            .getResultList()
            .stream()
            .filter(n -> n.getUser().isActivated() && n.getChucVu() != null && cq.equals(coQuan(n.getDonVi())))
            .sorted(Comparator.comparing((NguoiDung n) -> n.getDonVi().getThuTu() == null ? 0 : n.getDonVi().getThuTu()).thenComparing(n -> n.getChucVu().getCapBac()))
            .map(this::canBo)
            .toList();
    }

    // =====================================================================
    // Lấy lại, đánh dấu đã xem / đã xử lý trên nhật ký luân chuyển
    // =====================================================================

    /** Lần chuyển đang chờ người dùng xử lý (gửi tới họ, hoặc chuyển văn thư khi họ là văn thư của cơ quan). */
    private boolean laLanChuyenToi(LuanChuyen l, NguoiDung nd) {
        if (l.getHanhDong() == HanhDongLuanChuyen.CHUYEN_VAN_THU) {
            // chuyển văn thư: mọi văn thư của cơ quan đều xử lý được
            return nd.equals(l.getNguoiNhan()) || coVaiTro(nd, AuthoritiesConstants.VAN_THU);
        }
        return (l.getHanhDong() == HanhDongLuanChuyen.TRINH || l.getHanhDong() == HanhDongLuanChuyen.TRA_LAI) && nd.equals(l.getNguoiNhan());
    }

    /** Người đang giữ văn bản mở chi tiết: ghi thời điểm "đang xử lý" (đã xem) vào lần chuyển gửi tới họ. */
    private void danhDauDaXem(VanBan v, NguoiDung toi) {
        if (!laLuotCuaToi(v, toi)) {
            return;
        }
        Instant bayGio = Instant.now();
        for (LuanChuyen l : luanChuyenCua(v)) {
            if (l.getThoiGianXuLy() == null && l.getThoiGianXem() == null && laLanChuyenToi(l, toi)) {
                l.setThoiGianXem(bayGio);
            }
        }
    }

    /** Người gửi được lấy lại lần chuyển cuối cùng nếu người nhận chưa mở văn bản. */
    private Optional<LuanChuyen> lanChuyenLayLaiDuoc(VanBan v, NguoiDung toi) {
        // bỏ qua dòng phối hợp / xem để biết / cho ý kiến: không làm đổi người đang giữ văn bản
        List<LuanChuyen> lc = luanChuyenCua(v)
            .stream()
            .filter(l -> !DONG_GUI.contains(l.getHanhDong()) && l.getHanhDong() != HanhDongLuanChuyen.CHO_Y_KIEN)
            .toList();
        if (lc.isEmpty()) {
            return Optional.empty();
        }
        LuanChuyen cuoi = lc.get(lc.size() - 1);
        boolean dungLoai = cuoi.getHanhDong() == HanhDongLuanChuyen.TRINH || cuoi.getHanhDong() == HanhDongLuanChuyen.CHUYEN_VAN_THU;
        boolean conDangCho = v.getTrangThai() == TrangThaiVanBan.CHO_KY || v.getTrangThai() == TrangThaiVanBan.DA_KY || v.getHuong() == HuongVanBan.DEN;
        if (dungLoai && conDangCho && toi.equals(cuoi.getNguoiGui()) && cuoi.getThoiGianXem() == null && cuoi.getThoiGianXuLy() == null) {
            return Optional.of(cuoi);
        }
        return Optional.empty();
    }

    /** Lấy lại văn bản vừa chuyển khi người nhận chưa mở: văn bản quay về người lấy lại như trước lúc chuyển. */
    public void layLai(Long vanBanId, String yKien) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(vanBanId);
        LuanChuyen lan = lanChuyenLayLaiDuoc(v, toi).orElseThrow(() ->
            new NghiepVuException("Chỉ lấy lại được lần chuyển gần nhất của bạn khi người nhận chưa mở văn bản")
        );
        if (lan.getHanhDong() == HanhDongLuanChuyen.CHUYEN_VAN_THU) {
            v.setTrangThai(TrangThaiVanBan.CHO_KY);
        } else if (v.getHuong() == HuongVanBan.DI && toi.equals(v.getNguoiTao()) && tepCua(v).stream().allMatch(t -> t.getTrangThaiKy() == TrangThaiKyTep.CHUA_KY)) {
            // người soạn lấy lại ngay sau khi trình: văn bản trở về dự thảo
            v.setTrangThai(TrangThaiVanBan.DU_THAO);
        }
        lan.setThoiGianXuLy(Instant.now());
        // thu hồi luôn các yêu cầu phối hợp / xem để biết gửi kèm lần chuyển này mà người nhận chưa mở
        for (LuanChuyen l : luanChuyenCua(v)) {
            if (DONG_GUI.contains(l.getHanhDong()) && toi.equals(l.getNguoiGui()) && l.getThoiGianXem() == null && !l.getThoiGian().isBefore(lan.getThoiGian())) {
                em.remove(l);
            }
        }
        v.setNguoiXuLy(toi);
        ghiLuanChuyen(v, HanhDongLuanChuyen.LAY_LAI, toi, lan.getNguoiNhan(), yKien);
    }

    // =====================================================================
    // Nơi nhận dự kiến (người soạn chọn trước, văn thư xác nhận khi phát hành)
    // =====================================================================

    public void datDuKienNhan(Long vanBanId, List<Long> donViIds) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(vanBanId);
        boolean laNguoiSoan = toi.equals(v.getNguoiTao()) && dangSoan(v);
        boolean laVanThuGiu = v.getTrangThai() == TrangThaiVanBan.DA_KY && laLuotCuaToi(v, toi);
        if (!laNguoiSoan && !laVanThuGiu) {
            throw new NghiepVuException("Chỉ người soạn (khi dự thảo) hoặc văn thư (trước khi phát hành) được chọn nơi nhận dự kiến");
        }
        datDuKienNhan(v, donViIds);
    }

    public void datDuKienNhan(VanBan v, List<Long> donViIds) {
        em.createQuery("delete from DonViNhan d where d.vanBanDi = :v and d.trangThai = :tt")
            .setParameter("v", v)
            .setParameter("tt", TrangThaiNhan.DU_KIEN)
            .executeUpdate();
        for (Long id : Optional.ofNullable(donViIds).orElse(List.of()).stream().distinct().toList()) {
            DonVi dv = em.find(DonVi.class, id);
            if (dv == null || dv.equals(v.getDonVi()) || dv.getParent() != null) {
                continue;
            }
            em.persist(
                new DonViNhan().trangThai(TrangThaiNhan.DU_KIEN).ketQuaKiemTra(KetQuaKiemTra.CHUA_KIEM_TRA).vanBanDi(v).donVi(dv)
            );
        }
    }

    // =====================================================================
    // Văn bản đến: đóng dấu đến, chuyển lãnh đạo xử lý, kết thúc
    // =====================================================================

    private boolean daDongDauDen(TepVanBan t) {
        return em
            .createQuery("select count(l) from LichSuKy l where l.tepVanBan = :t and l.loaiKy is null and l.ketQua = :kq", Long.class)
            .setParameter("t", t)
            .setParameter("kq", KetQuaKy.THANH_CONG)
            .getSingleResult() > 0;
    }

    /** Khung dấu đến mặc định: góc trên bên trái trang đầu (vùng trống trên tên cơ quan ban hành). */
    private ViTriKyDTO viTriDauDen(TepVanBan t) {
        try (PDDocument doc = Loader.loadPDF(luuTru.doc(t.getDuongDan()))) {
            PDRectangle kho = doc.getPage(0).getMediaBox();
            return new ViTriKyDTO(
                0,
                doc.getNumberOfPages(),
                kho.getWidth(),
                kho.getHeight(),
                20,
                kho.getHeight() - 4 - 44,
                150,
                44,
                true,
                "Dấu đến đặt mặc định ở lề trên bên trái trang đầu – kéo khung nếu muốn đổi chỗ",
                null
            );
        } catch (IOException e) {
            throw new NghiepVuException("Không đọc được tệp: " + e.getMessage());
        }
    }

    /** Văn thư đóng dấu "ĐẾN" (số đến, ngày đến) lên tệp văn bản đến; lưu thành phiên bản mới, ghi lịch sử. */
    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu dongDauDen(Long tepId, YeuCauDongDau yeuCau) {
        return dongDauDen(tepId, yeuCau, toi());
    }

    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu dongDauDen(Long tepId, YeuCauDongDau yeuCau, NguoiDung vanThu) {
        TepVanBan t = em.find(TepVanBan.class, tepId, LockModeType.PESSIMISTIC_WRITE);
        if (t == null) {
            throw new NghiepVuException("Không tìm thấy tệp");
        }
        VanBan v = t.getVanBan();
        if (v.getHuong() != HuongVanBan.DEN || !coVaiTro(vanThu, AuthoritiesConstants.VAN_THU) || !laLuotCuaToi(v, vanThu)) {
            throw new NghiepVuException("Chỉ văn thư đang giữ văn bản đến được đóng dấu đến");
        }
        if (daDongDauDen(t)) {
            throw new NghiepVuException("Tệp đã được đóng dấu đến");
        }
        ViTriKyDTO macDinh = viTriDauDen(t);
        ViTriKy viTri = yeuCau != null && yeuCau.trang() != null && yeuCau.x() != null && yeuCau.y() != null
            ? new ViTriKy(yeuCau.trang(), yeuCau.x(), yeuCau.y(), macDinh.rong(), macDinh.cao())
            : new ViTriKy(macDinh.trang(), macDinh.x(), macDinh.y(), macDinh.rong(), macDinh.cao());
        Instant bayGio = Instant.now();
        byte[] pdf = luuTru.doc(t.getDuongDan());
        if (!LuuTruTepService.sha256(pdf).equals(t.getMaBam())) {
            throw new NghiepVuException("Tệp trên máy chủ không khớp mã băm đã lưu (có thể đã bị thay đổi ngoài hệ thống)");
        }
        LichSuKy ls = new LichSuKy().thoiGian(bayGio).maBamTruoc(t.getMaBam()).tepVanBan(t).nguoiDung(vanThu);
        try {
            byte[] moi = pdfSigner.dongDauDen(pdf, viTri, v.getDonVi().getTen(), v.getSo(), v.getNgayDen().format(NGAY));
            String duongDan = luuTru.luu(v.getId(), moi);
            String maBam = LuuTruTepService.sha256(moi);
            int phienBan = phienBanCua(t).stream().mapToInt(PhienBanTep::getPhienBan).max().orElse(0) + 1;
            em.persist(new PhienBanTep().phienBan(phienBan).duongDan(duongDan).maBam(maBam).taoLuc(bayGio).tepVanBan(t).nguoiTao(vanThu));
            t.setDuongDan(duongDan);
            t.setMaBam(maBam);
            t.setKichThuoc((long) moi.length);
            ls.setMaBamSau(maBam);
            ls.setKetQua(KetQuaKy.THANH_CONG);
            ls.setThongBao("Đóng dấu đến số " + v.getSo() + " ngày " + v.getNgayDen().format(NGAY) + ", tạo phiên bản " + phienBan);
            em.persist(ls);
            return lichSu(ls);
        } catch (IOException | RuntimeException e) {
            ghiThatBai(ls, "Đóng dấu đến thất bại: " + e.getMessage());
            throw new NghiepVuException("Đóng dấu đến thất bại: " + e.getMessage());
        }
    }

    /** Văn thư (sau khi vào sổ) hoặc lãnh đạo đang giữ chuyển văn bản đến cho lãnh đạo khác xử lý. */
    public void chuyenXuLyDen(Long vanBanId, ChuyenXuLy yeuCau) {
        chuyenXuLyDen(timVanBan(vanBanId), toi(), yeuCau);
    }

    public void chuyenXuLyDen(VanBan v, NguoiDung gui, ChuyenXuLy yeuCau) {
        if (v.getHuong() != HuongVanBan.DEN || !laLuotCuaToi(v, gui)) {
            throw new NghiepVuException("Bạn không phải người đang xử lý văn bản đến này");
        }
        NguoiDung nhan = yeuCau == null || yeuCau.nguoiNhanId() == null ? null : em.find(NguoiDung.class, yeuCau.nguoiNhanId());
        if (nhan == null || !duocChonKy(nhan, v.getDonVi()) || nhan.equals(gui)) {
            throw new NghiepVuException("Hãy chọn một lãnh đạo khác của cơ quan");
        }
        v.setNguoiXuLy(nhan);
        ghiLuanChuyen(v, HanhDongLuanChuyen.TRINH, gui, nhan, yeuCau.yKien());
        ghiDongGui(v, gui, yeuCau, nhan);
    }

    /**
     * Xử lý lại văn bản đến đã kết thúc: người đã kết thúc hoặc văn thư cơ quan mở lại, trở thành người
     * đang giữ văn bản để chuyển tiếp / kết thúc lần nữa.
     */
    public void xuLyLai(Long vanBanId, String yKien) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(vanBanId);
        if (!duocXuLyLai(v, toi)) {
            throw new NghiepVuException("Chỉ người đã kết thúc hoặc văn thư cơ quan được xử lý lại văn bản đến đã kết thúc");
        }
        v.setNguoiXuLy(toi);
        ghiLuanChuyen(v, HanhDongLuanChuyen.XU_LY_LAI, toi, null, yKien);
    }

    private boolean duocXuLyLai(VanBan v, NguoiDung toi) {
        if (v.getHuong() != HuongVanBan.DEN || v.getTrangThai() != TrangThaiVanBan.DA_VAO_SO || v.getNguoiXuLy() != null) {
            return false;
        }
        List<LuanChuyen> lc = luanChuyenCua(v);
        Optional<LuanChuyen> ketThuc = lc.stream().filter(l -> l.getHanhDong() == HanhDongLuanChuyen.KET_THUC).reduce((a, b) -> b);
        if (ketThuc.isEmpty()) {
            return false;
        }
        boolean laVanThuCoQuan = coVaiTro(toi, AuthoritiesConstants.VAN_THU) && v.getDonVi().equals(coQuanCua(toi));
        return laVanThuCoQuan || toi.equals(ketThuc.get().getNguoiGui());
    }

    /** Lãnh đạo đang giữ văn bản đến kết thúc xử lý (kèm ý kiến chỉ đạo). */
    public void ketThuc(Long vanBanId, String yKien) {
        NguoiDung toi = toi();
        VanBan v = timVanBan(vanBanId);
        if (v.getHuong() != HuongVanBan.DEN || !laLuotCuaToi(v, toi) || !coVaiTro(toi, AuthoritiesConstants.LANH_DAO)) {
            throw new NghiepVuException("Chỉ lãnh đạo đang xử lý văn bản đến được kết thúc");
        }
        v.setNguoiXuLy(null);
        ghiLuanChuyen(v, HanhDongLuanChuyen.KET_THUC, toi, null, yKien);
    }

    // =====================================================================
    // Văn thư: cấp số → ký đóng dấu (điền số, ngày lên văn bản) → phát hành
    // =====================================================================

    private VanBan vanBanChoVanThu(Long vanBanId, NguoiDung vanThu) {
        if (!coVaiTro(vanThu, AuthoritiesConstants.VAN_THU)) {
            throw new NghiepVuException("Chỉ văn thư được thực hiện thao tác này");
        }
        VanBan v = timVanBan(vanBanId);
        if (v.getTrangThai() != TrangThaiVanBan.DA_KY || !coQuanCua(vanThu).equals(v.getDonVi())) {
            throw new NghiepVuException("Văn bản chưa được chuyển văn thư hoặc không thuộc cơ quan của bạn");
        }
        return v;
    }

    /** Bước 0 – rà soát thể thức: văn thư kiểm tra thể thức trước khi cấp số; không đạt thì trả lại để sửa. */
    public void raSoatTheThuc(Long vanBanId, RaSoatTheThuc yeuCau) {
        raSoatTheThuc(vanBanId, yeuCau, toi());
    }

    public void raSoatTheThuc(Long vanBanId, RaSoatTheThuc yeuCau, NguoiDung vanThu) {
        VanBan v = vanBanChoVanThu(vanBanId, vanThu);
        if (v.getSoKyHieu() != null) {
            throw new NghiepVuException("Văn bản đã cấp số, không rà soát lại được");
        }
        boolean dat = Boolean.TRUE.equals(yeuCau.dat());
        String loiTheThuc = yeuCau.loiTheThuc() == null || yeuCau.loiTheThuc().isBlank() ? null : yeuCau.loiTheThuc().trim();
        String loiDienTu = yeuCau.loiDienTu() == null || yeuCau.loiDienTu().isBlank() ? null : yeuCau.loiDienTu().trim();
        if (!dat && loiTheThuc == null && loiDienTu == null) {
            throw new NghiepVuException("Kết quả không đạt cần ghi rõ lỗi thể thức hoặc lỗi chuyển văn bản điện tử");
        }
        StringBuilder noiDung = new StringBuilder("Kết quả: ").append(dat ? "Đạt" : "Không đạt");
        noiDung.append("\nLỗi thể thức: ").append(Objects.toString(loiTheThuc, "Không có"));
        noiDung.append("\nLỗi chuyển văn bản điện tử: ").append(Objects.toString(loiDienTu, "Không có"));
        if (yeuCau.ghiChu() != null && !yeuCau.ghiChu().isBlank()) {
            noiDung.append("\nGhi chú: ").append(yeuCau.ghiChu().trim());
        }
        ghiLuanChuyen(v, dat ? HanhDongLuanChuyen.RA_SOAT_DAT : HanhDongLuanChuyen.RA_SOAT_KHONG_DAT, vanThu, null, noiDung.toString());
        if (!dat) {
            // không đạt: trả ngay về lãnh đạo đã chuyển văn thư để sửa, không để văn bản nằm lại ở văn thư
            StringBuilder lyDo = new StringBuilder("Rà soát thể thức không đạt");
            if (loiTheThuc != null) {
                lyDo.append(" – lỗi thể thức: ").append(loiTheThuc);
            }
            if (loiDienTu != null) {
                lyDo.append(" – lỗi chuyển văn bản điện tử: ").append(loiDienTu);
            }
            traLaiNguoiGui(v, vanThu, lyDo.toString());
        }
    }

    /** Kết quả rà soát thể thức gần nhất: true = đạt, false = không đạt, rỗng = chưa rà soát. */
    private Optional<Boolean> ketQuaRaSoat(VanBan v) {
        List<LuanChuyen> lc = luanChuyenCua(v);
        for (int i = lc.size() - 1; i >= 0; i--) {
            HanhDongLuanChuyen hd = lc.get(i).getHanhDong();
            if (hd == HanhDongLuanChuyen.RA_SOAT_DAT || hd == HanhDongLuanChuyen.RA_SOAT_KHONG_DAT) {
                return Optional.of(hd == HanhDongLuanChuyen.RA_SOAT_DAT);
            }
            // văn bản đã bị trả lại rồi chuyển văn thư lần nữa thì phải rà soát lại
            if (hd == HanhDongLuanChuyen.CHUYEN_VAN_THU) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private boolean daRaSoatDat(VanBan v) {
        return ketQuaRaSoat(v).orElse(false);
    }

    /** Bước 1 – cấp số: khóa dòng sổ văn bản đi để hai văn thư thao tác cùng lúc không bị trùng số. */
    public void capSo(Long vanBanId, CapSo yeuCau) {
        capSo(vanBanId, yeuCau, toi());
    }

    public void capSo(Long vanBanId, CapSo yeuCau, NguoiDung vanThu) {
        VanBan v = vanBanChoVanThu(vanBanId, vanThu);
        if (v.getSoKyHieu() != null) {
            throw new NghiepVuException("Văn bản đã được cấp số " + v.getSoKyHieu());
        }
        if (!daRaSoatDat(v)) {
            throw new NghiepVuException("Văn bản chưa được rà soát thể thức đạt, chưa cấp số được");
        }
        if (yeuCau.kyHieu() == null || yeuCau.kyHieu().isBlank()) {
            throw new NghiepVuException("Chưa nhập ký hiệu văn bản");
        }
        SoVanBan so = yeuCau.soVanBanId() == null ? null : em.find(SoVanBan.class, yeuCau.soVanBanId(), LockModeType.PESSIMISTIC_WRITE);
        if (so == null || so.getLoai() != HuongVanBan.DI || !v.getDonVi().equals(so.getDonVi())) {
            throw new NghiepVuException("Sổ văn bản đi không hợp lệ");
        }
        so.setSoHienTai(so.getSoHienTai() + 1);
        v.setSo(so.getSoHienTai());
        v.setSoKyHieu(so.getSoHienTai() + "/" + yeuCau.kyHieu().trim());
        v.setNgayVanBan(LocalDate.now(MUI_GIO));
        v.setSoVanBan(so);
        v.setNguoiXuLy(vanThu);
        ghiLuanChuyen(v, HanhDongLuanChuyen.CAP_SO, vanThu, null, "Cấp số " + v.getSoKyHieu() + " vào " + so.getTen());
    }

    /**
     * Bước 2 – ký đóng dấu một tệp bằng chứng thư của cơ quan: dấu trùm 1/3 chữ ký chính về bên trái (không thấy
     * chữ ký chính thì đóng dấu treo). Với tệp chính, nếu tích "Điền số KH ngày VB" thì điền số và ngày ban hành
     * vào chỗ trống trên văn bản trong cùng lần ký.
     */
    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu dongDau(Long tepId, YeuCauDongDau yeuCau) {
        return dongDau(tepId, yeuCau, toi());
    }

    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu dongDau(Long tepId, YeuCauDongDau yeuCau, NguoiDung vanThu) {
        TepVanBan t = em.find(TepVanBan.class, tepId, LockModeType.PESSIMISTIC_WRITE);
        if (t == null) {
            throw new NghiepVuException("Không tìm thấy tệp");
        }
        VanBan v = vanBanChoVanThu(t.getVanBan().getId(), vanThu);
        if (v.getSoKyHieu() == null) {
            throw new NghiepVuException("Văn bản chưa được cấp số");
        }
        List<NguoiKy> ds = nguoiKyCua(t);
        if (ds.stream().anyMatch(n -> n.getLoaiKy() == LoaiKy.KY_DONG_DAU)) {
            throw new NghiepVuException("Tệp đã được ký đóng dấu");
        }
        DonVi cq = v.getDonVi();
        String nguoiKyChinh = ds
            .stream()
            .filter(n -> n.getLoaiKy() == LoaiKy.KY_CHINH)
            .map(n -> n.getNguoiDung().getHoTen())
            .findFirst()
            .orElse(null);
        boolean laTepChinh = tepCua(v).get(0).equals(t);
        List<PdfSigner.ChuDien> dien = yeuCau != null && Boolean.TRUE.equals(yeuCau.dienSoKyHieu()) && laTepChinh
            ? chuDienSoNgay(t, v)
            : List.of();
        ThongTinHienThi dau = new ThongTinHienThi(
            cq.getTen(),
            v.getSoKyHieu(),
            v.getNgayVanBan().format(NGAY),
            "Phát hành",
            PdfSigner.KieuHienThi.CON_DAU
        );
        YeuCauKy viTri = yeuCau == null ? null : new YeuCauKy(yeuCau.trang(), yeuCau.x(), yeuCau.y(), null);
        LichSuKy ls = kyVaoTep(t, vanThu, LoaiKy.KY_DONG_DAU, nguoiKyChinh, dau, viTri, dien);
        em.persist(
            new NguoiKy()
                .loaiKy(LoaiKy.KY_DONG_DAU)
                .thuTu(ds.size() + 1)
                .daKy(true)
                .thoiGianThietLap(ls.getThoiGian())
                .thoiGianKy(ls.getThoiGian())
                .tepVanBan(t)
                .nguoiDung(vanThu)
        );
        if (!dien.isEmpty()) {
            ls.setThongBao(ls.getThongBao() + "; đã điền số " + v.getSo() + " và ngày " + v.getNgayVanBan().format(NGAY));
        }
        return lichSu(ls);
    }

    /** Vị trí điền số và ngày/tháng/năm theo chỗ trống trên văn bản; văn bản không theo thể thức thì bỏ qua. */
    private List<PdfSigner.ChuDien> chuDienSoNgay(TepVanBan t, VanBan v) {
        try (PDDocument doc = Loader.loadPDF(luuTru.doc(t.getDuongDan()))) {
            return timViTri
                .timChoDienSo(doc)
                .map(c -> {
                    LocalDate ngay = v.getNgayVanBan();
                    return List.of(
                        new PdfSigner.ChuDien(0, c.xSo() + 8, c.ySo(), 12, String.valueOf(v.getSo())),
                        new PdfSigner.ChuDien(0, c.xNgay() + 8, c.yNgay(), 12, String.format("%02d", ngay.getDayOfMonth())),
                        new PdfSigner.ChuDien(0, c.xThang() + 8, c.yNgay(), 12, String.format("%02d", ngay.getMonthValue())),
                        new PdfSigner.ChuDien(0, c.xNam() + 8, c.yNgay(), 12, String.valueOf(ngay.getYear()))
                    );
                })
                .orElse(List.of());
        } catch (IOException e) {
            return List.of();
        }
    }

    private boolean daDongDau(TepVanBan t) {
        return nguoiKyCua(t).stream().anyMatch(n -> n.getLoaiKy() == LoaiKy.KY_DONG_DAU);
    }

    /** Bước 3 – phát hành: tệp chính đã ký đóng dấu thì gửi liên thông tới các cơ quan nhận. */
    public void phatHanh(Long vanBanId, PhatHanh yeuCau) {
        phatHanh(vanBanId, yeuCau, toi());
    }

    public void phatHanh(Long vanBanId, PhatHanh yeuCau, NguoiDung vanThu) {
        VanBan v = vanBanChoVanThu(vanBanId, vanThu);
        if (v.getSoKyHieu() == null) {
            throw new NghiepVuException("Văn bản chưa được cấp số");
        }
        if (!daDongDau(tepCua(v).get(0))) {
            throw new NghiepVuException("Tệp chính chưa được ký đóng dấu");
        }
        List<Long> nhanIds = yeuCau.donViNhanIds() != null
            ? yeuCau.donViNhanIds()
            : noiNhanCua(v).stream().filter(d -> d.getTrangThai() == TrangThaiNhan.DU_KIEN).map(d -> d.getDonVi().getId()).toList();
        List<Long> noiBoIds = Optional.ofNullable(yeuCau.noiBoIds()).orElse(List.of());
        if (nhanIds.isEmpty() && noiBoIds.isEmpty()) {
            throw new NghiepVuException("Chưa chọn nơi nhận: cơ quan liên thông hoặc đơn vị, cá nhân nội bộ");
        }
        em.createQuery("delete from DonViNhan d where d.vanBanDi = :v and d.trangThai = :tt")
            .setParameter("v", v)
            .setParameter("tt", TrangThaiNhan.DU_KIEN)
            .executeUpdate();
        DonVi cq = v.getDonVi();
        v.setTrangThai(TrangThaiVanBan.DA_BAN_HANH);
        v.setNguoiXuLy(null);
        ghiLuanChuyen(
            v,
            HanhDongLuanChuyen.PHAT_HANH,
            vanThu,
            null,
            "Phát hành " + v.getSoKyHieu() + ", gửi liên thông " + nhanIds.size() + " đơn vị" +
            (noiBoIds.isEmpty() ? "" : ", nội bộ " + noiBoIds.size() + " cán bộ")
        );
        // nơi nhận nội bộ: mỗi cán bộ nhận một dòng để theo dõi chưa xem / đã xem
        ghiDongGui(v, vanThu, noiBoIds, HanhDongLuanChuyen.PHAT_HANH_NOI_BO, "Phát hành nội bộ " + v.getSoKyHieu(), new HashSet<>(Set.of(vanThu.getId())));

        Instant bayGio = Instant.now();
        for (Long id : nhanIds) {
            DonVi nhan = em.find(DonVi.class, id);
            if (nhan == null || nhan.equals(cq)) {
                continue;
            }
            em.persist(
                new DonViNhan()
                    .trangThai(TrangThaiNhan.CHO_TIEP_NHAN)
                    .ngayGui(bayGio)
                    .ketQuaKiemTra(KetQuaKiemTra.CHUA_KIEM_TRA)
                    .vanBanDi(v)
                    .donVi(nhan)
            );
        }
    }

    // =====================================================================
    // Văn bản đến qua liên thông
    // =====================================================================

    @Transactional(readOnly = true)
    public List<VanBanDen> danhSachVanBanDen(String loai) {
        NguoiDung toi = toi();
        DonVi cq = coQuanCua(toi);
        if ("phoi-hop".equals(loai)) {
            return em
                .createQuery(
                    "select d from DonViNhan d join fetch d.vanBanDi v join fetch v.donVi join fetch d.vanBanDen den " +
                    "where exists (select l from LuanChuyen l where l.vanBan = den and l.nguoiNhan = :toi and l.hanhDong in :hd) order by d.ngayNhan desc",
                    DonViNhan.class
                )
                .setParameter("toi", toi)
                .setParameter("hd", DONG_GUI)
                .getResultList()
                .stream()
                .map(this::vanBanDen)
                .toList();
        }
        if ("cho-xu-ly".equals(loai)) {
            // xử lý chính (XLC) và phối hợp chưa cho ý kiến (PH) chung một danh sách, như iOffice
            List<DonViNhan> chinh = em
                .createQuery(
                    "select d from DonViNhan d join fetch d.vanBanDi v join fetch v.donVi join fetch d.vanBanDen den where den.nguoiXuLy = :toi and d.trangThai = :tt order by d.ngayNhan desc",
                    DonViNhan.class
                )
                .setParameter("toi", toi)
                .setParameter("tt", TrangThaiNhan.DA_TIEP_NHAN)
                .getResultList();
            List<VanBanDen> kq = new ArrayList<>(chinh.stream().map(d -> vanBanDen(d, "XLC")).toList());
            List<VanBan> phoiHop = phoiHopDangCho(toi, HuongVanBan.DEN)
                .stream()
                .filter(v -> chinh.stream().noneMatch(d -> v.equals(d.getVanBanDen())))
                .toList();
            if (!phoiHop.isEmpty()) {
                em
                    .createQuery(
                        "select d from DonViNhan d join fetch d.vanBanDi v join fetch v.donVi join fetch d.vanBanDen den where den in :ds order by d.ngayNhan desc",
                        DonViNhan.class
                    )
                    .setParameter("ds", phoiHop)
                    .getResultList()
                    .forEach(d -> kq.add(vanBanDen(d, "PH")));
            }
            return kq;
        }
        TrangThaiNhan tt = switch (loai) {
            case "da-vao-so" -> TrangThaiNhan.DA_TIEP_NHAN;
            case "tu-choi" -> TrangThaiNhan.TU_CHOI;
            default -> TrangThaiNhan.CHO_TIEP_NHAN;
        };
        if (tt != TrangThaiNhan.DA_TIEP_NHAN && !coVaiTro(toi, AuthoritiesConstants.VAN_THU)) {
            return List.of();
        }
        return em
            .createQuery(
                "select d from DonViNhan d join fetch d.vanBanDi v join fetch v.donVi left join fetch d.vanBanDen where d.donVi = :cq and d.trangThai = :tt order by d.ngayGui desc",
                DonViNhan.class
            )
            .setParameter("cq", cq)
            .setParameter("tt", tt)
            .getResultList()
            .stream()
            .map(this::vanBanDen)
            .toList();
    }

    private VanBanDen vanBanDen(DonViNhan d) {
        return vanBanDen(d, null);
    }

    private VanBanDen vanBanDen(DonViNhan d, String vaiTro) {
        VanBan di = d.getVanBanDi();
        VanBan den = d.getVanBanDen();
        return new VanBanDen(
            d.getId(),
            di.getId(),
            den != null ? den.getId() : null,
            di.getTrichYeu(),
            di.getSoKyHieu(),
            di.getNgayVanBan(),
            di.getDonVi().getTen(),
            d.getNgayGui(),
            d.getNgayNhan(),
            d.getTrangThai(),
            d.getKetQuaKiemTra(),
            d.getGhiChu(),
            den != null ? den.getSo() : null,
            den != null && den.getSoVanBan() != null ? den.getSoVanBan().getTen() : null,
            vaiTro
        );
    }

    /**
     * Văn thư đơn vị nhận tiếp nhận: hệ thống tự kiểm tra mọi chữ ký trên các tệp. Hợp lệ thì cấp số đến và
     * tạo văn bản đến (sao tệp sang); không hợp lệ thì tự động từ chối kèm lý do.
     */
    public VanBanDen tiepNhan(Long donViNhanId, TiepNhan yeuCau) {
        return tiepNhan(donViNhanId, yeuCau, toi());
    }

    public VanBanDen tiepNhan(Long donViNhanId, TiepNhan yeuCau, NguoiDung vanThu) {
        DonViNhan d = donViNhanChoXuLy(donViNhanId, vanThu);
        VanBan di = d.getVanBanDi();
        Instant bayGio = Instant.now();

        List<String> loi = new ArrayList<>();
        List<TepVanBan> tepDi = tepCua(di);
        for (TepVanBan t : tepDi) {
            KetQuaKiemTraTep kq = kiemTra(luuTru.doc(t.getDuongDan()), t.getTenTep());
            if (kq.chuKy().isEmpty()) {
                loi.add(t.getTenTep() + ": không có chữ ký số");
            } else if (kq.chuKy().stream().anyMatch(c -> !c.hopLe())) {
                kq.chuKy().stream().filter(c -> !c.hopLe()).forEach(c -> loi.add(t.getTenTep() + ": chữ ký của " + c.nguoiKy() + " " + moTaLoi(c)));
            } else if (kq.noiThemSauChuKy()) {
                loi.add(t.getTenTep() + ": có nội dung được thêm sau chữ ký cuối");
            } else if (!kq.maBam().equals(t.getMaBam())) {
                loi.add(t.getTenTep() + ": tệp không khớp mã băm ghi ở lượt ký cuối của cơ quan gửi");
            }
        }
        d.setNgayNhan(bayGio);
        if (!loi.isEmpty()) {
            d.setKetQuaKiemTra(KetQuaKiemTra.KHONG_HOP_LE);
            d.setTrangThai(TrangThaiNhan.TU_CHOI);
            d.setGhiChu("Tự động từ chối – " + String.join("; ", loi));
            return vanBanDen(d);
        }

        SoVanBan so = yeuCau.soVanBanId() == null ? null : em.find(SoVanBan.class, yeuCau.soVanBanId(), LockModeType.PESSIMISTIC_WRITE);
        if (so == null || so.getLoai() != HuongVanBan.DEN || !d.getDonVi().equals(so.getDonVi())) {
            throw new NghiepVuException("Sổ văn bản đến không hợp lệ");
        }
        so.setSoHienTai(so.getSoHienTai() + 1);
        VanBan den = new VanBan()
            .huong(HuongVanBan.DEN)
            .trichYeu(di.getTrichYeu())
            .so(so.getSoHienTai())
            .soKyHieu(di.getSoKyHieu())
            .ngayVanBan(di.getNgayVanBan())
            .trangThai(TrangThaiVanBan.DA_VAO_SO)
            .coQuanBanHanh(di.getDonVi().getTen())
            .ngayDen(LocalDate.now(MUI_GIO))
            .donVi(d.getDonVi())
            .soVanBan(so)
            .nguoiTao(vanThu)
            .nguoiXuLy(vanThu)
            .ngayTao(Instant.now())
            .hinhThuc(di.getHinhThuc())
            .doKhan(di.getDoKhan())
            .doMat(di.getDoMat())
            .linhVuc(di.getLinhVuc())
            .hanXuLy(di.getHanXuLy());
        em.persist(den);
        for (TepVanBan t : tepDi) {
            TepVanBan sao = themTep(den, t.getTenTep(), luuTru.doc(t.getDuongDan()), vanThu);
            sao.setTrangThaiKy(TrangThaiKyTep.DA_KY_DU);
        }
        d.setVanBanDen(den);
        d.setTrangThai(TrangThaiNhan.DA_TIEP_NHAN);
        d.setKetQuaKiemTra(KetQuaKiemTra.HOP_LE);
        d.setGhiChu("Chữ ký số hợp lệ trên " + tepDi.size() + " tệp; vào sổ số đến " + so.getSoHienTai());
        return vanBanDen(d);
    }

    /**
     * Vào sổ văn bản đến trên một màn hình: tiếp nhận (tự kiểm tra chữ ký, cấp số đến), tùy chọn
     * đóng dấu đến lên tệp chính và chuyển ngay người xử lý. Lỗi ở bước sau thì hủy cả lần vào sổ.
     */
    public VanBanDen vaoSo(Long donViNhanId, VaoSo yeuCau) {
        NguoiDung vanThu = toi();
        VanBanDen kq = tiepNhan(donViNhanId, new TiepNhan(yeuCau.soVanBanId()), vanThu);
        if (kq.trangThai() != TrangThaiNhan.DA_TIEP_NHAN) {
            // chữ ký không hợp lệ: đã tự động từ chối, không làm tiếp
            return kq;
        }
        VanBan den = em.find(VanBan.class, kq.vanBanDenId());
        em.flush();
        List<TepVanBan> tep = tepCua(den);
        if (Boolean.TRUE.equals(yeuCau.dongDauDen()) && !tep.isEmpty()) {
            dongDauDen(tep.get(0).getId(), null, vanThu);
        }
        if (yeuCau.chuyen() != null && yeuCau.chuyen().nguoiNhanId() != null) {
            chuyenXuLyDen(den, vanThu, yeuCau.chuyen());
        }
        return vanBanDen(em.find(DonViNhan.class, donViNhanId));
    }

    public VanBanDen tuChoi(Long donViNhanId, String lyDo) {
        NguoiDung toi = toi();
        DonViNhan d = donViNhanChoXuLy(donViNhanId, toi);
        if (lyDo == null || lyDo.isBlank()) {
            throw new NghiepVuException("Chưa nhập lý do từ chối");
        }
        d.setTrangThai(TrangThaiNhan.TU_CHOI);
        d.setNgayNhan(Instant.now());
        d.setGhiChu(toi.getHoTen() + ": " + lyDo.trim());
        return vanBanDen(d);
    }

    private DonViNhan donViNhanChoXuLy(Long id, NguoiDung vanThu) {
        if (!coVaiTro(vanThu, AuthoritiesConstants.VAN_THU)) {
            throw new NghiepVuException("Chỉ văn thư được tiếp nhận văn bản đến");
        }
        DonViNhan d = em.find(DonViNhan.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (d == null || !d.getDonVi().equals(coQuanCua(vanThu))) {
            throw new NghiepVuException("Không tìm thấy văn bản gửi đến cơ quan của bạn");
        }
        if (d.getTrangThai() != TrangThaiNhan.CHO_TIEP_NHAN) {
            throw new NghiepVuException("Văn bản đã được xử lý");
        }
        return d;
    }

    private static String moTaLoi(ChuKy c) {
        if (!c.toanVen()) {
            return "không toàn vẹn (tệp đã bị sửa sau khi ký)";
        }
        if (!c.tinCay()) {
            return "do tổ chức không tin cậy cấp";
        }
        if (!c.conHan()) {
            return "dùng chứng thư hết hạn";
        }
        return "không hợp lệ";
    }

    // =====================================================================
    // Kiểm tra chữ ký, tải tệp, lịch sử, thống kê
    // =====================================================================

    @Transactional(readOnly = true)
    public KetQuaKiemTraTep kiemTra(byte[] pdf, String tenTep) {
        try {
            // số serial các chứng thư đã bị thu hồi trong hệ thống
            Set<String> thuHoi = new HashSet<>(
                em
                    .createQuery("select c.soSerial from ChungThuSo c where c.trangThai = :tt", String.class)
                    .setParameter("tt", TrangThaiChungThu.THU_HOI)
                    .getResultList()
            );
            List<ChuKy> chuKy = new ChuKyVerifier(caTinCay(), caCongCong(), true)
                .kiemTra(pdf)
                .stream()
                .map(k ->
                    new ChuKy(
                        k.stt(),
                        k.nguoiKy(),
                        k.toChucCap(),
                        k.soSerial(),
                        k.thoiDiemKy(),
                        k.toanVen(),
                        k.phuToanTep(),
                        k.conHan(),
                        k.tinCay(),
                        k.hopLe(),
                        k.loi(),
                        k.chucVu(),
                        k.donVi(),
                        k.hieuLucTu(),
                        k.hieuLucDen(),
                        thuHoi.contains(k.soSerial()) || (k.ocsp() != null && k.ocsp().startsWith(KiemTraOcsp.THU_HOI)),
                        k.caCongCong(),
                        k.ocsp(),
                        k.trang()
                    )
                )
                .toList();
            // chữ ký trước không phủ toàn tệp là bình thường (lượt sau nối thêm); nhưng phải có chữ ký phủ đến byte cuối
            boolean noiThem = !chuKy.isEmpty() && chuKy.stream().noneMatch(ChuKy::phuToanTep);
            return new KetQuaKiemTraTep(
                tenTep,
                pdf.length,
                LuuTruTepService.sha256(pdf),
                !chuKy.isEmpty() && chuKy.stream().allMatch(ChuKy::hopLe) && !noiThem,
                chuKy,
                noiThem,
                null,
                null
            );
        } catch (IOException e) {
            throw new NghiepVuException("Tệp " + tenTep + " không phải PDF hợp lệ");
        }
    }

    @Transactional(readOnly = true)
    public KetQuaKiemTraTep kiemTraTep(Long tepId) {
        TepVanBan t = timTep(tepId);
        kiemTraDuocXem(t.getVanBan(), toi());
        KetQuaKiemTraTep kq = kiemTra(luuTru.doc(t.getDuongDan()), t.getTenTep());
        // tệp bị tráo / sửa thẳng trên ổ đĩa (kể cả bằng một tệp ký hợp lệ của văn bản khác): mã băm lệch nhật ký
        boolean khop = kq.maBam().equals(t.getMaBam());
        boolean hopLe = kq.tatCaHopLe() && khop;
        String ghiNhan = null;
        if (khop && kq.noiThemSauChuKy() && kq.chuKy().stream().allMatch(ChuKy::hopLe)) {
            ghiNhan = phanThemDaGhiNhan(t, luuTru.doc(t.getDuongDan()));
            hopLe = ghiNhan != null;
        }
        return new KetQuaKiemTraTep(kq.tenTep(), kq.kichThuoc(), kq.maBam(), hopLe, kq.chuKy(), kq.noiThemSauChuKy(), khop, ghiNhan);
    }

    /**
     * Phần nối sau chữ ký cuối có phải do chính hệ thống thêm (vd văn thư nơi nhận đóng dấu ĐẾN) không: phần được chữ ký
     * phủ phải đúng là bản trước lượt đó (mã băm trước) và tệp hiện tại đúng là bản sau lượt đó (mã băm sau), lượt đó
     * thành công trong nhật ký. Đúng thì phần thêm có nguồn gốc rõ ràng, phần đã ký vẫn nguyên vẹn. Không thì trả null.
     */
    private String phanThemDaGhiNhan(TepVanBan t, byte[] pdf) {
        long phu = 0;
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            for (var ck : doc.getSignatureDictionaries()) {
                int[] br = ck.getByteRange();
                if (br != null && br.length == 4) {
                    phu = Math.max(phu, (long) br[2] + br[3]);
                }
            }
        } catch (IOException e) {
            return null;
        }
        if (phu <= 0 || phu >= pdf.length) {
            return null;
        }
        String truoc = LuuTruTepService.sha256(Arrays.copyOf(pdf, (int) phu));
        return em
            .createQuery(
                "select l from LichSuKy l where l.tepVanBan = :t and l.ketQua = :kq and l.maBamTruoc = :truoc and l.maBamSau = :sau order by l.id desc",
                LichSuKy.class
            )
            .setParameter("t", t)
            .setParameter("kq", KetQuaKy.THANH_CONG)
            .setParameter("truoc", truoc)
            .setParameter("sau", t.getMaBam())
            .getResultStream()
            .findFirst()
            .map(l ->
                (l.getThongBao() == null ? "Phần thêm" : l.getThongBao().replaceAll(",? tạo phiên bản \\d+", "")) +
                " – do " +
                l.getNguoiDung().getHoTen() +
                " thực hiện lúc " +
                DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").withZone(ZoneId.of("Asia/Ho_Chi_Minh")).format(l.getThoiGian()) +
                ", đã ghi nhật ký. Phần đã ký vẫn nguyên vẹn; phần thêm sau chữ ký cuối không thuộc phạm vi các chữ ký trên."
            )
            .orElse(null);
    }

    public record NoiDungTep(String tenTep, byte[] noiDung) {}

    @Transactional(readOnly = true)
    public NoiDungTep noiDungTep(Long tepId, Integer phienBan) {
        TepVanBan t = timTep(tepId);
        kiemTraDuocXem(t.getVanBan(), toi());
        if (phienBan == null) {
            return new NoiDungTep(t.getTenTep(), luuTru.doc(t.getDuongDan()));
        }
        PhienBanTep pb = phienBanCua(t)
            .stream()
            .filter(p -> p.getPhienBan().equals(phienBan))
            .findFirst()
            .orElseThrow(() -> new NghiepVuException("Không có phiên bản " + phienBan));
        return new NoiDungTep(t.getTenTep().replace(".pdf", "") + "_v" + phienBan + ".pdf", luuTru.doc(pb.getDuongDan()));
    }

    @Transactional(readOnly = true)
    public List<LichSu> lichSuKy(boolean cuaToi) {
        NguoiDung toi = toi();
        String dieuKien = cuaToi ? "l.nguoiDung = :x" : "v.donVi = :x";
        return em
            .createQuery(
                "select l from LichSuKy l join fetch l.tepVanBan t join fetch t.vanBan v join fetch l.nguoiDung left join fetch l.chungThuSo where " +
                dieuKien +
                " order by l.thoiGian desc",
                LichSuKy.class
            )
            .setParameter("x", cuaToi ? toi : coQuanCua(toi))
            .setMaxResults(300)
            .getResultList()
            .stream()
            .map(this::lichSu)
            .toList();
    }

    @Transactional(readOnly = true)
    public ThongKe thongKe() {
        NguoiDung toi = toi();
        DonVi cq = coQuanCua(toi);
        long choKy = vanBanChoToiKy(toi).size();
        long duThao = demVanBan("v.nguoiTao = :x and v.trangThai in :tt", toi, List.of(TrangThaiVanBan.DU_THAO, TrangThaiVanBan.TRA_LAI));
        long dangTrinh = vanBanDaGui(toi).size();
        List<VanBan> choVanThu = vanBanChoPhatHanh(toi, cq);
        long choCapSo = choVanThu.stream().filter(v -> v.getSoKyHieu() == null).count();
        long choPhatHanh = choVanThu.size() - choCapSo;
        long daBanHanh = demVanBan("v.donVi = :x and v.trangThai in :tt", cq, List.of(TrangThaiVanBan.DA_BAN_HANH));
        long choTiepNhan = coVaiTro(toi, AuthoritiesConstants.VAN_THU) ? demNhan(cq, TrangThaiNhan.CHO_TIEP_NHAN) : 0;
        long daVaoSo = demNhan(cq, TrangThaiNhan.DA_TIEP_NHAN);
        long luotKy = em
            .createQuery("select count(l) from LichSuKy l where l.nguoiDung = :toi and l.ketQua = :kq", Long.class)
            .setParameter("toi", toi)
            .setParameter("kq", KetQuaKy.THANH_CONG)
            .getSingleResult();
        long choXuLyDen = em
            .createQuery("select count(v) from VanBan v where v.huong = :den and v.trangThai = :tt and v.nguoiXuLy = :toi", Long.class)
            .setParameter("den", HuongVanBan.DEN)
            .setParameter("tt", TrangThaiVanBan.DA_VAO_SO)
            .setParameter("toi", toi)
            .getSingleResult();
        return new ThongKe(
            choKy,
            duThao,
            dangTrinh,
            choCapSo,
            choPhatHanh,
            daBanHanh,
            choTiepNhan,
            choXuLyDen,
            daVaoSo,
            luotKy,
            demChoYKien(toi, HuongVanBan.DI),
            demChoYKien(toi, HuongVanBan.DEN),
            // ký lô: số tệp còn phải ký (không tính văn bản đã ký xong, chỉ chờ chuyển tiếp)
            choToiKy().size(),
            demXemDeBietChuaDoc(toi)
        );
    }

    /** Yêu cầu phối hợp gửi tới tôi mà tôi chưa cho ý kiến. */
    private long demChoYKien(NguoiDung toi, HuongVanBan huong) {
        return em
            .createQuery(
                "select count(l) from LuanChuyen l where l.nguoiNhan = :toi and l.hanhDong = :hd and l.thoiGianXuLy is null and l.vanBan.huong = :huong",
                Long.class
            )
            .setParameter("toi", toi)
            .setParameter("hd", HanhDongLuanChuyen.PHOI_HOP)
            .setParameter("huong", huong)
            .getSingleResult();
    }

    private long demVanBan(String dieuKien, Object x, List<TrangThaiVanBan> tt) {
        return em
            .createQuery("select count(v) from VanBan v where v.huong = :di and " + dieuKien, Long.class)
            .setParameter("di", HuongVanBan.DI)
            .setParameter("x", x)
            .setParameter("tt", tt)
            .getSingleResult();
    }

    private long demNhan(DonVi cq, TrangThaiNhan tt) {
        return em
            .createQuery("select count(d) from DonViNhan d where d.donVi = :cq and d.trangThai = :tt", Long.class)
            .setParameter("cq", cq)
            .setParameter("tt", tt)
            .getSingleResult();
    }

    private List<X509Certificate> caCache;

    /** Các CA tin cậy để kiểm tra chữ ký: mọi tệp .crt trong thư mục chung-thu (CA ban đầu + CA cấp bổ sung). */
    private synchronized List<X509Certificate> caTinCay() {
        if (caCache == null) {
            List<X509Certificate> ds = new ArrayList<>();
            Path thuMuc = luuTru.thuMucGoc().resolve("chung-thu");
            if (Files.isDirectory(thuMuc)) {
                try (var tep = Files.list(thuMuc)) {
                    for (Path p : tep.filter(x -> x.getFileName().toString().endsWith(".crt")).sorted().toList()) {
                        try (var in = Files.newInputStream(p)) {
                            ds.add((X509Certificate) java.security.cert.CertificateFactory.getInstance("X.509").generateCertificate(in));
                        } catch (IOException | GeneralSecurityException e) {
                            LOG.warn("Không đọc được CA tin cậy {}: {}", p, e.toString());
                        }
                    }
                } catch (IOException e) {
                    LOG.warn("Không đọc được thư mục chứng thư {}: {}", thuMuc, e.toString());
                }
            }
            caCache = ds;
        }
        return caCache;
    }

    /** Gọi sau khi thêm CA mới để lần kiểm tra sau nạp lại danh sách CA tin cậy. */
    public synchronized void xoaBoNhoCa() {
        caCache = null;
        caCongCongCache = null;
    }

    private List<X509Certificate> caCongCongCache;

    /**
     * CA công cộng được tin (vd "VNPT SmartCA" và CA gốc quốc gia): các tệp .crt/.cer/.pem trong luu-tru/chung-thu/cong-cong.
     * Chứng thư CA là thông tin công khai; thêm hay bớt tệp rồi khởi động lại (hoặc gọi xoaBoNhoCa) để áp dụng.
     */
    private synchronized List<X509Certificate> caCongCong() {
        if (caCongCongCache == null) {
            List<X509Certificate> ds = new ArrayList<>();
            Path thuMuc = luuTru.thuMucGoc().resolve("chung-thu").resolve("cong-cong");
            if (Files.isDirectory(thuMuc)) {
                try (var tep = Files.list(thuMuc)) {
                    for (Path p : tep.filter(x -> x.getFileName().toString().matches("(?i).+\\.(crt|cer|pem)$")).sorted().toList()) {
                        try (var in = Files.newInputStream(p)) {
                            for (var c : java.security.cert.CertificateFactory.getInstance("X.509").generateCertificates(in)) {
                                ds.add((X509Certificate) c);
                            }
                        } catch (IOException | GeneralSecurityException e) {
                            LOG.warn("Không đọc được CA công cộng {}: {}", p, e.toString());
                        }
                    }
                } catch (IOException e) {
                    LOG.warn("Không đọc được thư mục CA công cộng {}: {}", thuMuc, e.toString());
                }
            }
            caCongCongCache = ds;
        }
        return caCongCongCache;
    }

    // =====================================================================
    // Ký ngoài hệ thống bằng VNPT SmartCA: tải về – ký trên ứng dụng SmartCA – tải lên
    // =====================================================================

    private static final Duration HAN_KY_NGOAI = Duration.ofMinutes(30);
    private static final int TOI_DA_TEP_KY_NGOAI = 20 * 1024 * 1024;

    /** Chứng thư không có tệp .p12 trên máy chủ: khóa nằm ở nhà cung cấp (VNPT SmartCA), ký ngoài hệ thống. */
    static boolean laChungThuNgoai(ChungThuSo c) {
        return c != null && c.getDuongDanTep() == null;
    }

    private Optional<GiaoDichKyNgoai> kyNgoaiDangCho(TepVanBan t) {
        Instant bayGio = Instant.now();
        return em
            .createQuery("select g from GiaoDichKyNgoai g where g.tepVanBan = :t and g.trangThai = :tt order by g.id desc", GiaoDichKyNgoai.class)
            .setParameter("t", t)
            .setParameter("tt", GiaoDichKyNgoai.DANG_CHO)
            .getResultStream()
            .filter(g -> g.dangHieuLuc(bayGio))
            .findFirst();
    }

    private static KyNgoai kyNgoai(GiaoDichKyNgoai g) {
        return new KyNgoai(g.getId(), g.getTepVanBan().getId(), g.getTepVanBan().getTenTep(), g.getHanLuc(), g.getMaBamGiao());
    }

    /** Các điều kiện như ký trong hệ thống, thêm: văn bản mật không được đưa ra ngoài. */
    private void kiemTraDuocKyNgoai(TepVanBan t, NguoiDung toi) {
        VanBan v = t.getVanBan();
        if (!duocChonKy(toi, v.getDonVi())) {
            throw new NghiepVuException("Chỉ lãnh đạo của cơ quan được ký văn bản này");
        }
        if (v.getTrangThai() != TrangThaiVanBan.CHO_KY) {
            throw new NghiepVuException("Văn bản không ở trạng thái chờ ký");
        }
        if (!toi.equals(v.getNguoiXuLy())) {
            throw new NghiepVuException("Văn bản không còn ở lượt của bạn");
        }
        if (v.getDoMat() != null && v.getDoMat() != DoMat.THUONG) {
            throw new NghiepVuException("Văn bản mật không được đưa ra ngoài hệ thống để ký – dùng hình thức ký trong hệ thống");
        }
        List<NguoiKy> ds = nguoiKyCua(t);
        if (daKyChinh(ds)) {
            throw new NghiepVuException("Tệp đã có chữ ký chính, không ký thêm được");
        }
        if (ds.stream().anyMatch(n -> n.getDaKy() && n.getNguoiDung().equals(toi))) {
            throw new NghiepVuException("Bạn đã ký tệp này");
        }
    }

    /**
     * Bước 1 – bắt đầu ký ngoài: khóa tệp (không ai ký trong hệ thống được nữa), ghi mã băm đúng phiên bản giao ra.
     * Tệp được tải về bằng API nội dung tệp như thường. Đang có giao dịch của chính mình thì dùng lại.
     */
    public KyNgoai batDauKyNgoai(Long tepId) {
        NguoiDung toi = toi();
        TepVanBan t = em.find(TepVanBan.class, tepId, LockModeType.PESSIMISTIC_WRITE);
        if (t == null) {
            throw new NghiepVuException("Không tìm thấy tệp");
        }
        kiemTraDuocKyNgoai(t, toi);
        ChungThuSo ct = chungThuHieuLuc(toi)
            .filter(QuyTrinhVanBanService::laChungThuNgoai)
            .orElseThrow(() -> new NghiepVuException("Bạn chưa đăng ký chứng thư VNPT SmartCA trong hệ thống – liên hệ quản trị"));
        if (!LuuTruTepService.sha256(luuTru.doc(t.getDuongDan())).equals(t.getMaBam())) {
            throw new NghiepVuException("Tệp trên máy chủ không khớp mã băm đã lưu (có thể đã bị thay đổi ngoài hệ thống)");
        }
        Optional<GiaoDichKyNgoai> cu = kyNgoaiDangCho(t);
        if (cu.isPresent()) {
            if (!cu.get().getNguoiDung().equals(toi)) {
                throw new NghiepVuException("Tệp đang được người khác ký ngoài hệ thống");
            }
            return kyNgoai(cu.get());
        }
        Instant bayGio = Instant.now();
        GiaoDichKyNgoai g = new GiaoDichKyNgoai();
        g.setTepVanBan(t);
        g.setNguoiDung(toi);
        g.setChungThuSo(ct);
        g.setMaBamGiao(t.getMaBam());
        g.setTaoLuc(bayGio);
        g.setHanLuc(bayGio.plus(HAN_KY_NGOAI));
        g.setTrangThai(GiaoDichKyNgoai.DANG_CHO);
        em.persist(g);
        return kyNgoai(g);
    }

    public void huyKyNgoai(Long id) {
        GiaoDichKyNgoai g = em.find(GiaoDichKyNgoai.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (g == null || !g.getNguoiDung().equals(toi())) {
            throw new NghiepVuException("Không tìm thấy giao dịch ký");
        }
        if (GiaoDichKyNgoai.DANG_CHO.equals(g.getTrangThai())) {
            g.setTrangThai(GiaoDichKyNgoai.DA_HUY);
        }
    }

    /**
     * Bước 3 – nhận tệp đã ký bằng VNPT SmartCA. Kiểm tra: còn lượt và đúng bản đã giao; đúng văn bản (bản giao ra nằm
     * nguyên ở đầu tệp mới khi đã có chữ ký trước); đúng thêm 1 chữ ký; chữ ký toàn vẹn, CA tin cậy, còn hạn, phủ toàn tệp;
     * đúng chứng thư SmartCA đã đăng ký của người ký; OCSP không báo thu hồi. Đạt thì ghi như một lượt ký; mọi lần từ chối
     * đều ghi lịch sử ký "thất bại" để truy vết.
     */
    @Transactional(noRollbackFor = NghiepVuException.class)
    public LichSu taiLenKyNgoai(Long id, byte[] moi, String tenTepTaiLen) {
        NguoiDung toi = toi();
        GiaoDichKyNgoai g = em.find(GiaoDichKyNgoai.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (g == null) {
            throw new NghiepVuException("Không tìm thấy giao dịch ký");
        }
        Instant bayGio = Instant.now();
        TepVanBan t = em.find(TepVanBan.class, g.getTepVanBan().getId(), LockModeType.PESSIMISTIC_WRITE);
        if (!g.getNguoiDung().equals(toi)) {
            // ghi vào lịch sử ký của chủ giao dịch (để họ biết có người khác cố nộp), không ghi cho người nộp
            // – tránh để lộ tên văn bản cho người không có quyền xem; người nộp chỉ nhận "không tìm thấy"
            LOG.warn("Tải lên vào giao dịch ký ngoài {} của người khác: người nộp {}", id, toi.getId());
            ghiThatBai(
                new LichSuKy().thoiGian(bayGio).maBamTruoc(g.getMaBamGiao()).tepVanBan(t).nguoiDung(g.getNguoiDung()).chungThuSo(g.getChungThuSo()),
                "Ký VNPT SmartCA (tải lên) bị từ chối: " + toi.getHoTen() + " cố tải tệp lên giao dịch ký của " + g.getNguoiDung().getHoTen()
            );
            throw new NghiepVuException("Không tìm thấy giao dịch ký");
        }
        LichSuKy ls = new LichSuKy().thoiGian(bayGio).maBamTruoc(g.getMaBamGiao()).tepVanBan(t).nguoiDung(toi).chungThuSo(g.getChungThuSo());
        if (!GiaoDichKyNgoai.DANG_CHO.equals(g.getTrangThai())) {
            ghiThatBai(ls, "Ký VNPT SmartCA (tải lên) bị từ chối: giao dịch đã kết thúc (" + g.getTrangThai() + ")");
            throw new NghiepVuException("Giao dịch ký này đã kết thúc – bấm \"Tải về để ký\" để bắt đầu lại");
        }
        if (!g.dangHieuLuc(bayGio)) {
            g.setTrangThai(GiaoDichKyNgoai.HET_HAN);
            ghiThatBai(ls, "Ký VNPT SmartCA (tải lên) bị từ chối: quá " + HAN_KY_NGOAI.toMinutes() + " phút kể từ lúc tải về");
            throw new NghiepVuException("Đã quá " + HAN_KY_NGOAI.toMinutes() + " phút kể từ lúc tải về – bấm \"Tải về để ký\" để làm lại");
        }
        try {
            kiemTraDuocKyNgoai(t, toi);
            ChungThuSo ct = g.getChungThuSo();
            if (ct == null || ct.getTrangThai() != TrangThaiChungThu.HOAT_DONG) {
                throw new NghiepVuException("Chứng thư VNPT SmartCA của bạn không còn hoạt động trong hệ thống");
            }
            if (moi == null || moi.length == 0) {
                throw new NghiepVuException("Chưa chọn tệp đã ký");
            }
            if (moi.length > TOI_DA_TEP_KY_NGOAI) {
                throw new NghiepVuException("Tệp quá lớn");
            }
            byte[] goc = luuTru.doc(t.getDuongDan());
            if (!g.getMaBamGiao().equals(t.getMaBam()) || !LuuTruTepService.sha256(goc).equals(g.getMaBamGiao())) {
                throw new NghiepVuException("Văn bản đã thay đổi kể từ lúc tải về – bấm \"Tải về để ký\" để làm lại");
            }
            if (Arrays.equals(goc, moi)) {
                throw new NghiepVuException("Tệp tải lên chưa được ký (giống hệt bản đã tải về) – hãy ký bằng ứng dụng SmartCA trước");
            }
            int soCu = kiemTra(goc, t.getTenTep()).chuKy().size();
            KetQuaKiemTraTep kq = kiemTra(moi, tenTepTaiLen != null ? tenTepTaiLen : t.getTenTep());
            // đúng văn bản: chữ ký PAdES chỉ nối thêm, nên bản đã giao phải nằm nguyên ở đầu tệp mới
            if (soCu > 0) {
                if (moi.length <= goc.length || !Arrays.equals(goc, 0, goc.length, moi, 0, goc.length)) {
                    throw new NghiepVuException(
                        "Tệp tải lên không giữ nguyên bản đã tải về (tệp khác, hoặc các chữ ký trước bị thay đổi) – hãy ký trực tiếp lên tệp vừa tải về"
                    );
                }
            } else if (!cungNoiDung(goc, moi)) {
                throw new NghiepVuException("Nội dung tệp tải lên khác văn bản đã tải về");
            }
            if (kq.chuKy().size() != soCu + 1) {
                throw new NghiepVuException("Tệp tải lên phải có đúng 1 chữ ký mới (đang có " + (kq.chuKy().size() - soCu) + ")");
            }
            ChuKy cuoi = kq.chuKy().get(kq.chuKy().size() - 1);
            if (!cuoi.toanVen()) {
                throw new NghiepVuException("Chữ ký mới không toàn vẹn" + (cuoi.loi() != null ? ": " + cuoi.loi() : ""));
            }
            if (!cuoi.tinCay()) {
                throw new NghiepVuException("Chữ ký mới không dẫn về CA tin cậy (" + cuoi.toChucCap() + " cấp)");
            }
            if (!cuoi.conHan()) {
                throw new NghiepVuException("Chứng thư của chữ ký mới đã hết hạn tại thời điểm ký");
            }
            if (kq.noiThemSauChuKy()) {
                throw new NghiepVuException("Có nội dung được thêm sau chữ ký cuối");
            }
            if (kq.chuKy().stream().anyMatch(c -> !c.hopLe())) {
                throw new NghiepVuException("Có chữ ký không hợp lệ trên tệp tải lên");
            }
            if (!cungSerial(cuoi.soSerial(), ct.getSoSerial())) {
                throw new NghiepVuException(
                    "Chữ ký mới không dùng chứng thư VNPT SmartCA đã đăng ký của bạn (serial trên tệp " + cuoi.soSerial() + ")"
                );
            }
            if (cuoi.ocsp() != null && cuoi.ocsp().startsWith(KiemTraOcsp.THU_HOI)) {
                throw new NghiepVuException("CA báo chứng thư đã bị thu hồi (OCSP) – không nhận chữ ký này");
            }
            LoaiKy loai = Optional.ofNullable(tuDongLoaiKy(goc, toi.getHoTen())).orElse(LoaiKy.KY_CHINH);
            ls.setLoaiKy(loai);

            String duongDan = luuTru.luu(t.getVanBan().getId(), moi);
            String maBam = LuuTruTepService.sha256(moi);
            int phienBan = phienBanCua(t).stream().mapToInt(PhienBanTep::getPhienBan).max().orElse(0) + 1;
            em.persist(new PhienBanTep().phienBan(phienBan).duongDan(duongDan).maBam(maBam).taoLuc(bayGio).tepVanBan(t).nguoiTao(toi));
            t.setDuongDan(duongDan);
            t.setMaBam(maBam);
            t.setKichThuoc((long) moi.length);
            t.setTrangThaiKy(loai == LoaiKy.KY_CHINH ? TrangThaiKyTep.DA_KY_DU : TrangThaiKyTep.DANG_KY);
            em.persist(
                new NguoiKy()
                    .loaiKy(loai)
                    .thuTu(nguoiKyCua(t).size() + 1)
                    .daKy(true)
                    .thoiGianThietLap(g.getTaoLuc())
                    .thoiGianKy(bayGio)
                    .tepVanBan(t)
                    .nguoiDung(toi)
            );
            ls.setMaBamSau(maBam);
            ls.setKetQua(KetQuaKy.THANH_CONG);
            ls.setThongBao(
                tenLoaiKy(loai) + " bằng VNPT SmartCA (ký ngoài hệ thống, tải lên), tạo phiên bản " + phienBan + "; OCSP: " + moTaOcsp(cuoi.ocsp())
            );
            em.persist(ls);
            g.setTrangThai(GiaoDichKyNgoai.DA_XONG);
            return lichSu(ls);
        } catch (NghiepVuException e) {
            ghiThatBai(ls, "Ký VNPT SmartCA (tải lên) bị từ chối: " + e.getMessage());
            throw e;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Tải lên bản ký ngoài thất bại, giao dịch {}: {}", id, e.toString());
            ghiThatBai(ls, "Ký VNPT SmartCA (tải lên) lỗi kỹ thuật: " + e.getMessage());
            throw new NghiepVuException("Không xử lý được tệp tải lên: " + e.getMessage());
        }
    }

    /** Văn bản chưa có chữ ký nào: phần mềm ký có thể ghi lại cả tệp, nên đối chiếu số trang và chữ trên từng trang. */
    private static boolean cungNoiDung(byte[] goc, byte[] moi) throws IOException {
        try (PDDocument a = Loader.loadPDF(goc); PDDocument b = Loader.loadPDF(moi)) {
            if (a.getNumberOfPages() != b.getNumberOfPages()) {
                return false;
            }
            PDFTextStripper chu = new PDFTextStripper();
            for (int i = 1; i <= a.getNumberOfPages(); i++) {
                chu.setStartPage(i);
                chu.setEndPage(i);
                String ta = chu.getText(a).replaceAll("\\s+", " ").trim();
                String tb = chu.getText(b).replaceAll("\\s+", " ").trim();
                if (!tb.contains(ta)) {
                    return false;
                }
            }
            return true;
        }
    }

    private static boolean cungSerial(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        try {
            return new BigInteger(a.trim(), 16).equals(new BigInteger(b.trim(), 16));
        } catch (NumberFormatException e) {
            return a.trim().equalsIgnoreCase(b.trim());
        }
    }

    private static String moTaOcsp(String ocsp) {
        if (ocsp == null) {
            return "không áp dụng";
        }
        if (ocsp.equals(KiemTraOcsp.TOT)) {
            return "còn hiệu lực";
        }
        if (ocsp.equals(KiemTraOcsp.KHONG_CO_DICH_VU)) {
            return "CA không có dịch vụ OCSP";
        }
        return ocsp.startsWith(KiemTraOcsp.THU_HOI) ? "đã thu hồi" : "không kiểm tra được (" + ocsp + ")";
    }

    // =====================================================================
    // Truy vấn dùng chung
    // =====================================================================

    private VanBan timVanBan(Long id) {
        VanBan v = em.find(VanBan.class, id);
        if (v == null) {
            throw new NghiepVuException("Không tìm thấy văn bản " + id);
        }
        return v;
    }

    private TepVanBan timTep(Long id) {
        TepVanBan t = em.find(TepVanBan.class, id);
        if (t == null) {
            throw new NghiepVuException("Không tìm thấy tệp " + id);
        }
        return t;
    }

    private VanBan vanBanDangSoanCuaToi(Long vanBanId) {
        VanBan v = timVanBan(vanBanId);
        NguoiDung toi = toi();
        if (!duocSoan(toi) || !toi.equals(v.getNguoiTao()) || !dangSoan(v)) {
            throw new NghiepVuException("Chỉ người soạn được sửa văn bản ở trạng thái dự thảo hoặc bị trả lại");
        }
        return v;
    }

    public List<TepVanBan> tepCua(VanBan v) {
        return em.createQuery("select t from TepVanBan t where t.vanBan = :v order by t.id", TepVanBan.class).setParameter("v", v).getResultList();
    }

    private List<NguoiKy> nguoiKyCua(TepVanBan t) {
        return em
            .createQuery("select n from NguoiKy n join fetch n.nguoiDung nd left join fetch nd.chucVu where n.tepVanBan = :t order by n.thuTu", NguoiKy.class)
            .setParameter("t", t)
            .getResultList();
    }

    private List<PhienBanTep> phienBanCua(TepVanBan t) {
        return em
            .createQuery("select p from PhienBanTep p left join fetch p.nguoiTao where p.tepVanBan = :t order by p.phienBan", PhienBanTep.class)
            .setParameter("t", t)
            .getResultList();
    }

    private List<LichSuKy> lichSuCua(VanBan v) {
        return em
            .createQuery(
                "select l from LichSuKy l join fetch l.tepVanBan t join fetch l.nguoiDung left join fetch l.chungThuSo where t.vanBan = :v order by l.thoiGian",
                LichSuKy.class
            )
            .setParameter("v", v)
            .getResultList();
    }

    public List<DonViNhan> noiNhanCua(VanBan v) {
        return em
            .createQuery("select d from DonViNhan d join fetch d.donVi left join fetch d.vanBanDen where d.vanBanDi = :v order by d.id", DonViNhan.class)
            .setParameter("v", v)
            .getResultList();
    }
}
