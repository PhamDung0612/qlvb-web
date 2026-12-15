package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import qlvb.domain.enumeration.HanhDongLuanChuyen;

/**
 * A DTO for the {@link qlvb.domain.LuanChuyen} entity.
 */
@Schema(description = "Nhật ký chuyển xử lý văn bản: ai chuyển cho ai, hành động gì, kèm ý kiến")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LuanChuyenDTO implements Serializable {

    private Long id;

    @NotNull
    private HanhDongLuanChuyen hanhDong;

    @Size(max = 1000)
    private String yKien;

    @NotNull
    private Instant thoiGian;

    private Instant thoiGianXem;

    private Instant thoiGianXuLy;

    @NotNull
    private VanBanDTO vanBan;

    @NotNull
    private NguoiDungDTO nguoiGui;

    private NguoiDungDTO nguoiNhan;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HanhDongLuanChuyen getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(HanhDongLuanChuyen hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getyKien() {
        return yKien;
    }

    public void setyKien(String yKien) {
        this.yKien = yKien;
    }

    public Instant getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(Instant thoiGian) {
        this.thoiGian = thoiGian;
    }

    public Instant getThoiGianXem() {
        return thoiGianXem;
    }

    public void setThoiGianXem(Instant thoiGianXem) {
        this.thoiGianXem = thoiGianXem;
    }

    public Instant getThoiGianXuLy() {
        return thoiGianXuLy;
    }

    public void setThoiGianXuLy(Instant thoiGianXuLy) {
        this.thoiGianXuLy = thoiGianXuLy;
    }

    public VanBanDTO getVanBan() {
        return vanBan;
    }

    public void setVanBan(VanBanDTO vanBan) {
        this.vanBan = vanBan;
    }

    public NguoiDungDTO getNguoiGui() {
        return nguoiGui;
    }

    public void setNguoiGui(NguoiDungDTO nguoiGui) {
        this.nguoiGui = nguoiGui;
    }

    public NguoiDungDTO getNguoiNhan() {
        return nguoiNhan;
    }

    public void setNguoiNhan(NguoiDungDTO nguoiNhan) {
        this.nguoiNhan = nguoiNhan;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LuanChuyenDTO)) {
            return false;
        }

        LuanChuyenDTO luanChuyenDTO = (LuanChuyenDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, luanChuyenDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LuanChuyenDTO{" +
            "id=" + getId() +
            ", hanhDong='" + getHanhDong() + "'" +
            ", yKien='" + getyKien() + "'" +
            ", thoiGian='" + getThoiGian() + "'" +
            ", thoiGianXem='" + getThoiGianXem() + "'" +
            ", thoiGianXuLy='" + getThoiGianXuLy() + "'" +
            ", vanBan=" + getVanBan() +
            ", nguoiGui=" + getNguoiGui() +
            ", nguoiNhan=" + getNguoiNhan() +
            "}";
    }
}
