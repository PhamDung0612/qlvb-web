package qlvb.kyso;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bouncycastle.asn1.ASN1IA5String;
import org.bouncycastle.asn1.x509.AccessDescription;
import org.bouncycastle.asn1.x509.AuthorityInformationAccess;
import org.bouncycastle.asn1.x509.ExtendedKeyUsage;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.KeyPurposeId;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509ExtensionUtils;
import org.bouncycastle.cert.ocsp.BasicOCSPResp;
import org.bouncycastle.cert.ocsp.CertificateID;
import org.bouncycastle.cert.ocsp.CertificateStatus;
import org.bouncycastle.cert.ocsp.OCSPReq;
import org.bouncycastle.cert.ocsp.OCSPReqBuilder;
import org.bouncycastle.cert.ocsp.OCSPResp;
import org.bouncycastle.cert.ocsp.RevokedStatus;
import org.bouncycastle.cert.ocsp.SingleResp;
import org.bouncycastle.operator.jcajce.JcaContentVerifierProviderBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;

/**
 * Hỏi trực tuyến tình trạng thu hồi của một chứng thư (OCSP – RFC 6960) theo địa chỉ ghi trong chính chứng thư
 * (phần Authority Information Access). Câu trả lời chỉ được tin khi:
 * <ul>
 *   <li>có chữ ký của CA cấp, hoặc của máy chủ OCSP mà CA cấp đã ủy quyền – chứng thư máy chủ phải có quyền
 *   "ký OCSP" (id-kp-OCSPSigning) và còn hạn; chứng thư bình thường do cùng CA cấp (của bất kỳ người dùng nào) không được;</li>
 *   <li>còn "mới": không ghi thời điểm ở tương lai; có hạn dùng (nextUpdate) thì chưa quá hạn; không có hạn dùng
 *   (như VNPT – trả lời thời gian thực) thì lập chưa quá 10 phút – chống phát lại một câu trả lời "TỐT" cũ.</li>
 * </ul>
 * Chỉ dùng cho chứng thư của CA công cộng (vd VNPT SmartCA); CA thử nghiệm của hệ thống không có dịch vụ OCSP.
 */
public final class KiemTraOcsp {

    public static final String TOT = "TOT";
    public static final String THU_HOI = "THU_HOI";
    public static final String KHONG_CO_DICH_VU = "KHONG_CO_DICH_VU";
    public static final String KHONG_RO = "KHONG_RO";

