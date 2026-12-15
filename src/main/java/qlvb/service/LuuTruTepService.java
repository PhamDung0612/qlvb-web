package qlvb.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.stereotype.Service;
import qlvb.config.ApplicationProperties;

/**
 * Lưu tệp văn bản trên ổ đĩa (thư mục cấu hình {@code application.ky-so.thu-muc-luu-tru}).
 * CSDL chỉ giữ đường dẫn tương đối và mã băm SHA-256; mỗi lần ký sinh một tệp mới, tệp cũ giữ lại làm phiên bản.
 */
@Service
public class LuuTruTepService {

    private final Path goc;

    public LuuTruTepService(ApplicationProperties properties) {
        this.goc = Path.of(properties.getKySo().getThuMucLuuTru()).toAbsolutePath().normalize();
    }

    public Path thuMucGoc() {
        return goc;
    }

    /** Ghi nội dung vào {@code van-ban/<vanBanId>/<uuid>.pdf}, trả về đường dẫn tương đối. */
    public String luu(Long vanBanId, byte[] noiDung) {
        String tuongDoi = "van-ban/" + vanBanId + "/" + UUID.randomUUID() + ".pdf";
        Path tep = giaiDuongDan(tuongDoi);
        try {
            Files.createDirectories(tep.getParent());
            Files.write(tep, noiDung);
        } catch (IOException e) {
            throw new UncheckedIOException("Không ghi được tệp " + tuongDoi, e);
        }
        return tuongDoi;
    }

    public byte[] doc(String duongDan) {
        try {
            return Files.readAllBytes(giaiDuongDan(duongDan));
        } catch (IOException e) {
            throw new UncheckedIOException("Không đọc được tệp " + duongDan, e);
        }
    }

    public Path giaiDuongDan(String duongDan) {
        Path tep = goc.resolve(duongDan).normalize();
        if (!tep.startsWith(goc)) {
            throw new IllegalArgumentException("Đường dẫn nằm ngoài thư mục lưu trữ: " + duongDan);
        }
        return tep;
    }

    public static String sha256(byte[] noiDung) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(noiDung));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
