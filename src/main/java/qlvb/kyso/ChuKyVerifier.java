package qlvb.kyso;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotation;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField;
import org.bouncycastle.asn1.x500.RDN;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.asn1.x500.style.IETFUtils;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.SignerInformation;
import org.bouncycastle.cms.jcajce.JcaSimpleSignerInfoVerifierBuilder;
import org.bouncycastle.operator.jcajce.JcaContentVerifierProviderBuilder;

/**
 * Kiểm tra từng chữ ký số trong tệp PDF: còn toàn vẹn (mã băm khớp), chữ ký có phủ hết tệp không,
 * chứng thư còn hạn tại thời điểm ký, chứng thư có dẫn được về một CA tin cậy (đi qua các CA trung gian gửi kèm
 * trong chữ ký), và – với CA công cộng như VNPT SmartCA – hỏi OCSP xem chứng thư có bị thu hồi không.
 */
public class ChuKyVerifier {

    /** CA thử nghiệm của hệ thống (CA ban đầu và CA cấp bổ sung từ màn quản trị). */
    private final java.util.List<X509Certificate> caTinCay;
    /** CA công cộng được tin (vd chuỗi VNPT SmartCA → CA gốc quốc gia), đặt ở luu-tru/chung-thu/cong-cong. */
    private final java.util.List<X509Certificate> caCongCong;
    private final boolean hoiOcsp;

    public ChuKyVerifier(X509Certificate caTinCay) {
        this(caTinCay == null ? java.util.List.of() : java.util.List.of(caTinCay));
    }

    public ChuKyVerifier(java.util.List<X509Certificate> caTinCay) {
        this(caTinCay, java.util.List.of(), false);
    }

    public ChuKyVerifier(java.util.List<X509Certificate> caTinCay, java.util.List<X509Certificate> caCongCong, boolean hoiOcsp) {
        this.caTinCay = caTinCay == null ? java.util.List.of() : java.util.List.copyOf(caTinCay);
        this.caCongCong = caCongCong == null ? java.util.List.of() : java.util.List.copyOf(caCongCong);
        this.hoiOcsp = hoiOcsp;
    }

    public record KetQuaChuKy(
        int stt,
        String nguoiKy,
        String toChucCap,
        String soSerial,
        Instant thoiDiemKy,
        boolean toanVen,
        boolean phuToanTep,
        boolean conHan,
        boolean tinCay,
        String loi,
        /** chức vụ (T), đơn vị (OU – O) và thời hạn ghi trong chứng thư của người ký */
        String chucVu,
        String donVi,
        Instant hieuLucTu,
        Instant hieuLucDen,
        /** chuỗi chứng thư dẫn về CA công cộng (không phải CA thử nghiệm của hệ thống) */
        boolean caCongCong,
        /** kết quả OCSP (KiemTraOcsp), null khi không hỏi */
        String ocsp,
        /** trang (đếm từ 1) có hình chữ ký hiển thị; null khi chữ ký ẩn */
        Integer trang
    ) {
        public boolean hopLe() {
            return toanVen && conHan && tinCay;
        }
    }

