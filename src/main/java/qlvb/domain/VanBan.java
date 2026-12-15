package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import qlvb.domain.enumeration.DoKhan;
import qlvb.domain.enumeration.DoMat;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.domain.enumeration.TrangThaiVanBan;

/**
 * Văn bản đi và đến dùng chung một bảng, phân biệt bằng huong; so = số đi hoặc số đến
 */
@Entity
@Table(name = "van_ban")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class VanBan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "huong", nullable = false)
    private HuongVanBan huong;

    @NotNull
    @Size(max = 1000)
    @Column(name = "trich_yeu", length = 1000, nullable = false)
    private String trichYeu;

    @Size(max = 100)
    @Column(name = "hinh_thuc", length = 100)
    private String hinhThuc;

    @Enumerated(EnumType.STRING)
    @Column(name = "do_khan")
    private DoKhan doKhan;

    @Enumerated(EnumType.STRING)
    @Column(name = "do_mat")
    private DoMat doMat;

    @Size(max = 200)
    @Column(name = "linh_vuc", length = 200)
    private String linhVuc;

    @Column(name = "han_xu_ly")
    private LocalDate hanXuLy;

    @Column(name = "ngay_tao")
    private Instant ngayTao;

    @Column(name = "so")
    private Integer so;

    @Size(max = 100)
    @Column(name = "so_ky_hieu", length = 100)
    private String soKyHieu;

    @Column(name = "ngay_van_ban")
    private LocalDate ngayVanBan;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiVanBan trangThai;

    @Size(max = 1000)
    @Column(name = "ly_do_tra_lai", length = 1000)
    private String lyDoTraLai;

    @Size(max = 255)
    @Column(name = "co_quan_ban_hanh", length = 255)
    private String coQuanBanHanh;

    @Column(name = "ngay_den")
    private LocalDate ngayDen;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "parent" }, allowSetters = true)
    private DonVi donVi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "donVi" }, allowSetters = true)
    private SoVanBan soVanBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiXuLy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public VanBan id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HuongVanBan getHuong() {
        return this.huong;
    }

    public VanBan huong(HuongVanBan huong) {
        this.setHuong(huong);
        return this;
    }

    public void setHuong(HuongVanBan huong) {
        this.huong = huong;
    }

    public String getTrichYeu() {
        return this.trichYeu;
    }

    public VanBan trichYeu(String trichYeu) {
        this.setTrichYeu(trichYeu);
        return this;
    }

    public void setTrichYeu(String trichYeu) {
        this.trichYeu = trichYeu;
    }

    public String getHinhThuc() {
        return this.hinhThuc;
    }

    public VanBan hinhThuc(String hinhThuc) {
        this.setHinhThuc(hinhThuc);
        return this;
    }

    public void setHinhThuc(String hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public DoKhan getDoKhan() {
        return this.doKhan;
    }

    public VanBan doKhan(DoKhan doKhan) {
        this.setDoKhan(doKhan);
        return this;
    }

    public void setDoKhan(DoKhan doKhan) {
        this.doKhan = doKhan;
    }

    public DoMat getDoMat() {
        return this.doMat;
    }

    public VanBan doMat(DoMat doMat) {
        this.setDoMat(doMat);
        return this;
    }

    public void setDoMat(DoMat doMat) {
        this.doMat = doMat;
    }

    public String getLinhVuc() {
        return this.linhVuc;
    }

    public VanBan linhVuc(String linhVuc) {
        this.setLinhVuc(linhVuc);
        return this;
    }

    public void setLinhVuc(String linhVuc) {
        this.linhVuc = linhVuc;
    }

    public LocalDate getHanXuLy() {
        return this.hanXuLy;
    }

    public VanBan hanXuLy(LocalDate hanXuLy) {
        this.setHanXuLy(hanXuLy);
        return this;
    }

    public void setHanXuLy(LocalDate hanXuLy) {
        this.hanXuLy = hanXuLy;
    }

    public Instant getNgayTao() {
        return this.ngayTao;
    }

    public VanBan ngayTao(Instant ngayTao) {
        this.setNgayTao(ngayTao);
        return this;
    }

    public void setNgayTao(Instant ngayTao) {
        this.ngayTao = ngayTao;
    }

    public Integer getSo() {
        return this.so;
    }

    public VanBan so(Integer so) {
        this.setSo(so);
        return this;
    }

    public void setSo(Integer so) {
        this.so = so;
    }

    public String getSoKyHieu() {
        return this.soKyHieu;
    }

    public VanBan soKyHieu(String soKyHieu) {
        this.setSoKyHieu(soKyHieu);
        return this;
    }

    public void setSoKyHieu(String soKyHieu) {
        this.soKyHieu = soKyHieu;
    }

    public LocalDate getNgayVanBan() {
        return this.ngayVanBan;
    }

    public VanBan ngayVanBan(LocalDate ngayVanBan) {
        this.setNgayVanBan(ngayVanBan);
        return this;
    }

    public void setNgayVanBan(LocalDate ngayVanBan) {
        this.ngayVanBan = ngayVanBan;
    }

    public TrangThaiVanBan getTrangThai() {
        return this.trangThai;
    }

    public VanBan trangThai(TrangThaiVanBan trangThai) {
        this.setTrangThai(trangThai);
        return this;
    }

    public void setTrangThai(TrangThaiVanBan trangThai) {
        this.trangThai = trangThai;
    }

    public String getLyDoTraLai() {
        return this.lyDoTraLai;
    }

    public VanBan lyDoTraLai(String lyDoTraLai) {
        this.setLyDoTraLai(lyDoTraLai);
        return this;
    }

    public void setLyDoTraLai(String lyDoTraLai) {
        this.lyDoTraLai = lyDoTraLai;
    }

    public String getCoQuanBanHanh() {
        return this.coQuanBanHanh;
    }

    public VanBan coQuanBanHanh(String coQuanBanHanh) {
        this.setCoQuanBanHanh(coQuanBanHanh);
        return this;
    }

    public void setCoQuanBanHanh(String coQuanBanHanh) {
        this.coQuanBanHanh = coQuanBanHanh;
    }

    public LocalDate getNgayDen() {
        return this.ngayDen;
    }

    public VanBan ngayDen(LocalDate ngayDen) {
        this.setNgayDen(ngayDen);
        return this;
    }

    public void setNgayDen(LocalDate ngayDen) {
        this.ngayDen = ngayDen;
    }

    public DonVi getDonVi() {
        return this.donVi;
    }

    public void setDonVi(DonVi donVi) {
        this.donVi = donVi;
    }

    public VanBan donVi(DonVi donVi) {
        this.setDonVi(donVi);
        return this;
    }

    public SoVanBan getSoVanBan() {
        return this.soVanBan;
    }

    public void setSoVanBan(SoVanBan soVanBan) {
        this.soVanBan = soVanBan;
    }

    public VanBan soVanBan(SoVanBan soVanBan) {
        this.setSoVanBan(soVanBan);
        return this;
    }

    public NguoiDung getNguoiTao() {
        return this.nguoiTao;
    }

    public void setNguoiTao(NguoiDung nguoiDung) {
        this.nguoiTao = nguoiDung;
    }

    public VanBan nguoiTao(NguoiDung nguoiDung) {
        this.setNguoiTao(nguoiDung);
        return this;
    }

    public NguoiDung getNguoiXuLy() {
        return this.nguoiXuLy;
    }

    public void setNguoiXuLy(NguoiDung nguoiDung) {
        this.nguoiXuLy = nguoiDung;
    }

    public VanBan nguoiXuLy(NguoiDung nguoiDung) {
        this.setNguoiXuLy(nguoiDung);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VanBan)) {
            return false;
        }
        return getId() != null && getId().equals(((VanBan) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "VanBan{" +
            "id=" + getId() +
            ", huong='" + getHuong() + "'" +
            ", trichYeu='" + getTrichYeu() + "'" +
            ", hinhThuc='" + getHinhThuc() + "'" +
            ", doKhan='" + getDoKhan() + "'" +
            ", doMat='" + getDoMat() + "'" +
            ", linhVuc='" + getLinhVuc() + "'" +
            ", hanXuLy='" + getHanXuLy() + "'" +
            ", ngayTao='" + getNgayTao() + "'" +
            ", so=" + getSo() +
            ", soKyHieu='" + getSoKyHieu() + "'" +
            ", ngayVanBan='" + getNgayVanBan() + "'" +
            ", trangThai='" + getTrangThai() + "'" +
            ", lyDoTraLai='" + getLyDoTraLai() + "'" +
            ", coQuanBanHanh='" + getCoQuanBanHanh() + "'" +
            ", ngayDen='" + getNgayDen() + "'" +
            "}";
    }
}
