package qlvb.service;

/** Vi phạm quy tắc nghiệp vụ (chưa đến lượt ký, sai trạng thái, thiếu chứng thư...). Trả về 400 kèm thông báo. */
public class NghiepVuException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NghiepVuException(String thongBao) {
        super(thongBao);
    }
}
