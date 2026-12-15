package qlvb.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;

/**
 * Chức vụ, capBac nhỏ = cấp cao hơn (giám đốc = 1)
 */
@Entity
@Table(name = "chuc_vu")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChucVu implements Serializable {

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

    @NotNull
    @Column(name = "cap_bac", nullable = false)
    private Integer capBac;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ChucVu id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMa() {
        return this.ma;
    }

    public ChucVu ma(String ma) {
        this.setMa(ma);
        return this;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return this.ten;
    }

    public ChucVu ten(String ten) {
        this.setTen(ten);
        return this;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public Integer getCapBac() {
        return this.capBac;
    }

    public ChucVu capBac(Integer capBac) {
        this.setCapBac(capBac);
        return this;
    }

    public void setCapBac(Integer capBac) {
        this.capBac = capBac;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChucVu)) {
            return false;
        }
        return getId() != null && getId().equals(((ChucVu) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChucVu{" +
            "id=" + getId() +
            ", ma='" + getMa() + "'" +
            ", ten='" + getTen() + "'" +
            ", capBac=" + getCapBac() +
            "}";
    }
}
