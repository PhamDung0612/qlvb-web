package qlvb.kyso;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collections;

/**
 * Khóa bí mật và chuỗi chứng thư của người ký, đọc từ tệp PKCS#12 (.p12).
 * Phần tử đầu của {@code chuoiChungThu} là chứng thư của chính người ký.
 */
public record KhoaKy(PrivateKey khoaBiMat, X509Certificate[] chuoiChungThu) {
    public X509Certificate chungThu() {
        return chuoiChungThu[0];
    }

    public static KhoaKy docTepP12(Path tep, char[] matKhau) throws IOException, GeneralSecurityException {
        try (InputStream in = Files.newInputStream(tep)) {
            return docP12(in, matKhau);
        }
    }

    public static KhoaKy docP12(InputStream in, char[] matKhau) throws IOException, GeneralSecurityException {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(in, matKhau);
        for (String alias : Collections.list(ks.aliases())) {
            if (ks.isKeyEntry(alias)) {
                PrivateKey khoa = (PrivateKey) ks.getKey(alias, matKhau);
                Certificate[] chuoi = ks.getCertificateChain(alias);
                X509Certificate[] x509 = Arrays.stream(chuoi).map(c -> (X509Certificate) c).toArray(X509Certificate[]::new);
                return new KhoaKy(khoa, x509);
            }
        }
        throw new GeneralSecurityException("Tệp .p12 không chứa khóa bí mật");
    }
}
