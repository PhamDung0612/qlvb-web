package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link qlvb.domain.DonVi} entity.
 */
@Schema(description = "Cây đơn vị: mỗi đơn vị giữ đơn vị cha (parent)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DonViDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String ma;

    @NotNull
    @Size(max = 255)
    private String ten;

    private Integer thuTu;

    private DonViDTO parent;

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

    public Integer getThuTu() {
        return thuTu;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }

    public DonViDTO getParent() {
        return parent;
    }

    public void setParent(DonViDTO parent) {
        this.parent = parent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DonViDTO)) {
            return false;
        }

        DonViDTO donViDTO = (DonViDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, donViDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DonViDTO{" +
            "id=" + getId() +
            ", ma='" + getMa() + "'" +
            ", ten='" + getTen() + "'" +
            ", thuTu=" + getThuTu() +
            ", parent=" + getParent() +
            "}";
    }
}
