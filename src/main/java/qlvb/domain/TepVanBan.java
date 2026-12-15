package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import qlvb.domain.enumeration.TrangThaiKyTep;

/**
 * Tệp PDF của văn bản
 */
@Entity
@Table(name = "tep_van_ban")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TepVanBan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "ten_tep", length = 255, nullable = false)
    private String tenTep;

    @NotNull
    @Size(max = 500)
    @Column(name = "duong_dan", length = 500, nullable = false)
    private String duongDan;

    @Column(name = "kich_thuoc")
    private Long kichThuoc;

    @Size(max = 64)
    @Column(name = "ma_bam", length = 64)
    private String maBam;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_ky", nullable = false)
    private TrangThaiKyTep trangThaiKy;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "donVi", "soVanBan", "nguoiTao", "nguoiXuLy" }, allowSetters = true)
    private VanBan vanBan;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public TepVanBan id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenTep() {
        return this.tenTep;
    }

    public TepVanBan tenTep(String tenTep) {
        this.setTenTep(tenTep);
        return this;
    }

    public void setTenTep(String tenTep) {
        this.tenTep = tenTep;
    }

    public String getDuongDan() {
        return this.duongDan;
    }

    public TepVanBan duongDan(String duongDan) {
        this.setDuongDan(duongDan);
        return this;
    }

    public void setDuongDan(String duongDan) {
        this.duongDan = duongDan;
    }

    public Long getKichThuoc() {
        return this.kichThuoc;
    }

    public TepVanBan kichThuoc(Long kichThuoc) {
        this.setKichThuoc(kichThuoc);
        return this;
    }

    public void setKichThuoc(Long kichThuoc) {
        this.kichThuoc = kichThuoc;
    }

    public String getMaBam() {
        return this.maBam;
    }

    public TepVanBan maBam(String maBam) {
        this.setMaBam(maBam);
        return this;
    }

    public void setMaBam(String maBam) {
        this.maBam = maBam;
    }

    public TrangThaiKyTep getTrangThaiKy() {
        return this.trangThaiKy;
    }

    public TepVanBan trangThaiKy(TrangThaiKyTep trangThaiKy) {
        this.setTrangThaiKy(trangThaiKy);
        return this;
    }

    public void setTrangThaiKy(TrangThaiKyTep trangThaiKy) {
        this.trangThaiKy = trangThaiKy;
    }

    public VanBan getVanBan() {
        return this.vanBan;
    }

    public void setVanBan(VanBan vanBan) {
        this.vanBan = vanBan;
    }

    public TepVanBan vanBan(VanBan vanBan) {
        this.setVanBan(vanBan);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TepVanBan)) {
            return false;
        }
        return getId() != null && getId().equals(((TepVanBan) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TepVanBan{" +
            "id=" + getId() +
            ", tenTep='" + getTenTep() + "'" +
            ", duongDan='" + getDuongDan() + "'" +
            ", kichThuoc=" + getKichThuoc() +
            ", maBam='" + getMaBam() + "'" +
            ", trangThaiKy='" + getTrangThaiKy() + "'" +
            "}";
    }
}
