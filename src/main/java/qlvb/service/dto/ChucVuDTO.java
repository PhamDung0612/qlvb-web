package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link qlvb.domain.ChucVu} entity.
 */
@Schema(description = "Chức vụ, capBac nhỏ = cấp cao hơn (giám đốc = 1)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChucVuDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String ma;

    @NotNull
    @Size(max = 255)
    private String ten;

    @NotNull
    private Integer capBac;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public Integer getCapBac() {
        return capBac;
    }

    public void setCapBac(Integer capBac) {
        this.capBac = capBac;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChucVuDTO)) {
            return false;
        }

        ChucVuDTO chucVuDTO = (ChucVuDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, chucVuDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChucVuDTO{" +
            "id=" + getId() +
            ", ma='" + getMa() + "'" +
            ", ten='" + getTen() + "'" +
            ", capBac=" + getCapBac() +
            "}";
    }
}
