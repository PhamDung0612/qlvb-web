package qlvb.kyso;

import java.io.IOException;
import java.io.InputStream;

/**
 * Nơi tạo chữ ký: nhận phần dữ liệu cần ký của tệp PDF (theo ByteRange), trả về khối CMS.
 * Bản cài đặt hiện tại dùng tệp .p12 trên máy chủ ({@link P12KySoProvider}); ký số từ xa
 * hay USB token chỉ cần một cài đặt khác của giao diện này.
 */
public interface KySoProvider {
    byte[] taoChuKyCms(InputStream noiDungCanKy) throws IOException;
}
