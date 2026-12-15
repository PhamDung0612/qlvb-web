package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;

/**
 * Hồ sơ cán bộ, gắn 1-1 với tài khoản đăng nhập (User của JHipster)
 */
@Entity
@Table(name = "nguoi_dung")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NguoiDung implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "ho_ten", length = 255, nullable = false)
    private String hoTen;

    @Size(max = 20)
    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "parent" }, allowSetters = true)
    private DonVi donVi;

    @ManyToOne(fetch = FetchType.LAZY)
    private ChucVu chucVu;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public NguoiDung id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHoTen() {
        return this.hoTen;
    }

    public NguoiDung hoTen(String hoTen) {
        this.setHoTen(hoTen);
        return this;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return this.soDienThoai;
    }

    public NguoiDung soDienThoai(String soDienThoai) {
        this.setSoDienThoai(soDienThoai);
        return this;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public NguoiDung user(User user) {
        this.setUser(user);
        return this;
    }

    public DonVi getDonVi() {
        return this.donVi;
    }

    public void setDonVi(DonVi donVi) {
        this.donVi = donVi;
    }

    public NguoiDung donVi(DonVi donVi) {
        this.setDonVi(donVi);
        return this;
    }

    public ChucVu getChucVu() {
        return this.chucVu;
    }

    public void setChucVu(ChucVu chucVu) {
        this.chucVu = chucVu;
    }

    public NguoiDung chucVu(ChucVu chucVu) {
        this.setChucVu(chucVu);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NguoiDung)) {
            return false;
        }
        return getId() != null && getId().equals(((NguoiDung) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NguoiDung{" +
            "id=" + getId() +
            ", hoTen='" + getHoTen() + "'" +
            ", soDienThoai='" + getSoDienThoai() + "'" +
            "}";
    }
}
