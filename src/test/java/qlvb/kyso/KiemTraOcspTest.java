package qlvb.kyso;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.AccessDescription;
import org.bouncycastle.asn1.x509.AuthorityInformationAccess;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.ExtendedKeyUsage;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.KeyPurposeId;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.cert.ocsp.BasicOCSPRespBuilder;
import org.bouncycastle.cert.ocsp.CertificateID;
import org.bouncycastle.cert.ocsp.CertificateStatus;
import org.bouncycastle.cert.ocsp.OCSPReq;
import org.bouncycastle.cert.ocsp.OCSPResp;
import org.bouncycastle.cert.ocsp.OCSPRespBuilder;
import org.bouncycastle.cert.ocsp.RespID;
import org.bouncycastle.cert.ocsp.RevokedStatus;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Máy chủ OCSP giả chạy tại chỗ: trả lời theo từng kịch bản (ai ký câu trả lời, giờ lập, hạn dùng, trạng thái)
 * để kiểm KiemTraOcsp chỉ tin câu trả lời của CA / máy chủ được ủy quyền và còn mới.
 */
class KiemTraOcspTest {

    /** Kịch bản trả lời cho chứng thư có serial tương ứng. */
    private record KichBan(PrivateKey khoaKy, X509CertificateHolder chungThuKy, Duration lapCachDay, Duration hanDung, boolean thuHoi) {}

    private static final java.util.Map<BigInteger, KichBan> KICH_BAN = new java.util.concurrent.ConcurrentHashMap<>();
    private static final AtomicLong SERIAL = new AtomicLong(1000);
    private static HttpServer mayChu;
    private static String diaChi;
    private static KeyPair khoaCa;
    private static X509Certificate ca;
    private static KeyPair khoaUyQuyen;
    private static X509Certificate uyQuyen;
    private static KeyPair khoaUyQuyenHetHan;
    private static X509Certificate uyQuyenHetHan;
    private static KeyPair khoaNguoiDung;
    private static X509Certificate nguoiDungCungCa;
    private static KeyPair khoaCaLa;
    private static X509Certificate caLa;

    @BeforeAll
    static void batMayChu() throws Exception {
        mayChu = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        mayChu.createContext("/", trao -> {
            try {
                OCSPReq hoi = new OCSPReq(trao.getRequestBody().readAllBytes());
                CertificateID id = hoi.getRequestList()[0].getCertID();
                KichBan k = KICH_BAN.get(id.getSerialNumber());
                Instant bayGio = Instant.now();
                BasicOCSPRespBuilder b = new BasicOCSPRespBuilder(new RespID(k.chungThuKy().getSubject()));
                b.addResponse(
                    id,
                    k.thuHoi() ? new RevokedStatus(Date.from(bayGio.minusSeconds(3600)), 1) : CertificateStatus.GOOD,
                    Date.from(bayGio.minus(k.lapCachDay())),
                    k.hanDung() == null ? null : Date.from(bayGio.plus(k.hanDung())),
                    null
                );
                byte[] traLoi = new OCSPRespBuilder()
                    .build(
                        OCSPRespBuilder.SUCCESSFUL,
                        b.build(new JcaContentSignerBuilder("SHA256withRSA").build(k.khoaKy()), new X509CertificateHolder[] { k.chungThuKy() }, new Date())
                    )
                    .getEncoded();
                trao.sendResponseHeaders(200, traLoi.length);
                trao.getResponseBody().write(traLoi);
            } catch (Exception e) {
                trao.sendResponseHeaders(500, -1);
            }
            trao.close();
        });
        mayChu.start();
        diaChi = "http://127.0.0.1:" + mayChu.getAddress().getPort() + "/ocsp";

        khoaCa = taoKhoa();
        ca = cap(khoaCa.getPublic(), "CN=CA Cong Cong Thu", khoaCa.getPrivate(), "CN=CA Cong Cong Thu", true, null, false, 365);
        khoaUyQuyen = taoKhoa();
        uyQuyen = cap(khoaUyQuyen.getPublic(), "CN=CA Cong Cong Thu OCSP", khoaCa.getPrivate(), "CN=CA Cong Cong Thu", false, null, true, 30);
        khoaUyQuyenHetHan = taoKhoa();
        uyQuyenHetHan = cap(khoaUyQuyenHetHan.getPublic(), "CN=CA Cong Cong Thu OCSP cu", khoaCa.getPrivate(), "CN=CA Cong Cong Thu", false, null, true, -1);
        khoaNguoiDung = taoKhoa();
        nguoiDungCungCa = cap(khoaNguoiDung.getPublic(), "CN=Ke Gian Co Chung Thu That", khoaCa.getPrivate(), "CN=CA Cong Cong Thu", false, null, false, 30);
        khoaCaLa = taoKhoa();
        caLa = cap(khoaCaLa.getPublic(), "CN=CA La", khoaCaLa.getPrivate(), "CN=CA La", true, null, false, 30);
    }

    @AfterAll
    static void tatMayChu() {
        mayChu.stop(0);
    }

