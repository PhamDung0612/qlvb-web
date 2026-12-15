package qlvb.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import qlvb.domain.enumeration.KetQuaKy;
import qlvb.domain.enumeration.LoaiKy;

/**
 * A DTO for the {@link qlvb.domain.LichSuKy} entity.
 */
@Schema(description = "Lịch sử các lần ký, cả thành công và thất bại")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LichSuKyDTO implements Serializable {

    private Long id;

    private LoaiKy loaiKy;

    @NotNull
    private Instant thoiGian;

    @Size(max = 64)
    private String maBamTruoc;

    @Size(max = 64)
    private String maBamSau;

    @NotNull
    private KetQuaKy ketQua;

    @Size(max = 1000)
    private String thongBao;

    @NotNull
    private TepVanBanDTO tepVanBan;

    @NotNull
    private NguoiDungDTO nguoiDung;

    private ChungThuSoDTO chungThuSo;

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

    public Instant getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(Instant thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getMaBamTruoc() {
        return maBamTruoc;
    }

    public void setMaBamTruoc(String maBamTruoc) {
        this.maBamTruoc = maBamTruoc;
    }

    public String getMaBamSau() {
        return maBamSau;
    }

    public void setMaBamSau(String maBamSau) {
        this.maBamSau = maBamSau;
    }

    public KetQuaKy getKetQua() {
        return ketQua;
    }

    public void setKetQua(KetQuaKy ketQua) {
        this.ketQua = ketQua;
    }

    public String getThongBao() {
        return thongBao;
    }

    public void setThongBao(String thongBao) {
        this.thongBao = thongBao;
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

    public ChungThuSoDTO getChungThuSo() {
        return chungThuSo;
    }

    public void setChungThuSo(ChungThuSoDTO chungThuSo) {
        this.chungThuSo = chungThuSo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LichSuKyDTO)) {
            return false;
        }

        LichSuKyDTO lichSuKyDTO = (LichSuKyDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, lichSuKyDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LichSuKyDTO{" +
            "id=" + getId() +
            ", loaiKy='" + getLoaiKy() + "'" +
            ", thoiGian='" + getThoiGian() + "'" +
            ", maBamTruoc='" + getMaBamTruoc() + "'" +
            ", maBamSau='" + getMaBamSau() + "'" +
            ", ketQua='" + getKetQua() + "'" +
            ", thongBao='" + getThongBao() + "'" +
            ", tepVanBan=" + getTepVanBan() +
            ", nguoiDung=" + getNguoiDung() +
            ", chungThuSo=" + getChungThuSo() +
            "}";
    }
}