    public List<KetQuaChuKy> kiemTra(byte[] pdf) throws IOException {
        List<KetQuaChuKy> ketQua = new ArrayList<>();
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            int stt = 0;
            for (PDSignatureField truong : doc.getSignatureFields()) {
                PDSignature chuKy = truong.getSignature();
                if (chuKy == null) {
                    continue;
                }
                stt++;
                ketQua.add(kiemTraMot(stt, chuKy, pdf, trangHienThi(doc, truong)));
            }
        }
        return ketQua;
    }

    private KetQuaChuKy kiemTraMot(int stt, PDSignature chuKy, byte[] pdf, Integer trang) {
        Instant thoiDiem = chuKy.getSignDate() != null ? chuKy.getSignDate().toInstant() : null;
        int[] byteRange = chuKy.getByteRange();
        boolean phuToanTep = byteRange.length == 4 && (long) byteRange[2] + byteRange[3] == pdf.length;
        try {
            byte[] noiDungDaKy = chuKy.getSignedContent(pdf);
            CMSSignedData cms = new CMSSignedData(new CMSProcessableByteArray(noiDungDaKy), chuKy.getContents(pdf));
            SignerInformation signer = cms.getSignerInfos().getSigners().iterator().next();
            @SuppressWarnings("unchecked")
            Collection<X509CertificateHolder> khop = cms.getCertificates().getMatches(signer.getSID());
            X509CertificateHolder holder = khop.iterator().next();
            X509Certificate chungThu = new JcaX509CertificateConverter().getCertificate(holder);

            boolean toanVen;
            try {
                toanVen = signer.verify(new JcaSimpleSignerInfoVerifierBuilder().build(holder));
            } catch (Exception e) {
                toanVen = false;
            }
            boolean conHan = thoiDiem == null || holder.isValidOn(java.util.Date.from(thoiDiem));
            @SuppressWarnings("unchecked")
            Collection<X509CertificateHolder> kemTheo = cms.getCertificates().getMatches(null);
            Chuoi chuoi = dungChuoi(holder, kemTheo);
            String ocsp = hoiOcsp && chuoi.congCong() && chuoi.capTren() != null ? KiemTraOcsp.kiemTra(chungThu, chuoi.capTren()) : null;
            return new KetQuaChuKy(
                stt,
                layTen(holder.getSubject()),
                layTen(holder.getIssuer()),
                chungThu.getSerialNumber().toString(16).toUpperCase(),
                thoiDiem,
                toanVen,
                phuToanTep,
                conHan,
                chuoi.tinCay(),
                null,
                layTruong(holder.getSubject(), BCStyle.T),
                donVi(holder.getSubject()),
                holder.getNotBefore().toInstant(),
                holder.getNotAfter().toInstant(),
                chuoi.congCong(),
                ocsp,
                trang
            );
        } catch (Exception e) {
            return new KetQuaChuKy(stt, chuKy.getName(), null, null, thoiDiem, false, phuToanTep, false, false, e.getMessage(), null, null, null, null, false, null, trang);
        }
    }

    /**
     * Trang chứa hình hiển thị của chữ ký (ô có kích thước > 0). Ứng dụng ký bên ngoài (vd trang Ký số SmartCA) tự chọn chỗ
     * đặt, có khi ở góc trang 1 – báo số trang để người xem biết tìm ở đâu. Null khi chữ ký ẩn.
     */
    private static Integer trangHienThi(PDDocument doc, PDSignatureField truong) {
        for (PDAnnotationWidget o : truong.getWidgets()) {
            PDRectangle khung = o.getRectangle();
            if (khung == null || khung.getWidth() <= 0 || khung.getHeight() <= 0) {
                continue;
            }
            if (o.getPage() != null) {
                int i = doc.getPages().indexOf(o.getPage());
                if (i >= 0) {
                    return i + 1;
                }
            }
            int i = 0;
            for (PDPage trang : doc.getPages()) {
                i++;
                try {
                    for (PDAnnotation a : trang.getAnnotations()) {
                        if (a.getCOSObject() == o.getCOSObject()) {
                            return i;
                        }
                    }
                } catch (IOException e) {
                    // bỏ qua trang hỏng, tìm tiếp
                }
            }
        }
        return null;
    }

    /** Kết quả dựng chuỗi: có về tới CA tin cậy không, CA đó là công cộng hay thử nghiệm, và CA cấp trực tiếp cho người ký. */
    private record Chuoi(boolean tinCay, boolean congCong, X509Certificate capTren) {}

    /**
     * Leo từ chứng thư người ký lên: ở mỗi bậc, nếu được một CA tin cậy ký trực tiếp thì dừng; nếu không, tìm CA trung gian
     * trong các chứng thư gửi kèm chữ ký (vd "VNPT SmartCA" do CA gốc quốc gia cấp) rồi leo tiếp. Tối đa 5 bậc.
     */
    private Chuoi dungChuoi(X509CertificateHolder la, Collection<X509CertificateHolder> kemTheo) {
        X509CertificateHolder hienTai = la;
        X509Certificate capTrenCuaLa = null;
        for (int bac = 0; bac < 5; bac++) {
            for (boolean congCong : new boolean[] { false, true }) {
                for (X509Certificate ca : congCong ? caCongCong : caTinCay) {
                    if (kyBoi(hienTai, ca)) {
                        return new Chuoi(true, congCong, bac == 0 ? ca : capTrenCuaLa);
                    }
                }
            }
            X509CertificateHolder cha = null;
            for (X509CertificateHolder h : kemTheo) {
                if (!h.equals(hienTai) && h.getSubject().equals(hienTai.getIssuer()) && kyBoi(hienTai, h)) {
                    cha = h;
                    break;
                }
            }
            if (cha == null) {
                return new Chuoi(false, false, capTrenCuaLa);
            }
            if (bac == 0) {
                try {
                    capTrenCuaLa = new JcaX509CertificateConverter().getCertificate(cha);
                } catch (Exception e) {
                    return new Chuoi(false, false, null);
                }
            }
            hienTai = cha;
        }
        return new Chuoi(false, false, capTrenCuaLa);
    }

    private static boolean kyBoi(X509CertificateHolder con, X509Certificate ca) {
        try {
            return (
                con.getIssuer().equals(X500Name.getInstance(ca.getSubjectX500Principal().getEncoded())) &&
                con.isSignatureValid(new JcaContentVerifierProviderBuilder().build(ca.getPublicKey()))
            );
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean kyBoi(X509CertificateHolder con, X509CertificateHolder ca) {
        try {
            return con.isSignatureValid(new JcaContentVerifierProviderBuilder().build(ca));
        } catch (Exception e) {
            return false;
        }
    }

    private static String layTruong(X500Name ten, org.bouncycastle.asn1.ASN1ObjectIdentifier truong) {
        RDN[] rdn = ten.getRDNs(truong);
        return rdn.length > 0 ? IETFUtils.valueToString(rdn[0].getFirst().getValue()) : null;
    }

    /** Đơn vị hiển thị như iOffice: "Phòng – Cơ quan" (OU – O), thiếu phần nào thì bỏ phần đó. */
    private static String donVi(X500Name ten) {
        String phong = layTruong(ten, BCStyle.OU);
        String coQuan = layTruong(ten, BCStyle.O);
        if (phong == null || phong.equals(coQuan)) {
            return coQuan;
        }
        return coQuan == null ? phong : phong + " - " + coQuan;
    }

    private static String layTen(X500Name ten) {
        RDN[] rdn = ten.getRDNs(BCStyle.CN);
        return rdn.length > 0 ? IETFUtils.valueToString(rdn[0].getFirst().getValue()) : ten.toString();
    }
}
