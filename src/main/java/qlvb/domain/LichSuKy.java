package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import qlvb.domain.enumeration.KetQuaKy;
import qlvb.domain.enumeration.LoaiKy;

/**
 * Lịch sử các lần ký, cả thành công và thất bại
 */
@Entity
@Table(name = "lich_su_ky")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LichSuKy implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ky")
    private LoaiKy loaiKy;

    @NotNull
    @Column(name = "thoi_gian", nullable = false)
    private Instant thoiGian;

    @Size(max = 64)
    @Column(name = "ma_bam_truoc", length = 64)
    private String maBamTruoc;

    @Size(max = 64)
    @Column(name = "ma_bam_sau", length = 64)
    private String maBamSau;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ket_qua", nullable = false)
    private KetQuaKy ketQua;

    @Size(max = 1000)
    @Column(name = "thong_bao", length = 1000)
    private String thongBao;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "vanBan" }, allowSetters = true)
    private TepVanBan tepVanBan;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "nguoiDung" }, allowSetters = true)
    private ChungThuSo chungThuSo;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public LichSuKy id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LoaiKy getLoaiKy() {
        return this.loaiKy;
    }

    public LichSuKy loaiKy(LoaiKy loaiKy) {
        this.setLoaiKy(loaiKy);
        return this;
    }

    public void setLoaiKy(LoaiKy loaiKy) {
        this.loaiKy = loaiKy;
    }

    public Instant getThoiGian() {
        return this.thoiGian;
    }

    public LichSuKy thoiGian(Instant thoiGian) {
        this.setThoiGian(thoiGian);
        return this;
    }

    public void setThoiGian(Instant thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getMaBamTruoc() {
        return this.maBamTruoc;
    }

    public LichSuKy maBamTruoc(String maBamTruoc) {
        this.setMaBamTruoc(maBamTruoc);
        return this;
    }

    public void setMaBamTruoc(String maBamTruoc) {
        this.maBamTruoc = maBamTruoc;
    }

    public String getMaBamSau() {
        return this.maBamSau;
    }

    public LichSuKy maBamSau(String maBamSau) {
        this.setMaBamSau(maBamSau);
        return this;
    }

    public void setMaBamSau(String maBamSau) {
        this.maBamSau = maBamSau;
    }

    public KetQuaKy getKetQua() {
        return this.ketQua;
    }

    public LichSuKy ketQua(KetQuaKy ketQua) {
        this.setKetQua(ketQua);
        return this;
    }

    public void setKetQua(KetQuaKy ketQua) {
        this.ketQua = ketQua;
    }

    public String getThongBao() {
        return this.thongBao;
    }

    public LichSuKy thongBao(String thongBao) {
        this.setThongBao(thongBao);
        return this;
    }

    public void setThongBao(String thongBao) {
        this.thongBao = thongBao;
    }

    public TepVanBan getTepVanBan() {
        return this.tepVanBan;
    }

    public void setTepVanBan(TepVanBan tepVanBan) {
        this.tepVanBan = tepVanBan;
    }

    public LichSuKy tepVanBan(TepVanBan tepVanBan) {
        this.setTepVanBan(tepVanBan);
        return this;
    }

    public NguoiDung getNguoiDung() {
        return this.nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public LichSuKy nguoiDung(NguoiDung nguoiDung) {
        this.setNguoiDung(nguoiDung);
        return this;
    }

    public ChungThuSo getChungThuSo() {
        return this.chungThuSo;
    }

    public void setChungThuSo(ChungThuSo chungThuSo) {
        this.chungThuSo = chungThuSo;
    }

    public LichSuKy chungThuSo(ChungThuSo chungThuSo) {
        this.setChungThuSo(chungThuSo);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LichSuKy)) {
            return false;
        }
        return getId() != null && getId().equals(((LichSuKy) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LichSuKy{" +
            "id=" + getId() +
            ", loaiKy='" + getLoaiKy() + "'" +
            ", thoiGian='" + getThoiGian() + "'" +
            ", maBamTruoc='" + getMaBamTruoc() + "'" +
            ", maBamSau='" + getMaBamSau() + "'" +
            ", ketQua='" + getKetQua() + "'" +
            ", thongBao='" + getThongBao() + "'" +
            "}";
    }
}
