package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import qlvb.domain.enumeration.TrangThaiChungThu;

/**
 * A DTO for the {@link qlvb.domain.ChungThuSo} entity.
 */
@Schema(description = "Chứng thư số của người ký; tệp .p12 nằm trên máy chủ, không trả ra API")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChungThuSoDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 100)
    private String soSerial;

    @Size(max = 500)
    private String chuThe;

    @Size(max = 500)
    private String toChucCap;

    private Instant hieuLucTu;

    private Instant hieuLucDen;

    @Size(max = 500)
    private String duongDanTep;

    @Size(max = 500)
    private String matKhauTep;

    @NotNull
    private TrangThaiChungThu trangThai;

    @NotNull
    private NguoiDungDTO nguoiDung;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSoSerial() {
        return soSerial;
    }

    public void setSoSerial(String soSerial) {
        this.soSerial = soSerial;
    }

    public String getChuThe() {
        return chuThe;
    }

    public void setChuThe(String chuThe) {
        this.chuThe = chuThe;
    }

    public String getToChucCap() {
        return toChucCap;
    }

    public void setToChucCap(String toChucCap) {
        this.toChucCap = toChucCap;
    }

    public Instant getHieuLucTu() {
        return hieuLucTu;
    }

    public void setHieuLucTu(Instant hieuLucTu) {
        this.hieuLucTu = hieuLucTu;
    }

    public Instant getHieuLucDen() {
        return hieuLucDen;
    }

    public void setHieuLucDen(Instant hieuLucDen) {
        this.hieuLucDen = hieuLucDen;
    }

    public String getDuongDanTep() {
        return duongDanTep;
    }

    public void setDuongDanTep(String duongDanTep) {
        this.duongDanTep = duongDanTep;
    }

    public String getMatKhauTep() {
        return matKhauTep;
    }

    public void setMatKhauTep(String matKhauTep) {
        this.matKhauTep = matKhauTep;
    }

    public TrangThaiChungThu getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiChungThu trangThai) {
        this.trangThai = trangThai;
    }

    public NguoiDungDTO getNguoiDung() {
        return nguoiDung;
    }

    public void setNguoiDung(NguoiDungDTO nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChungThuSoDTO)) {
            return false;
        }

        ChungThuSoDTO chungThuSoDTO = (ChungThuSoDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, chungThuSoDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChungThuSoDTO{" +
            "id=" + getId() +
            ", soSerial='" + getSoSerial() + "'" +
            ", chuThe='" + getChuThe() + "'" +
            ", toChucCap='" + getToChucCap() + "'" +
            ", hieuLucTu='" + getHieuLucTu() + "'" +
            ", hieuLucDen='" + getHieuLucDen() + "'" +
            ", duongDanTep='" + getDuongDanTep() + "'" +
            ", matKhauTep='" + getMatKhauTep() + "'" +
            ", trangThai='" + getTrangThai() + "'" +
            ", nguoiDung=" + getNguoiDung() +
            "}";
    }
}
