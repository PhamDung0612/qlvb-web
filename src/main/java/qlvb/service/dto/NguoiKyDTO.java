package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import qlvb.domain.enumeration.LoaiKy;

/**
 * A DTO for the {@link qlvb.domain.NguoiKy} entity.
 */
@Schema(description = "Thiết lập người ký cho từng tệp, ký theo thuTu")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NguoiKyDTO implements Serializable {

    private Long id;

    @NotNull
    private LoaiKy loaiKy;

    @NotNull
    private Integer thuTu;

    @NotNull
    private Boolean daKy;

    private Instant thoiGianThietLap;

    private Instant thoiGianKy;

    @NotNull
    private TepVanBanDTO tepVanBan;

    @NotNull
    private NguoiDungDTO nguoiDung;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LoaiKy getLoaiKy() {
        return loaiKy;
    }

    public void setLoaiKy(LoaiKy loaiKy) {
        this.loaiKy = loaiKy;
    }

    public Integer getThuTu() {
        return thuTu;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }

    public Boolean getDaKy() {
        return daKy;
    }

    public void setDaKy(Boolean daKy) {
        this.daKy = daKy;
    }

    public Instant getThoiGianThietLap() {
        return thoiGianThietLap;
    }

    public void setThoiGianThietLap(Instant thoiGianThietLap) {
        this.thoiGianThietLap = thoiGianThietLap;
    }

    public Instant getThoiGianKy() {
        return thoiGianKy;
    }

    public void setThoiGianKy(Instant thoiGianKy) {
        this.thoiGianKy = thoiGianKy;
    }

    public TepVanBanDTO getTepVanBan() {
        return tepVanBan;
    }

    public void setTepVanBan(TepVanBanDTO tepVanBan) {
        this.tepVanBan = tepVanBan;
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
        if (!(o instanceof NguoiKyDTO)) {
            return false;
        }

        NguoiKyDTO nguoiKyDTO = (NguoiKyDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, nguoiKyDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NguoiKyDTO{" +
            "id=" + getId() +
            ", loaiKy='" + getLoaiKy() + "'" +
            ", thuTu=" + getThuTu() +
            ", daKy='" + getDaKy() + "'" +
            ", thoiGianThietLap='" + getThoiGianThietLap() + "'" +
            ", thoiGianKy='" + getThoiGianKy() + "'" +
            ", tepVanBan=" + getTepVanBan() +
            ", nguoiDung=" + getNguoiDung() +
            "}";
    }
}
