package qlvb.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

/**
 * Một lượt ký NGOÀI hệ thống (ví dụ bằng ứng dụng VNPT SmartCA): người ký tải về đúng phiên bản tệp, ký bằng công cụ của
 * nhà cung cấp rồi tải lên. Bản ghi giữ mã băm bản đã giao ra để đối chiếu khi tải lên và khóa tệp trong lúc chờ.
 * Bảng tự viết (không sinh từ JDL).
 */
@Entity
@Table(name = "giao_dich_ky_ngoai")
public class GiaoDichKyNgoai implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String DANG_CHO = "DANG_CHO";
    public static final String DA_XONG = "DA_XONG";
    public static final String DA_HUY = "DA_HUY";
    public static final String HET_HAN = "HET_HAN";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tep_van_ban_id", nullable = false)
    private TepVanBan tepVanBan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "nguoi_dung_id", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne
    @JoinColumn(name = "chung_thu_so_id")
    private ChungThuSo chungThuSo;

    /** SHA-256 của đúng phiên bản tệp đã giao cho người ký */
    @Column(name = "ma_bam_giao", length = 64, nullable = false)
    private String maBamGiao;

    @Column(name = "tao_luc", nullable = false)
    private Instant taoLuc;

    @Column(name = "han_luc", nullable = false)
    private Instant hanLuc;

    @Column(name = "trang_thai", length = 20, nullable = false)
    private String trangThai;

    public Long getId() {
        return id;
    }

    public TepVanBan getTepVanBan() {
        return tepVanBan;
    }

    public void setTepVanBan(TepVanBan tepVanBan) {
        this.tepVanBan = tepVanBan;
    }

    public NguoiDung getNguoiDung() {
        return nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public ChungThuSo getChungThuSo() {
        return chungThuSo;
    }

    public void setChungThuSo(ChungThuSo chungThuSo) {
        this.chungThuSo = chungThuSo;
    }

    public String getMaBamGiao() {
        return maBamGiao;
    }

    public void setMaBamGiao(String maBamGiao) {
        this.maBamGiao = maBamGiao;
    }

    public Instant getTaoLuc() {
        return taoLuc;
    }

    public void setTaoLuc(Instant taoLuc) {
        this.taoLuc = taoLuc;
    }

    public Instant getHanLuc() {
        return hanLuc;
    }

    public void setHanLuc(Instant hanLuc) {
        this.hanLuc = hanLuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    /** Đang chờ và chưa quá hạn. */
    public boolean dangHieuLuc(Instant bayGio) {
        return DANG_CHO.equals(trangThai) && hanLuc.isAfter(bayGio);
    }
}