    /** Cấp một chứng thư người ký mới (serial riêng để không dính bộ nhớ đệm) và gắn kịch bản trả lời cho nó. */
    private static String hoi(KeyPair khoaKy, X509Certificate chungThuKy, Duration lapCachDay, Duration hanDung, boolean thuHoi) throws Exception {
        X509Certificate la = cap(taoKhoa().getPublic(), "CN=Nguoi Ky", khoaCa.getPrivate(), "CN=CA Cong Cong Thu", false, diaChi, false, 30);
        KICH_BAN.put(la.getSerialNumber(), new KichBan(khoaKy.getPrivate(), new JcaX509CertificateHolder(chungThuKy), lapCachDay, hanDung, thuHoi));
        return KiemTraOcsp.kiemTra(la, ca);
    }

    @Test
    void caKyTraLoiMoi_tot() throws Exception {
        assertThat(hoi(khoaCa, ca, Duration.ZERO, null, false)).isEqualTo(KiemTraOcsp.TOT);
    }

    @Test
    void mayChuDuocUyQuyenCoQuyenKyOcsp_tot() throws Exception {
        assertThat(hoi(khoaUyQuyen, uyQuyen, Duration.ZERO, null, false)).isEqualTo(KiemTraOcsp.TOT);
    }

    @Test
    void thuHoiMoi_baoThuHoi() throws Exception {
        assertThat(hoi(khoaUyQuyen, uyQuyen, Duration.ZERO, null, true)).startsWith(KiemTraOcsp.THU_HOI);
    }

    @Test
    void loHong1_chungThuNguoiDungCungCaKyTraLoiGia_khongTin() throws Exception {
        assertThat(hoi(khoaNguoiDung, nguoiDungCungCa, Duration.ZERO, null, false)).startsWith(KiemTraOcsp.KHONG_RO).contains("ủy quyền");
    }

    @Test
    void mayChuOcspHetHan_khongTin() throws Exception {
        assertThat(hoi(khoaUyQuyenHetHan, uyQuyenHetHan, Duration.ZERO, null, false)).startsWith(KiemTraOcsp.KHONG_RO);
    }

    @Test
    void caLaKy_khongTin() throws Exception {
        assertThat(hoi(khoaCaLa, caLa, Duration.ZERO, null, false)).startsWith(KiemTraOcsp.KHONG_RO);
    }

    @Test
    void loHong2_traLoiCuPhatLai_khongTin() throws Exception {
        assertThat(hoi(khoaCa, ca, Duration.ofDays(1), null, false)).startsWith(KiemTraOcsp.KHONG_RO).contains("đã cũ");
    }

    @Test
    void traLoiCuHon10Phut_khongTin_conTrong10Phut_tot() throws Exception {
        assertThat(hoi(khoaCa, ca, Duration.ofMinutes(11), null, false)).contains("đã cũ");
        assertThat(hoi(khoaCa, ca, Duration.ofMinutes(8), null, false)).isEqualTo(KiemTraOcsp.TOT);
    }

    @Test
    void traLoiGhiGioTuongLai_khongTin() throws Exception {
        assertThat(hoi(khoaCa, ca, Duration.ofDays(-1), null, false)).contains("tương lai");
    }

    @Test
    void lapTruocNhungConHanDung_tot() throws Exception {
        assertThat(hoi(khoaCa, ca, Duration.ofDays(1), Duration.ofDays(1), false)).isEqualTo(KiemTraOcsp.TOT);
    }

    @Test
    void quaHanDung_khongTin() throws Exception {
        assertThat(hoi(khoaCa, ca, Duration.ofDays(2), Duration.ofHours(-1), false)).contains("quá hạn dùng");
    }

    private static KeyPair taoKhoa() throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        return g.generateKeyPair();
    }

    private static X509Certificate cap(
        PublicKey khoa,
        String chuThe,
        PrivateKey khoaCap,
        String benCap,
        boolean laCa,
        String diaChiOcsp,
        boolean kyOcsp,
        int soNgay
    ) throws Exception {
        long t = System.currentTimeMillis();
        var b = new JcaX509v3CertificateBuilder(
            new X500Name(benCap),
            BigInteger.valueOf(SERIAL.incrementAndGet()),
            new Date(t - 2L * 86_400_000L),
            new Date(t + soNgay * 86_400_000L),
            new X500Name(chuThe),
            khoa
        );
        b.addExtension(Extension.basicConstraints, true, new BasicConstraints(laCa));
        if (kyOcsp) {
            b.addExtension(Extension.extendedKeyUsage, false, new ExtendedKeyUsage(KeyPurposeId.id_kp_OCSPSigning));
        }
        if (diaChiOcsp != null) {
            b.addExtension(
                Extension.authorityInfoAccess,
                false,
                new AuthorityInformationAccess(AccessDescription.id_ad_ocsp, new GeneralName(GeneralName.uniformResourceIdentifier, diaChiOcsp))
            );
        }
        return new JcaX509CertificateConverter().getCertificate(b.build(new JcaContentSignerBuilder("SHA256withRSA").build(khoaCap)));
    }
}
