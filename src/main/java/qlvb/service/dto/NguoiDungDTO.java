package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link qlvb.domain.NguoiDung} entity.
 */
@Schema(description = "Hồ sơ cán bộ, gắn 1-1 với tài khoản đăng nhập (User của JHipster)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NguoiDungDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String hoTen;

    @Size(max = 20)
    private String soDienThoai;

    private UserDTO user;

    private DonViDTO donVi;

    private ChucVuDTO chucVu;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public DonViDTO getDonVi() {
        return donVi;
    }

    public void setDonVi(DonViDTO donVi) {
        this.donVi = donVi;
    }

    public ChucVuDTO getChucVu() {
        return chucVu;
    }

    public void setChucVu(ChucVuDTO chucVu) {
        this.chucVu = chucVu;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NguoiDungDTO)) {
            return false;
        }

        NguoiDungDTO nguoiDungDTO = (NguoiDungDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, nguoiDungDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NguoiDungDTO{" +
            "id=" + getId() +
            ", hoTen='" + getHoTen() + "'" +
            ", soDienThoai='" + getSoDienThoai() + "'" +
            ", user=" + getUser() +
            ", donVi=" + getDonVi() +
            ", chucVu=" + getChucVu() +
            "}";
    }
}
