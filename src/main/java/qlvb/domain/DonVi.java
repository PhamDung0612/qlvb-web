package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;

/**
 * Cây đơn vị: mỗi đơn vị giữ đơn vị cha (parent)
 */
@Entity
@Table(name = "don_vi")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DonVi implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "ma", length = 50, nullable = false, unique = true)
    private String ma;

    @NotNull
    @Size(max = 255)
    @Column(name = "ten", length = 255, nullable = false)
    private String ten;

    @Column(name = "thu_tu")
    private Integer thuTu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "parent" }, allowSetters = true)
    private DonVi parent;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DonVi id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMa() {
        return this.ma;
    }

    public DonVi ma(String ma) {
        this.setMa(ma);
        return this;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return this.ten;
    }

    public DonVi ten(String ten) {
        this.setTen(ten);
        return this;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public Integer getThuTu() {
        return this.thuTu;
    }

    public DonVi thuTu(Integer thuTu) {
        this.setThuTu(thuTu);
        return this;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }

    public DonVi getParent() {
        return this.parent;
    }

    public void setParent(DonVi donVi) {
        this.parent = donVi;
    }

    public DonVi parent(DonVi donVi) {
        this.setParent(donVi);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DonVi)) {
            return false;
        }
        return getId() != null && getId().equals(((DonVi) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DonVi{" +
            "id=" + getId() +
            ", ma='" + getMa() + "'" +
            ", ten='" + getTen() + "'" +
            ", thuTu=" + getThuTu() +
            "}";
    }
}
