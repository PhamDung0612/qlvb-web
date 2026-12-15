package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import qlvb.domain.enumeration.HuongVanBan;

/**
 * A DTO for the {@link qlvb.domain.SoVanBan} entity.
 */
@Schema(description = "Sổ văn bản đi/đến theo đơn vị và năm; soHienTai tăng khi cấp số (khóa dòng)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SoVanBanDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String ten;

    @NotNull
    private HuongVanBan loai;

    @NotNull
    private Integer nam;

    @NotNull
    private Integer soHienTai;

    @NotNull
    private DonViDTO donVi;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public HuongVanBan getLoai() {
        return loai;
    }

    public void setLoai(HuongVanBan loai) {
        this.loai = loai;
    }

    public Integer getNam() {
        return nam;
    }

    public void setNam(Integer nam) {
        this.nam = nam;
    }

    public Integer getSoHienTai() {
        return soHienTai;
    }

    public void setSoHienTai(Integer soHienTai) {
        this.soHienTai = soHienTai;
    }

    public DonViDTO getDonVi() {
        return donVi;
    }

    public void setDonVi(DonViDTO donVi) {
        this.donVi = donVi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SoVanBanDTO)) {
            return false;
        }

        SoVanBanDTO soVanBanDTO = (SoVanBanDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, soVanBanDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SoVanBanDTO{" +
            "id=" + getId() +
            ", ten='" + getTen() + "'" +
            ", loai='" + getLoai() + "'" +
            ", nam=" + getNam() +
            ", soHienTai=" + getSoHienTai() +
            ", donVi=" + getDonVi() +
            "}";
    }
}
