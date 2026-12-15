package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import qlvb.domain.enumeration.TrangThaiChungThu;

/**
 * Chứng thư số của người ký; tệp .p12 nằm trên máy chủ, không trả ra API
 */
@Entity
@Table(name = "chung_thu_so")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChungThuSo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 100)
    @Column(name = "so_serial", length = 100, nullable = false, unique = true)
    private String soSerial;

    @Size(max = 500)
    @Column(name = "chu_the", length = 500)
    private String chuThe;

    @Size(max = 500)
    @Column(name = "to_chuc_cap", length = 500)
    private String toChucCap;

    @Column(name = "hieu_luc_tu")
    private Instant hieuLucTu;

    @Column(name = "hieu_luc_den")
    private Instant hieuLucDen;

    @Size(max = 500)
    @Column(name = "duong_dan_tep", length = 500)
    private String duongDanTep;

    @Size(max = 500)
    @Column(name = "mat_khau_tep", length = 500)
    private String matKhauTep;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiChungThu trangThai;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiDung;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ChungThuSo id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSoSerial() {
        return this.soSerial;
    }

    public ChungThuSo soSerial(String soSerial) {
        this.setSoSerial(soSerial);
        return this;
    }

    public void setSoSerial(String soSerial) {
        this.soSerial = soSerial;
    }

    public String getChuThe() {
        return this.chuThe;
    }

    public ChungThuSo chuThe(String chuThe) {
        this.setChuThe(chuThe);
        return this;
    }

    public void setChuThe(String chuThe) {
        this.chuThe = chuThe;
    }

    public String getToChucCap() {
        return this.toChucCap;
    }

    public ChungThuSo toChucCap(String toChucCap) {
        this.setToChucCap(toChucCap);
        return this;
    }

    public void setToChucCap(String toChucCap) {
        this.toChucCap = toChucCap;
    }

    public Instant getHieuLucTu() {
        return this.hieuLucTu;
    }

    public ChungThuSo hieuLucTu(Instant hieuLucTu) {
        this.setHieuLucTu(hieuLucTu);
        return this;
    }

    public void setHieuLucTu(Instant hieuLucTu) {
        this.hieuLucTu = hieuLucTu;
    }

    public Instant getHieuLucDen() {
        return this.hieuLucDen;
    }

    public ChungThuSo hieuLucDen(Instant hieuLucDen) {
        this.setHieuLucDen(hieuLucDen);
        return this;
    }

    public void setHieuLucDen(Instant hieuLucDen) {
        this.hieuLucDen = hieuLucDen;
    }

    public String getDuongDanTep() {
        return this.duongDanTep;
    }

    public ChungThuSo duongDanTep(String duongDanTep) {
        this.setDuongDanTep(duongDanTep);
        return this;
    }

    public void setDuongDanTep(String duongDanTep) {
        this.duongDanTep = duongDanTep;
    }

    public String getMatKhauTep() {
        return this.matKhauTep;
    }

    public ChungThuSo matKhauTep(String matKhauTep) {
        this.setMatKhauTep(matKhauTep);
        return this;
    }

    public void setMatKhauTep(String matKhauTep) {
        this.matKhauTep = matKhauTep;
    }

    public TrangThaiChungThu getTrangThai() {
        return this.trangThai;
    }

    public ChungThuSo trangThai(TrangThaiChungThu trangThai) {
        this.setTrangThai(trangThai);
        return this;
    }

    public void setTrangThai(TrangThaiChungThu trangThai) {
        this.trangThai = trangThai;
    }

    public NguoiDung getNguoiDung() {
        return this.nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public ChungThuSo nguoiDung(NguoiDung nguoiDung) {
        this.setNguoiDung(nguoiDung);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChungThuSo)) {
            return false;
        }
        return getId() != null && getId().equals(((ChungThuSo) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChungThuSo{" +
            "id=" + getId() +
            ", soSerial='" + getSoSerial() + "'" +
            ", chuThe='" + getChuThe() + "'" +
            ", toChucCap='" + getToChucCap() + "'" +
            ", hieuLucTu='" + getHieuLucTu() + "'" +
            ", hieuLucDen='" + getHieuLucDen() + "'" +
            ", duongDanTep='" + getDuongDanTep() + "'" +
            ", matKhauTep='" + getMatKhauTep() + "'" +
            ", trangThai='" + getTrangThai() + "'" +
            "}";
    }
}
