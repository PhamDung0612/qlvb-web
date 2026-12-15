package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import qlvb.domain.enumeration.TrangThaiKyTep;

/**
 * A DTO for the {@link qlvb.domain.TepVanBan} entity.
 */
@Schema(description = "Tệp PDF của văn bản")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TepVanBanDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenTep;

    @NotNull
    @Size(max = 500)
    private String duongDan;

    private Long kichThuoc;

    @Size(max = 64)
    private String maBam;

    @NotNull
    private TrangThaiKyTep trangThaiKy;

    @NotNull
    private VanBanDTO vanBan;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenTep() {
        return tenTep;
    }

    public void setTenTep(String tenTep) {
        this.tenTep = tenTep;
    }

    public String getDuongDan() {
        return duongDan;
    }

    public void setDuongDan(String duongDan) {
        this.duongDan = duongDan;
    }

    public Long getKichThuoc() {
        return kichThuoc;
    }

    public void setKichThuoc(Long kichThuoc) {
        this.kichThuoc = kichThuoc;
    }

    public String getMaBam() {
        return maBam;
    }

    public void setMaBam(String maBam) {
        this.maBam = maBam;
    }

    public TrangThaiKyTep getTrangThaiKy() {
        return trangThaiKy;
    }

    public void setTrangThaiKy(TrangThaiKyTep trangThaiKy) {
        this.trangThaiKy = trangThaiKy;
    }

    public VanBanDTO getVanBan() {
        return vanBan;
    }

    public void setVanBan(VanBanDTO vanBan) {
        this.vanBan = vanBan;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TepVanBanDTO)) {
            return false;
        }

        TepVanBanDTO tepVanBanDTO = (TepVanBanDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tepVanBanDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TepVanBanDTO{" +
            "id=" + getId() +
            ", tenTep='" + getTenTep() + "'" +
            ", duongDan='" + getDuongDan() + "'" +
            ", kichThuoc=" + getKichThuoc() +
            ", maBam='" + getMaBam() + "'" +
            ", trangThaiKy='" + getTrangThaiKy() + "'" +
            ", vanBan=" + getVanBan() +
            "}";
    }
}
