package qlvb.kyso;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import qlvb.kyso.ChuKyVerifier.KetQuaChuKy;
import qlvb.kyso.PdfSigner.ThongTinHienThi;
import qlvb.kyso.ViTriKyFinder.LoaiChuKy;
import qlvb.kyso.ViTriKyFinder.ViTriKy;

/**
 * Kiểm thử lõi ký số không cần CSDL: tự tạo CA thử nghiệm và chứng thư, tạo tệp PDF mẫu,
 * ký nháy, ký chính, kiểm tra chữ ký, sửa tệp rồi kiểm tra lại.
 * Các tệp sinh ra được lưu ở target/kyso-test để mở bằng trình đọc PDF.
 */
class KySoCoreTest {

    private static final File FONT = new File("C:/Windows/Fonts/arial.ttf");
    private static final String TRUONG_PHONG = "Trần Thị Bình";
    private static final String GIAM_DOC = "Lê Minh Cường";
    private static final Path THU_MUC = Path.of("target", "kyso-test");

    private static X509Certificate caCert;
    private static KhoaKy khoaTruongPhong;
    private static KhoaKy khoaGiamDoc;
    private static KhoaKy khoaCoQuan;
    private static X509Certificate caKhac;

    @BeforeAll
    static void taoChungThuThuNghiem() throws Exception {
        KeyPair caKeys = taoCapKhoa();
        caCert = taoChungThu("CN=CA thử nghiệm QLVB, O=QLVB demo", caKeys, "CN=CA thử nghiệm QLVB, O=QLVB demo", caKeys, true);
        KeyPair tp = taoCapKhoa();
        khoaTruongPhong = new KhoaKy(tp.getPrivate(), new X509Certificate[] {
            taoChungThu("CN=" + TRUONG_PHONG + ", OU=Trưởng phòng Kế hoạch, O=Sở Khoa học và Công nghệ", tp, "CN=CA thử nghiệm QLVB, O=QLVB demo", caKeys, false),
            caCert,
        });
        KeyPair gd = taoCapKhoa();
        khoaGiamDoc = new KhoaKy(gd.getPrivate(), new X509Certificate[] {
            taoChungThu("CN=" + GIAM_DOC + ", OU=Giám đốc, O=Sở Khoa học và Công nghệ", gd, "CN=CA thử nghiệm QLVB, O=QLVB demo", caKeys, false),
            caCert,
        });
        KeyPair cq = taoCapKhoa();
        khoaCoQuan = new KhoaKy(cq.getPrivate(), new X509Certificate[] {
            taoChungThu("CN=Sở Khoa học và Công nghệ, O=Sở Khoa học và Công nghệ", cq, "CN=CA thử nghiệm QLVB, O=QLVB demo", caKeys, false),
            caCert,
        });
        KeyPair khac = taoCapKhoa();
        caKhac = taoChungThu("CN=CA khác", khac, "CN=CA khác", khac, true);
        Files.createDirectories(THU_MUC);
    }

