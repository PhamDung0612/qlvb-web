package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import qlvb.domain.enumeration.HanhDongLuanChuyen;

/**
 * Nhật ký chuyển xử lý văn bản: ai chuyển cho ai, hành động gì, kèm ý kiến
 */
@Entity
@Table(name = "luan_chuyen")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LuanChuyen implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "hanh_dong", nullable = false)
    private HanhDongLuanChuyen hanhDong;

    @Size(max = 1000)
    @Column(name = "y_kien", length = 1000)
    private String yKien;

    @NotNull
    @Column(name = "thoi_gian", nullable = false)
    private Instant thoiGian;

    @Column(name = "thoi_gian_xem")
    private Instant thoiGianXem;

    @Column(name = "thoi_gian_xu_ly")
    private Instant thoiGianXuLy;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "donVi", "soVanBan", "nguoiTao", "nguoiXuLy" }, allowSetters = true)
    private VanBan vanBan;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiGui;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiNhan;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public LuanChuyen id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HanhDongLuanChuyen getHanhDong() {
        return this.hanhDong;
    }

    public LuanChuyen hanhDong(HanhDongLuanChuyen hanhDong) {
        this.setHanhDong(hanhDong);
        return this;
    }

    public void setHanhDong(HanhDongLuanChuyen hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getyKien() {
        return this.yKien;
    }

    public LuanChuyen yKien(String yKien) {
        this.setyKien(yKien);
        return this;
    }

    public void setyKien(String yKien) {
        this.yKien = yKien;
    }

    public Instant getThoiGian() {
        return this.thoiGian;
    }

    public LuanChuyen thoiGian(Instant thoiGian) {
        this.setThoiGian(thoiGian);
        return this;
    }

    public void setThoiGian(Instant thoiGian) {
        this.thoiGian = thoiGian;
    }

    public Instant getThoiGianXem() {
        return this.thoiGianXem;
    }

    public LuanChuyen thoiGianXem(Instant thoiGianXem) {
        this.setThoiGianXem(thoiGianXem);
        return this;
    }

    public void setThoiGianXem(Instant thoiGianXem) {
        this.thoiGianXem = thoiGianXem;
    }

    public Instant getThoiGianXuLy() {
        return this.thoiGianXuLy;
    }

    public LuanChuyen thoiGianXuLy(Instant thoiGianXuLy) {
        this.setThoiGianXuLy(thoiGianXuLy);
        return this;
    }

    public void setThoiGianXuLy(Instant thoiGianXuLy) {
        this.thoiGianXuLy = thoiGianXuLy;
    }

    public VanBan getVanBan() {
        return this.vanBan;
    }

    public void setVanBan(VanBan vanBan) {
        this.vanBan = vanBan;
    }

    public LuanChuyen vanBan(VanBan vanBan) {
        this.setVanBan(vanBan);
        return this;
    }

    public NguoiDung getNguoiGui() {
        return this.nguoiGui;
    }

    public void setNguoiGui(NguoiDung nguoiDung) {
        this.nguoiGui = nguoiDung;
    }

    public LuanChuyen nguoiGui(NguoiDung nguoiDung) {
        this.setNguoiGui(nguoiDung);
        return this;
    }

    public NguoiDung getNguoiNhan() {
        return this.nguoiNhan;
    }

    public void setNguoiNhan(NguoiDung nguoiDung) {
        this.nguoiNhan = nguoiDung;
    }

    public LuanChuyen nguoiNhan(NguoiDung nguoiDung) {
        this.setNguoiNhan(nguoiDung);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LuanChuyen)) {
            return false;
        }
        return getId() != null && getId().equals(((LuanChuyen) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LuanChuyen{" +
            "id=" + getId() +
            ", hanhDong='" + getHanhDong() + "'" +
            ", yKien='" + getyKien() + "'" +
            ", thoiGian='" + getThoiGian() + "'" +
            ", thoiGianXem='" + getThoiGianXem() + "'" +
            ", thoiGianXuLy='" + getThoiGianXuLy() + "'" +
            "}";
    }
}