    /** Ghi nhớ kết quả chắc chắn 10 phút để mở văn bản nhiều lần không phải hỏi lại VNPT. */
    private static final Duration GHI_NHO = Duration.ofMinutes(10);
    /** Câu trả lời không ghi hạn dùng thì phải lập trong khoảng này (máy chủ OCSP thời gian thực). */
    static final Duration TOI_DA_CU = Duration.ofMinutes(10);
    /** Cho phép đồng hồ máy chủ OCSP và máy mình lệch nhau. */
    static final Duration LECH_DONG_HO = Duration.ofMinutes(5);
    private static final Map<String, Map.Entry<Instant, String>> DA_HOI = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(6))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    private KiemTraOcsp() {}

    /** TOT | THU_HOI: thời điểm | KHONG_CO_DICH_VU | KHONG_RO: lý do. */
    public static String kiemTra(X509Certificate chungThu, X509Certificate capTren) {
        String khoa = chungThu.getIssuerX500Principal().getName() + "#" + chungThu.getSerialNumber();
        Map.Entry<Instant, String> cu = DA_HOI.get(khoa);
        if (cu != null && cu.getKey().plus(GHI_NHO).isAfter(Instant.now())) {
            return cu.getValue();
        }
        String ketQua = hoi(chungThu, capTren);
        if (ketQua.startsWith(TOT) || ketQua.startsWith(THU_HOI)) {
            DA_HOI.put(khoa, Map.entry(Instant.now(), ketQua));
        }
        return ketQua;
    }

    private static String hoi(X509Certificate chungThu, X509Certificate capTren) {
        String diaChi;
        try {
            diaChi = diaChiOcsp(chungThu);
        } catch (Exception e) {
            return KHONG_RO + ": không đọc được địa chỉ OCSP trong chứng thư";
        }
        if (diaChi == null) {
            return KHONG_CO_DICH_VU;
        }
        try {
            CertificateID id = new CertificateID(
                new JcaDigestCalculatorProviderBuilder().build().get(CertificateID.HASH_SHA1),
                new JcaX509CertificateHolder(capTren),
                chungThu.getSerialNumber()
            );
            OCSPReq yeuCau = new OCSPReqBuilder().addRequest(id).build();
            HttpResponse<byte[]> traLoi = HTTP.send(
                HttpRequest.newBuilder(URI.create(diaChi))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/ocsp-request")
                    .header("Accept", "application/ocsp-response")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(yeuCau.getEncoded()))
                    .build(),
                HttpResponse.BodyHandlers.ofByteArray()
            );
            if (traLoi.statusCode() != 200) {
                return KHONG_RO + ": máy chủ OCSP trả HTTP " + traLoi.statusCode();
            }
            OCSPResp resp = new OCSPResp(traLoi.body());
            if (resp.getStatus() != OCSPResp.SUCCESSFUL) {
                return KHONG_RO + ": máy chủ OCSP từ chối yêu cầu (mã " + resp.getStatus() + ")";
            }
            BasicOCSPResp co = (BasicOCSPResp) resp.getResponseObject();
            if (!phanHoiDangTin(co, capTren)) {
                return KHONG_RO + ": phản hồi OCSP không có chữ ký của CA hay máy chủ OCSP được CA ủy quyền";
            }
            for (SingleResp s : co.getResponses()) {
                // đúng chứng thư đang hỏi: cùng CA cấp (băm tên + khóa) và cùng số serial
                if (!s.getCertID().equals(id)) {
                    continue;
                }
                String cu = khongConMoi(s, Instant.now());
                if (cu != null) {
                    return KHONG_RO + ": " + cu;
                }
                Object tt = s.getCertStatus();
                if (tt == CertificateStatus.GOOD) {
                    return TOT;
                }
                if (tt instanceof RevokedStatus thuHoi) {
                    return THU_HOI + ": " + thuHoi.getRevocationTime().toInstant();
                }
                return KHONG_RO + ": CA không nhận ra chứng thư này";
            }
            return KHONG_RO + ": phản hồi OCSP không có chứng thư cần hỏi";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return KHONG_RO + ": bị ngắt khi hỏi OCSP";
        } catch (Exception e) {
            return KHONG_RO + ": không hỏi được máy chủ OCSP (" + e.getClass().getSimpleName() + ")";
        }
    }

    /** Lý do câu trả lời không còn dùng được (cũ, ở tương lai, quá hạn dùng); null nếu còn mới. */
    static String khongConMoi(SingleResp s, Instant bayGio) {
        Instant lap = s.getThisUpdate().toInstant();
        if (lap.isAfter(bayGio.plus(LECH_DONG_HO))) {
            return "phản hồi OCSP ghi thời điểm ở tương lai (" + lap + ")";
        }
        if (s.getNextUpdate() != null) {
            Instant han = s.getNextUpdate().toInstant();
            return han.plus(LECH_DONG_HO).isBefore(bayGio) ? "phản hồi OCSP đã quá hạn dùng (" + han + ")" : null;
        }
        return lap.plus(TOI_DA_CU).isBefore(bayGio) ? "phản hồi OCSP đã cũ (lập lúc " + lap + "), có thể bị phát lại" : null;
    }

    /**
     * Phản hồi do chính CA cấp ký, hoặc do máy chủ OCSP được CA cấp ủy quyền: chứng thư máy chủ do CA cấp ký,
     * còn hạn và có quyền "ký OCSP". Chỉ "do cùng CA cấp" là chưa đủ – mọi người dùng của CA đó đều có chứng thư như vậy.
     */
    private static boolean phanHoiDangTin(BasicOCSPResp co, X509Certificate capTren) {
        try {
            if (co.isSignatureValid(new JcaContentVerifierProviderBuilder().build(capTren.getPublicKey()))) {
                return true;
            }
        } catch (Exception e) {
            // thử máy chủ OCSP được ủy quyền
        }
        for (X509CertificateHolder uyQuyen : co.getCerts()) {
            try {
                ExtendedKeyUsage quyen = ExtendedKeyUsage.fromExtensions(uyQuyen.getExtensions());
                if (
                    uyQuyen.isSignatureValid(new JcaContentVerifierProviderBuilder().build(capTren.getPublicKey())) &&
                    uyQuyen.isValidOn(new Date()) &&
                    quyen != null &&
                    quyen.hasKeyPurposeId(KeyPurposeId.id_kp_OCSPSigning) &&
                    co.isSignatureValid(new JcaContentVerifierProviderBuilder().build(uyQuyen))
                ) {
                    return true;
                }
            } catch (Exception e) {
                // thử chứng thư tiếp theo
            }
        }
        return false;
    }

    static String diaChiOcsp(X509Certificate chungThu) throws java.io.IOException {
        byte[] phan = chungThu.getExtensionValue(Extension.authorityInfoAccess.getId());
        if (phan == null) {
            return null;
        }
        AuthorityInformationAccess aia = AuthorityInformationAccess.getInstance(JcaX509ExtensionUtils.parseExtensionValue(phan));
        for (AccessDescription ad : aia.getAccessDescriptions()) {
            if (
                AccessDescription.id_ad_ocsp.equals(ad.getAccessMethod()) &&
                ad.getAccessLocation().getTagNo() == GeneralName.uniformResourceIdentifier
            ) {
                return ASN1IA5String.getInstance(ad.getAccessLocation().getName()).getString();
            }
        }
        return null;
    }
}
