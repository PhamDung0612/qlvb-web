package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import qlvb.domain.enumeration.KetQuaKiemTra;
import qlvb.domain.enumeration.TrangThaiNhan;

/**
 * A DTO for the {@link qlvb.domain.DonViNhan} entity.
 */
@Schema(description = "Liên thông nội bộ: văn bản đi gửi tới đơn vị nhận; khi tiếp nhận sinh văn bản đến và kiểm tra chữ ký")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DonViNhanDTO implements Serializable {

    private Long id;

    @NotNull
    private TrangThaiNhan trangThai;

    private Instant ngayGui;

    private Instant ngayNhan;

    @NotNull
    private KetQuaKiemTra ketQuaKiemTra;

    @Size(max = 1000)
    private String ghiChu;

    @NotNull
    private VanBanDTO vanBanDi;

    @NotNull
    private DonViDTO donVi;

    private VanBanDTO vanBanDen;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrangThaiNhan getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiNhan trangThai) {
        this.trangThai = trangThai;
    }

    public Instant getNgayGui() {
        return ngayGui;
    }

    public void setNgayGui(Instant ngayGui) {
        this.ngayGui = ngayGui;
    }

    public Instant getNgayNhan() {
        return ngayNhan;
    }

    public void setNgayNhan(Instant ngayNhan) {
        this.ngayNhan = ngayNhan;
    }

    public KetQuaKiemTra getKetQuaKiemTra() {
        return ketQuaKiemTra;
    }

    public void setKetQuaKiemTra(KetQuaKiemTra ketQuaKiemTra) {
        this.ketQuaKiemTra = ketQuaKiemTra;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public VanBanDTO getVanBanDi() {
        return vanBanDi;
    }

    public void setVanBanDi(VanBanDTO vanBanDi) {
        this.vanBanDi = vanBanDi;
    }

    public DonViDTO getDonVi() {
        return donVi;
    }

    public void setDonVi(DonViDTO donVi) {
        this.donVi = donVi;
    }

    public VanBanDTO getVanBanDen() {
        return vanBanDen;
    }

    public void setVanBanDen(VanBanDTO vanBanDen) {
        this.vanBanDen = vanBanDen;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DonViNhanDTO)) {
            return false;
        }

        DonViNhanDTO donViNhanDTO = (DonViNhanDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, donViNhanDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DonViNhanDTO{" +
            "id=" + getId() +
            ", trangThai='" + getTrangThai() + "'" +
            ", ngayGui='" + getNgayGui() + "'" +
            ", ngayNhan='" + getNgayNhan() + "'" +
            ", ketQuaKiemTra='" + getKetQuaKiemTra() + "'" +
            ", ghiChu='" + getGhiChu() + "'" +
            ", vanBanDi=" + getVanBanDi() +
            ", donVi=" + getDonVi() +
            ", vanBanDen=" + getVanBanDen() +
            "}";
    }
}
