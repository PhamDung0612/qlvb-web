package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import qlvb.domain.enumeration.HuongVanBan;

/**
 * Sổ văn bản đi/đến theo đơn vị và năm; soHienTai tăng khi cấp số (khóa dòng)
 */
@Entity
@Table(name = "so_van_ban")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SoVanBan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "ten", length = 255, nullable = false)
    private String ten;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false)
    private HuongVanBan loai;

    @NotNull
    @Column(name = "nam", nullable = false)
    private Integer nam;

    @NotNull
    @Column(name = "so_hien_tai", nullable = false)
    private Integer soHienTai;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "parent" }, allowSetters = true)
    private DonVi donVi;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SoVanBan id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTen() {
        return this.ten;
    }

    public SoVanBan ten(String ten) {
        this.setTen(ten);
        return this;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public HuongVanBan getLoai() {
        return this.loai;
    }

    public SoVanBan loai(HuongVanBan loai) {
        this.setLoai(loai);
        return this;
    }

    public void setLoai(HuongVanBan loai) {
        this.loai = loai;
    }

    public Integer getNam() {
        return this.nam;
    }

    public SoVanBan nam(Integer nam) {
        this.setNam(nam);
        return this;
    }

    public void setNam(Integer nam) {
        this.nam = nam;
    }

    public Integer getSoHienTai() {
        return this.soHienTai;
    }

    public SoVanBan soHienTai(Integer soHienTai) {
        this.setSoHienTai(soHienTai);
        return this;
    }

    public void setSoHienTai(Integer soHienTai) {
        this.soHienTai = soHienTai;
    }

    public DonVi getDonVi() {
        return this.donVi;
    }

    public void setDonVi(DonVi donVi) {
        this.donVi = donVi;
    }

    public SoVanBan donVi(DonVi donVi) {
        this.setDonVi(donVi);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SoVanBan)) {
            return false;
        }
        return getId() != null && getId().equals(((SoVanBan) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SoVanBan{" +
            "id=" + getId() +
            ", ten='" + getTen() + "'" +
            ", loai='" + getLoai() + "'" +
            ", nam=" + getNam() +
            ", soHienTai=" + getSoHienTai() +
            "}";
    }
}
