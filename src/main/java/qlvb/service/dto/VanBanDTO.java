package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import qlvb.domain.enumeration.DoKhan;
import qlvb.domain.enumeration.DoMat;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.domain.enumeration.TrangThaiVanBan;

/**
 * A DTO for the {@link qlvb.domain.VanBan} entity.
 */
@Schema(description = "Văn bản đi và đến dùng chung một bảng, phân biệt bằng huong; so = số đi hoặc số đến")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class VanBanDTO implements Serializable {

    private Long id;

    @NotNull
    private HuongVanBan huong;

    @NotNull
    @Size(max = 1000)
    private String trichYeu;

    @Size(max = 100)
    private String hinhThuc;

    private DoKhan doKhan;

    private DoMat doMat;

    @Size(max = 200)
    private String linhVuc;

    private LocalDate hanXuLy;

    private Instant ngayTao;

    private Integer so;

    @Size(max = 100)
    private String soKyHieu;

    private LocalDate ngayVanBan;

    @NotNull
    private TrangThaiVanBan trangThai;

    @Size(max = 1000)
    private String lyDoTraLai;

    @Size(max = 255)
    private String coQuanBanHanh;

    private LocalDate ngayDen;

    @NotNull
    private DonViDTO donVi;

    private SoVanBanDTO soVanBan;

    private NguoiDungDTO nguoiTao;

    private NguoiDungDTO nguoiXuLy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HuongVanBan getHuong() {
        return huong;
    }

    public void setHuong(HuongVanBan huong) {
        this.huong = huong;
    }

    public String getTrichYeu() {
        return trichYeu;
    }

    public void setTrichYeu(String trichYeu) {
        this.trichYeu = trichYeu;
    }

    public String getHinhThuc() {
        return hinhThuc;
    }

    public void setHinhThuc(String hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public DoKhan getDoKhan() {
        return doKhan;
    }

    public void setDoKhan(DoKhan doKhan) {
        this.doKhan = doKhan;
    }

    public DoMat getDoMat() {
        return doMat;
    }

    public void setDoMat(DoMat doMat) {
        this.doMat = doMat;
    }

    public String getLinhVuc() {
        return linhVuc;
    }

    public void setLinhVuc(String linhVuc) {
        this.linhVuc = linhVuc;
    }

    public LocalDate getHanXuLy() {
        return hanXuLy;
    }

    public void setHanXuLy(LocalDate hanXuLy) {
        this.hanXuLy = hanXuLy;
    }

    public Instant getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Instant ngayTao) {
        this.ngayTao = ngayTao;
    }

    public Integer getSo() {
        return so;
    }

    public void setSo(Integer so) {
        this.so = so;
    }

    public String getSoKyHieu() {
        return soKyHieu;
    }

    public void setSoKyHieu(String soKyHieu) {
        this.soKyHieu = soKyHieu;
    }

    public LocalDate getNgayVanBan() {
        return ngayVanBan;
    }

    public void setNgayVanBan(LocalDate ngayVanBan) {
        this.ngayVanBan = ngayVanBan;
    }

    public TrangThaiVanBan getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiVanBan trangThai) {
        this.trangThai = trangThai;
    }

    public String getLyDoTraLai() {
        return lyDoTraLai;
    }

    public void setLyDoTraLai(String lyDoTraLai) {
        this.lyDoTraLai = lyDoTraLai;
    }

    public String getCoQuanBanHanh() {
        return coQuanBanHanh;
    }

    public void setCoQuanBanHanh(String coQuanBanHanh) {
        this.coQuanBanHanh = coQuanBanHanh;
    }

    public LocalDate getNgayDen() {
        return ngayDen;
    }

    public void setNgayDen(LocalDate ngayDen) {
        this.ngayDen = ngayDen;
    }

    public DonViDTO getDonVi() {
        return donVi;
    }

    public void setDonVi(DonViDTO donVi) {
        this.donVi = donVi;
    }

    public SoVanBanDTO getSoVanBan() {
        return soVanBan;
    }

    public void setSoVanBan(SoVanBanDTO soVanBan) {
        this.soVanBan = soVanBan;
    }

    public NguoiDungDTO getNguoiTao() {
        return nguoiTao;
    }

    public void setNguoiTao(NguoiDungDTO nguoiTao) {
        this.nguoiTao = nguoiTao;
    }

    public NguoiDungDTO getNguoiXuLy() {
        return nguoiXuLy;
    }

    public void setNguoiXuLy(NguoiDungDTO nguoiXuLy) {
        this.nguoiXuLy = nguoiXuLy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VanBanDTO)) {
            return false;
        }

        VanBanDTO vanBanDTO = (VanBanDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, vanBanDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "VanBanDTO{" +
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
            ", donVi=" + getDonVi() +
            ", soVanBan=" + getSoVanBan() +
            ", nguoiTao=" + getNguoiTao() +
            ", nguoiXuLy=" + getNguoiXuLy() +
            "}";
    }
}
