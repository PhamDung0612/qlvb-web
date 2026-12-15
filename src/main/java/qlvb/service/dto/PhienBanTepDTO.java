package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link qlvb.domain.PhienBanTep} entity.
 */
@Schema(description = "Phiên bản tệp lưu lại trước mỗi lần ký")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PhienBanTepDTO implements Serializable {

    private Long id;

    @NotNull
    private Integer phienBan;

    @NotNull
    @Size(max = 500)
    private String duongDan;

    @Size(max = 64)
    private String maBam;

    private Instant taoLuc;

    @NotNull
    private TepVanBanDTO tepVanBan;

    private NguoiDungDTO nguoiTao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getPhienBan() {
        return phienBan;
    }

    public void setPhienBan(Integer phienBan) {
        this.phienBan = phienBan;
    }

    public String getDuongDan() {
        return duongDan;
    }

    public void setDuongDan(String duongDan) {
        this.duongDan = duongDan;
    }

    public String getMaBam() {
        return maBam;
    }

    public void setMaBam(String maBam) {
        this.maBam = maBam;
    }

    public Instant getTaoLuc() {
        return taoLuc;
    }

    public void setTaoLuc(Instant taoLuc) {
        this.taoLuc = taoLuc;
    }

    public TepVanBanDTO getTepVanBan() {
        return tepVanBan;
    }

    public void setTepVanBan(TepVanBanDTO tepVanBan) {
        this.tepVanBan = tepVanBan;
    }

    public NguoiDungDTO getNguoiTao() {
        return nguoiTao;
    }

    public void setNguoiTao(NguoiDungDTO nguoiTao) {
        this.nguoiTao = nguoiTao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PhienBanTepDTO)) {
            return false;
        }

        PhienBanTepDTO phienBanTepDTO = (PhienBanTepDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, phienBanTepDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PhienBanTepDTO{" +
            "id=" + getId() +
            ", phienBan=" + getPhienBan() +
            ", duongDan='" + getDuongDan() + "'" +
            ", maBam='" + getMaBam() + "'" +
            ", taoLuc='" + getTaoLuc() + "'" +
            ", tepVanBan=" + getTepVanBan() +
            ", nguoiTao=" + getNguoiTao() +
            "}";
    }
}
