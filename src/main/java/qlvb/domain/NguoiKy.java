package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import qlvb.domain.enumeration.LoaiKy;

/**
 * Thiết lập người ký cho từng tệp, ký theo thuTu
 */
@Entity
@Table(name = "nguoi_ky")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NguoiKy implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ky", nullable = false)
    private LoaiKy loaiKy;

    @NotNull
    @Column(name = "thu_tu", nullable = false)
    private Integer thuTu;

    @NotNull
    @Column(name = "da_ky", nullable = false)
    private Boolean daKy;

    @Column(name = "thoi_gian_thiet_lap")
    private Instant thoiGianThietLap;

    @Column(name = "thoi_gian_ky")
    private Instant thoiGianKy;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "vanBan" }, allowSetters = true)
    private TepVanBan tepVanBan;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiDung;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public NguoiKy id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LoaiKy getLoaiKy() {
        return this.loaiKy;
    }

    public NguoiKy loaiKy(LoaiKy loaiKy) {
        this.setLoaiKy(loaiKy);
        return this;
    }

    public void setLoaiKy(LoaiKy loaiKy) {
        this.loaiKy = loaiKy;
    }

    public Integer getThuTu() {
        return this.thuTu;
    }

    public NguoiKy thuTu(Integer thuTu) {
        this.setThuTu(thuTu);
        return this;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }

    public Boolean getDaKy() {
        return this.daKy;
    }

    public NguoiKy daKy(Boolean daKy) {
        this.setDaKy(daKy);
        return this;
    }

    public void setDaKy(Boolean daKy) {
        this.daKy = daKy;
    }

    public Instant getThoiGianThietLap() {
        return this.thoiGianThietLap;
    }

    public NguoiKy thoiGianThietLap(Instant thoiGianThietLap) {
        this.setThoiGianThietLap(thoiGianThietLap);
        return this;
    }

    public void setThoiGianThietLap(Instant thoiGianThietLap) {
        this.thoiGianThietLap = thoiGianThietLap;
    }

    public Instant getThoiGianKy() {
        return this.thoiGianKy;
    }

    public NguoiKy thoiGianKy(Instant thoiGianKy) {
        this.setThoiGianKy(thoiGianKy);
        return this;
    }

    public void setThoiGianKy(Instant thoiGianKy) {
        this.thoiGianKy = thoiGianKy;
    }

    public TepVanBan getTepVanBan() {
        return this.tepVanBan;
    }

    public void setTepVanBan(TepVanBan tepVanBan) {
        this.tepVanBan = tepVanBan;
    }

    public NguoiKy tepVanBan(TepVanBan tepVanBan) {
        this.setTepVanBan(tepVanBan);
        return this;
    }

    public NguoiDung getNguoiDung() {
        return this.nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public NguoiKy nguoiDung(NguoiDung nguoiDung) {
        this.setNguoiDung(nguoiDung);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NguoiKy)) {
            return false;
        }
        return getId() != null && getId().equals(((NguoiKy) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NguoiKy{" +
            "id=" + getId() +
            ", loaiKy='" + getLoaiKy() + "'" +
            ", thuTu=" + getThuTu() +
            ", daKy='" + getDaKy() + "'" +
            ", thoiGianThietLap='" + getThoiGianThietLap() + "'" +
            ", thoiGianKy='" + getThoiGianKy() + "'" +
            "}";
    }
}
