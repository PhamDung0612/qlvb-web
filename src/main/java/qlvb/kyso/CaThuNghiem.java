package qlvb.kyso;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.X500NameBuilder;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.ExtendedKeyUsage;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.KeyPurposeId;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

/**
 * CA tự lập chỉ dùng cho bản demo: thay cho nhà cung cấp chứng thư số thật (USB token, HSM, ký số từ xa).
 * Cấp chứng thư cá nhân / tổ chức và đóng gói thành tệp .p12 có mật khẩu.
 */
public class CaThuNghiem {

    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final KhoaKy khoaCa;

    private CaThuNghiem(KhoaKy khoaCa) {
        this.khoaCa = khoaCa;
    }

    public X509Certificate chungThuCa() {
        return khoaCa.chungThu();
    }

    /** Tạo CA mới (tự ký), hiệu lực 10 năm. */
    public static CaThuNghiem taoMoi(String tenCa) throws GeneralSecurityException {
        KeyPair khoa = taoCapKhoa();
        X500Name ten = new X500NameBuilder(BCStyle.INSTANCE).addRDN(BCStyle.CN, tenCa).addRDN(BCStyle.O, "QLVB demo").addRDN(BCStyle.C, "VN").build();
        Instant bayGio = Instant.now();
        JcaX509v3CertificateBuilder b = new JcaX509v3CertificateBuilder(
            ten,
            soSerial(),
            Date.from(bayGio.minus(1, ChronoUnit.DAYS)),
            Date.from(bayGio.plus(3650, ChronoUnit.DAYS)),
            ten,
            khoa.getPublic()
        );
        try {
            b.addExtension(Extension.basicConstraints, true, new BasicConstraints(true));
            b.addExtension(Extension.keyUsage, true, new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign));
            X509Certificate ca = new JcaX509CertificateConverter().getCertificate(b.build(nguoiKy(khoa)));
            return new CaThuNghiem(new KhoaKy(khoa.getPrivate(), new X509Certificate[] { ca }));
        } catch (IOException | OperatorCreationException e) {
            throw new GeneralSecurityException("Không tạo được CA thử nghiệm", e);
        }
    }

    public static CaThuNghiem docP12(Path tep, char[] matKhau) throws IOException, GeneralSecurityException {
        return new CaThuNghiem(KhoaKy.docTepP12(tep, matKhau));
    }

    public static X509Certificate docChungThu(Path tep) throws IOException, GeneralSecurityException {
        try (var in = Files.newInputStream(tep)) {
            return (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(in);
        }
    }

    /**
     * Cấp chứng thư ký số cho một cá nhân (CN = họ tên, T = chức vụ, OU = phòng, O = cơ quan)
     * hoặc cho tổ chức (chucVu và phong để null), hiệu lực 2 năm.
     */
    public KhoaKy capChungThu(String hoTen, String chucVu, String phong, String coQuan) throws GeneralSecurityException {
        KeyPair khoa = taoCapKhoa();
        X500NameBuilder ten = new X500NameBuilder(BCStyle.INSTANCE).addRDN(BCStyle.CN, hoTen);
        if (chucVu != null) {
            ten.addRDN(BCStyle.T, chucVu);
        }
        if (phong != null) {
            ten.addRDN(BCStyle.OU, phong);
        }
        ten.addRDN(BCStyle.O, coQuan).addRDN(BCStyle.C, "VN");
        Instant bayGio = Instant.now();
        JcaX509v3CertificateBuilder b = new JcaX509v3CertificateBuilder(
            khoaCa.chungThu(),
            soSerial(),
            Date.from(bayGio.minus(1, ChronoUnit.DAYS)),
            Date.from(bayGio.plus(730, ChronoUnit.DAYS)),
            ten.build(),
            khoa.getPublic()
        );
        try {
            b.addExtension(Extension.basicConstraints, true, new BasicConstraints(false));
            b.addExtension(Extension.keyUsage, true, new KeyUsage(KeyUsage.digitalSignature | KeyUsage.nonRepudiation));
            b.addExtension(Extension.extendedKeyUsage, false, new ExtendedKeyUsage(KeyPurposeId.id_kp_emailProtection));
            X509Certificate cert = new JcaX509CertificateConverter().getCertificate(b.build(nguoiKy(khoaCa)));
            return new KhoaKy(khoa.getPrivate(), new X509Certificate[] { cert, khoaCa.chungThu() });
        } catch (IOException | OperatorCreationException e) {
            throw new GeneralSecurityException("Không cấp được chứng thư cho " + hoTen, e);
        }
    }

    public void luuP12(Path tep, char[] matKhau) throws IOException, GeneralSecurityException {
        luuP12(khoaCa, tep, matKhau);
    }

    public static void luuP12(KhoaKy khoa, Path tep, char[] matKhau) throws IOException, GeneralSecurityException {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        ks.setKeyEntry("ky-so", khoa.khoaBiMat(), matKhau, khoa.chuoiChungThu());
        Files.createDirectories(tep.getParent());
        try (OutputStream out = Files.newOutputStream(tep)) {
            ks.store(out, matKhau);
        }
    }

    public void luuChungThuCa(Path tep) throws IOException, GeneralSecurityException {
        Files.createDirectories(tep.getParent());
        Files.write(tep, khoaCa.chungThu().getEncoded());
    }

    private static KeyPair taoCapKhoa() throws GeneralSecurityException {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        return gen.generateKeyPair();
    }

    private static BigInteger soSerial() {
        return new BigInteger(64, NGAU_NHIEN).abs().add(BigInteger.ONE);
    }

    private static org.bouncycastle.operator.ContentSigner nguoiKy(KeyPair khoa) throws OperatorCreationException {
        return new JcaContentSignerBuilder("SHA256withRSA").build(khoa.getPrivate());
    }

    private static org.bouncycastle.operator.ContentSigner nguoiKy(KhoaKy khoa) throws OperatorCreationException {
        return new JcaContentSignerBuilder("SHA256withRSA").build(khoa.khoaBiMat());
    }
}