    @Test
    void kyNhayKyChinhRoiKiemTraVaPhatHienTepBiSua() throws Exception {
        byte[] duThao = taoVanBanMau();
        Files.write(THU_MUC.resolve("1-du-thao.pdf"), duThao);
        PdfSigner signer = new PdfSigner(FONT);
        ViTriKyFinder finder = new ViTriKyFinder();
        ZonedDateTime luc = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));

        ViTriKy viTriNhay = timViTri(finder, duThao, LoaiChuKy.KY_NHAY, TRUONG_PHONG);
        byte[] daKyNhay = signer.ky(
            duThao,
            viTriNhay,
            new ThongTinHienThi(TRUONG_PHONG, "Trưởng phòng Kế hoạch", null, "Ký nháy"),
            new P12KySoProvider(khoaTruongPhong),
            luc
        );
        Files.write(THU_MUC.resolve("2-da-ky-nhay.pdf"), daKyNhay);

        ViTriKy viTriChinh = timViTri(finder, daKyNhay, LoaiChuKy.KY_CHINH, GIAM_DOC);
        byte[] daKyChinh = signer.ky(
            daKyNhay,
            viTriChinh,
            new ThongTinHienThi(GIAM_DOC, "Giám đốc", "Sở Khoa học và Công nghệ", "Ký ban hành"),
            new P12KySoProvider(khoaGiamDoc),
            luc.plusMinutes(20)
        );
        Files.write(THU_MUC.resolve("3-da-ky-chinh.pdf"), daKyChinh);

        // Vị trí: ký nháy nằm bên phải "./.", ký chính nằm phía trên dòng họ tên (cùng trang cuối)
        assertThat(viTriNhay.trang()).isEqualTo(0);
        assertThat(viTriChinh.y()).isGreaterThan(viTriNhay.y() - 200);

        List<KetQuaChuKy> ketQua = new ChuKyVerifier(caCert).kiemTra(daKyChinh);
        assertThat(ketQua).hasSize(2);
        assertThat(ketQua.get(0).nguoiKy()).isEqualTo(TRUONG_PHONG);
        assertThat(ketQua.get(1).nguoiKy()).isEqualTo(GIAM_DOC);
        assertThat(ketQua).allMatch(KetQuaChuKy::hopLe);
        assertThat(ketQua.get(0).phuToanTep()).as("chữ ký nháy có chữ ký thêm sau nó").isFalse();
        assertThat(ketQua.get(1).phuToanTep()).as("chữ ký cuối phủ toàn bộ tệp").isTrue();

        // Văn thư ký đóng dấu: con dấu tròn trùm 1/3 chữ ký chính về bên trái, cả 3 chữ ký vẫn hợp lệ
        ViTriKy viTriDau = ViTriKyFinder.khungDongDau(timViTri(finder, daKyChinh, LoaiChuKy.KY_CHINH, GIAM_DOC));
        byte[] daDongDau = signer.ky(
            daKyChinh,
            viTriDau,
            new ThongTinHienThi("Sở Khoa học và Công nghệ tỉnh An Bình", "43/KH-SKHCN", "01/12/2026", "Phát hành", PdfSigner.KieuHienThi.CON_DAU),
            new P12KySoProvider(khoaCoQuan),
            luc.plusMinutes(40)
        );
        Files.write(THU_MUC.resolve("5-da-dong-dau.pdf"), daDongDau);
        List<KetQuaChuKy> baChuKy = new ChuKyVerifier(caCert).kiemTra(daDongDau);
        assertThat(baChuKy).hasSize(3).allMatch(KetQuaChuKy::hopLe);
        assertThat(baChuKy.get(2).phuToanTep()).isTrue();

        // Sửa 1 byte trong phần đã ký (dòng chú thích nhị phân ở đầu tệp) → mọi chữ ký mất toàn vẹn
        byte[] biSua = daKyChinh.clone();
        biSua[11] = (byte) (biSua[11] ^ 0x01);
        Files.write(THU_MUC.resolve("4-bi-sua.pdf"), biSua);
        List<KetQuaChuKy> sauKhiSua = new ChuKyVerifier(caCert).kiemTra(biSua);
        assertThat(sauKhiSua).hasSize(2).noneMatch(KetQuaChuKy::toanVen);

        // Kiểm tra với một CA khác → chữ ký vẫn toàn vẹn nhưng không tin cậy
        List<KetQuaChuKy> caSai = new ChuKyVerifier(caKhac).kiemTra(daKyChinh);
        assertThat(caSai).allMatch(KetQuaChuKy::toanVen).noneMatch(KetQuaChuKy::tinCay);
    }

    @Test
    void vanThuDienSoNgayRoiDongDauMaChuKyTruocVanHopLe() throws Exception {
        byte[] duThao = new VanBanMauPdf(FONT).tao(
            new VanBanMauPdf.NoiDung(
                "UBND tỉnh An Bình",
                "Sở Khoa học và Công nghệ",
                "KH-SKHCN",
                "An Bình",
                "Kế hoạch",
                "Triển khai chuyển đổi số năm 2027",
                List.of("1. Mục đích: thống nhất cách thức tổ chức thực hiện.", "2. Tổ chức thực hiện: giao Văn phòng theo dõi"),
                List.of("Lưu: VT."),
                List.of("Giám đốc"),
                GIAM_DOC
            )
        );
        PdfSigner signer = new PdfSigner(FONT);
        ViTriKyFinder finder = new ViTriKyFinder();
        ZonedDateTime luc = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        ViTriKy viTriChinh = timViTri(finder, duThao, LoaiChuKy.KY_CHINH, GIAM_DOC);
        byte[] daKy = signer.ky(duThao, viTriChinh, new ThongTinHienThi(GIAM_DOC, "Giám đốc", null, "Ký ban hành"), new P12KySoProvider(khoaGiamDoc), luc);

        ViTriKyFinder.ChoDienSo cho;
        try (PDDocument doc = Loader.loadPDF(daKy)) {
            cho = finder.timChoDienSo(doc).orElseThrow();
        }
        List<PdfSigner.ChuDien> dien = List.of(
            new PdfSigner.ChuDien(0, cho.xSo() + 6, cho.ySo(), 12, "43"),
            new PdfSigner.ChuDien(0, cho.xNgay() + 5, cho.yNgay(), 12, "02"),
            new PdfSigner.ChuDien(0, cho.xThang() + 5, cho.yNgay(), 12, "12"),
            new PdfSigner.ChuDien(0, cho.xNam() + 5, cho.yNgay(), 12, "2026")
        );
        byte[] daDongDau = signer.ky(
            daKy,
            ViTriKyFinder.khungDongDau(viTriChinh),
            new ThongTinHienThi("Sở Khoa học và Công nghệ", "43/KH-SKHCN", "02/12/2026", "Phát hành", PdfSigner.KieuHienThi.CON_DAU),
            new P12KySoProvider(khoaCoQuan),
            luc.plusMinutes(5),
            dien
        );
        Files.write(THU_MUC.resolve("6-dien-so-dong-dau.pdf"), daDongDau);

        List<KetQuaChuKy> kq = new ChuKyVerifier(caCert).kiemTra(daDongDau);
        assertThat(kq).hasSize(2).allMatch(KetQuaChuKy::hopLe);
        assertThat(kq.get(1).phuToanTep()).as("dấu phủ cả phần số, ngày vừa điền").isTrue();
        try (PDDocument doc = Loader.loadPDF(daDongDau)) {
            String chu = new org.apache.pdfbox.text.PDFTextStripper().getText(doc);
            assertThat(chu).contains("43").contains("2026");
        }

        // Nơi nhận đóng dấu "ĐẾN" (lưu nối thêm, không ký): chữ ký cũ vẫn nguyên vẹn, có thêm dữ liệu sau chữ ký cuối
        byte[] daDongDauDen = signer.dongDauDen(daDongDau, new ViTriKy(0, 36, 760, 150, 58), "Sở Nội vụ tỉnh An Bình", 125, "03/12/2026");
        Files.write(THU_MUC.resolve("7-dong-dau-den.pdf"), daDongDauDen);
        List<KetQuaChuKy> sauDauDen = new ChuKyVerifier(caCert).kiemTra(daDongDauDen);
        assertThat(sauDauDen).hasSize(2).allMatch(KetQuaChuKy::toanVen);
        assertThat(sauDauDen.get(1).phuToanTep()).isFalse();
        try (PDDocument doc = Loader.loadPDF(daDongDauDen)) {
            assertThat(new org.apache.pdfbox.text.PDFTextStripper().getText(doc)).contains("Số: 125");
        }
    }

    @Test
    void khongTimThayViTriThiTraVeRong() throws Exception {
        try (PDDocument doc = Loader.loadPDF(taoVanBanMau())) {
            assertThat(new ViTriKyFinder().timViTri(doc, LoaiChuKy.KY_CHINH, "Người không có trong văn bản")).isEmpty();
        }
    }

    @Test
    void conDauTrum1Phan3BenTraiKhungKyChinh() {
        ViTriKy chinh = new ViTriKy(2, 300, 100, 180, 60);
        ViTriKy dongDau = ViTriKyFinder.khungDongDau(chinh);
        // mép phải con dấu nằm ở 1/3 chiều rộng chữ ký chính, tâm dấu ngang tâm chữ ký
        assertThat(dongDau.x() + dongDau.rong()).isEqualTo(300 + 180 / 3f);
        assertThat(dongDau.y() + dongDau.cao() / 2).isEqualTo(100 + 60 / 2f);
        assertThat(dongDau.rong()).isEqualTo(dongDau.cao());
        assertThat(dongDau.trang()).isEqualTo(2);
    }

    private static ViTriKy timViTri(ViTriKyFinder finder, byte[] pdf, LoaiChuKy loai, String hoTen) throws Exception {
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            return finder.timViTri(doc, loai, hoTen).orElseThrow();
        }
    }

    /** Trang cuối một văn bản hành chính: đoạn nội dung, "./.", Nơi nhận, GIÁM ĐỐC và họ tên. */
    private static byte[] taoVanBanMau() throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDFont font = PDType0Font.load(doc, FONT);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                viet(cs, font, 12, 70, 760, "KẾ HOẠCH");
                viet(cs, font, 12, 70, 740, "Triển khai chuyển đổi số năm 2027");
                viet(cs, font, 11, 70, 700, "4. Các phòng, đơn vị trực thuộc báo cáo kết quả hằng quý về Phòng Kế hoạch.");
                viet(cs, font, 11, 480, 680, "./.");
                viet(cs, font, 10, 70, 640, "Nơi nhận:");
                viet(cs, font, 10, 70, 626, "- Các phòng, đơn vị trực thuộc;");
                viet(cs, font, 12, 400, 640, "GIÁM ĐỐC");
                viet(cs, font, 12, 390, 540, GIAM_DOC);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }

    private static void viet(PDPageContentStream cs, PDFont font, float co, float x, float y, String text) throws Exception {
        cs.beginText();
        cs.setFont(font, co);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private static KeyPair taoCapKhoa() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        return gen.generateKeyPair();
    }

    private static X509Certificate taoChungThu(String chuThe, KeyPair khoaChuThe, String nguoiCap, KeyPair khoaNguoiCap, boolean laCa)
        throws Exception {
        Instant bayGio = Instant.now();
        JcaX509v3CertificateBuilder b = new JcaX509v3CertificateBuilder(
            new X500Name(nguoiCap),
            BigInteger.valueOf(bayGio.toEpochMilli()).add(BigInteger.valueOf(khoaChuThe.hashCode() & 0xffff)),
            Date.from(bayGio.minus(1, ChronoUnit.DAYS)),
            Date.from(bayGio.plus(365, ChronoUnit.DAYS)),
            new X500Name(chuThe),
            khoaChuThe.getPublic()
        );
        b.addExtension(Extension.basicConstraints, true, new BasicConstraints(laCa));
        b.addExtension(
            Extension.keyUsage,
            true,
            new KeyUsage(laCa ? KeyUsage.keyCertSign | KeyUsage.cRLSign : KeyUsage.digitalSignature | KeyUsage.nonRepudiation)
        );
        return new JcaX509CertificateConverter()
            .getCertificate(b.build(new JcaContentSignerBuilder("SHA256withRSA").build(khoaNguoiCap.getPrivate())));
    }
}
