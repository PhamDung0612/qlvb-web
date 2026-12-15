package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import qlvb.domain.enumeration.KetQuaKiemTra;
import qlvb.domain.enumeration.TrangThaiNhan;

/**
 * Liên thông nội bộ: văn bản đi gửi tới đơn vị nhận; khi tiếp nhận sinh văn bản đến và kiểm tra chữ ký
 */
@Entity
@Table(name = "don_vi_nhan")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DonViNhan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiNhan trangThai;

    @Column(name = "ngay_gui")
    private Instant ngayGui;

    @Column(name = "ngay_nhan")
    private Instant ngayNhan;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ket_qua_kiem_tra", nullable = false)
    private KetQuaKiemTra ketQuaKiemTra;

    @Size(max = 1000)
    @Column(name = "ghi_chu", length = 1000)
    private String ghiChu;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "donVi", "soVanBan", "nguoiTao", "nguoiXuLy" }, allowSetters = true)
    private VanBan vanBanDi;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "parent" }, allowSetters = true)
    private DonVi donVi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "donVi", "soVanBan", "nguoiTao", "nguoiXuLy" }, allowSetters = true)
    private VanBan vanBanDen;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DonViNhan id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrangThaiNhan getTrangThai() {
        return this.trangThai;
    }

    public DonViNhan trangThai(TrangThaiNhan trangThai) {
        this.setTrangThai(trangThai);
        return this;
    }

    public void setTrangThai(TrangThaiNhan trangThai) {
        this.trangThai = trangThai;
    }

    public Instant getNgayGui() {
        return this.ngayGui;
    }

    public DonViNhan ngayGui(Instant ngayGui) {
        this.setNgayGui(ngayGui);
        return this;
    }

    public void setNgayGui(Instant ngayGui) {
        this.ngayGui = ngayGui;
    }

    public Instant getNgayNhan() {
        return this.ngayNhan;
    }

    public DonViNhan ngayNhan(Instant ngayNhan) {
        this.setNgayNhan(ngayNhan);
        return this;
    }

    public void setNgayNhan(Instant ngayNhan) {
        this.ngayNhan = ngayNhan;
    }

    public KetQuaKiemTra getKetQuaKiemTra() {
        return this.ketQuaKiemTra;
    }

    public DonViNhan ketQuaKiemTra(KetQuaKiemTra ketQuaKiemTra) {
        this.setKetQuaKiemTra(ketQuaKiemTra);
        return this;
    }

    public void setKetQuaKiemTra(KetQuaKiemTra ketQuaKiemTra) {
        this.ketQuaKiemTra = ketQuaKiemTra;
    }

    public String getGhiChu() {
        return this.ghiChu;
    }

    public DonViNhan ghiChu(String ghiChu) {
        this.setGhiChu(ghiChu);
        return this;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public VanBan getVanBanDi() {
        return this.vanBanDi;
    }

    public void setVanBanDi(VanBan vanBan) {
        this.vanBanDi = vanBan;
    }

    public DonViNhan vanBanDi(VanBan vanBan) {
        this.setVanBanDi(vanBan);
        return this;
    }

    public DonVi getDonVi() {
        return this.donVi;
    }

    public void setDonVi(DonVi donVi) {
        this.donVi = donVi;
    }

    public DonViNhan donVi(DonVi donVi) {
        this.setDonVi(donVi);
        return this;
    }

    public VanBan getVanBanDen() {
        return this.vanBanDen;
    }

    public void setVanBanDen(VanBan vanBan) {
        this.vanBanDen = vanBan;
    }

    public DonViNhan vanBanDen(VanBan vanBan) {
        this.setVanBanDen(vanBan);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DonViNhan)) {
            return false;
        }
        return getId() != null && getId().equals(((DonViNhan) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DonViNhan{" +
            "id=" + getId() +
            ", trangThai='" + getTrangThai() + "'" +
            ", ngayGui='" + getNgayGui() + "'" +
            ", ngayNhan='" + getNgayNhan() + "'" +
            ", ketQuaKiemTra='" + getKetQuaKiemTra() + "'" +
            ", ghiChu='" + getGhiChu() + "'" +
            "}";
    }
}
