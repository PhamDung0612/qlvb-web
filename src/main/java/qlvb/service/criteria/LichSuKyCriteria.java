package qlvb.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import qlvb.domain.enumeration.KetQuaKy;
import qlvb.domain.enumeration.LoaiKy;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link qlvb.domain.LichSuKy} entity. This class is used
 * in {@link qlvb.web.rest.LichSuKyResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /lich-su-kies?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LichSuKyCriteria implements Serializable, Criteria {

    /**
     * Class for filtering LoaiKy
     */
    public static class LoaiKyFilter extends Filter<LoaiKy> {

        public LoaiKyFilter() {}

        public LoaiKyFilter(LoaiKyFilter filter) {
            super(filter);
        }

        @Override
        public LoaiKyFilter copy() {
            return new LoaiKyFilter(this);
        }
    }

    /**
     * Class for filtering KetQuaKy
     */
    public static class KetQuaKyFilter extends Filter<KetQuaKy> {

        public KetQuaKyFilter() {}

        public KetQuaKyFilter(KetQuaKyFilter filter) {
            super(filter);
        }

        @Override
        public KetQuaKyFilter copy() {
            return new KetQuaKyFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LoaiKyFilter loaiKy;

    private InstantFilter thoiGian;

    private StringFilter maBamTruoc;

    private StringFilter maBamSau;

    private KetQuaKyFilter ketQua;

    private StringFilter thongBao;

    private LongFilter tepVanBanId;

    private LongFilter nguoiDungId;

    private LongFilter chungThuSoId;

    private Boolean distinct;

    public LichSuKyCriteria() {}

    public LichSuKyCriteria(LichSuKyCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.loaiKy = other.optionalLoaiKy().map(LoaiKyFilter::copy).orElse(null);
        this.thoiGian = other.optionalThoiGian().map(InstantFilter::copy).orElse(null);
        this.maBamTruoc = other.optionalMaBamTruoc().map(StringFilter::copy).orElse(null);
        this.maBamSau = other.optionalMaBamSau().map(StringFilter::copy).orElse(null);
        this.ketQua = other.optionalKetQua().map(KetQuaKyFilter::copy).orElse(null);
        this.thongBao = other.optionalThongBao().map(StringFilter::copy).orElse(null);
        this.tepVanBanId = other.optionalTepVanBanId().map(LongFilter::copy).orElse(null);
        this.nguoiDungId = other.optionalNguoiDungId().map(LongFilter::copy).orElse(null);
        this.chungThuSoId = other.optionalChungThuSoId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public LichSuKyCriteria copy() {
        return new LichSuKyCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public LoaiKyFilter getLoaiKy() {
        return loaiKy;
    }

    public Optional<LoaiKyFilter> optionalLoaiKy() {
        return Optional.ofNullable(loaiKy);
    }

    public LoaiKyFilter loaiKy() {
        if (loaiKy == null) {
            setLoaiKy(new LoaiKyFilter());
        }
        return loaiKy;
    }

    public void setLoaiKy(LoaiKyFilter loaiKy) {
        this.loaiKy = loaiKy;
    }

    public InstantFilter getThoiGian() {
        return thoiGian;
    }

    public Optional<InstantFilter> optionalThoiGian() {
        return Optional.ofNullable(thoiGian);
    }

    public InstantFilter thoiGian() {
        if (thoiGian == null) {
            setThoiGian(new InstantFilter());
        }
        return thoiGian;
    }

    public void setThoiGian(InstantFilter thoiGian) {
        this.thoiGian = thoiGian;
    }

    public StringFilter getMaBamTruoc() {
        return maBamTruoc;
    }

    public Optional<StringFilter> optionalMaBamTruoc() {
        return Optional.ofNullable(maBamTruoc);
    }

    public StringFilter maBamTruoc() {
        if (maBamTruoc == null) {
            setMaBamTruoc(new StringFilter());
        }
        return maBamTruoc;
    }

    public void setMaBamTruoc(StringFilter maBamTruoc) {
        this.maBamTruoc = maBamTruoc;
    }

    public StringFilter getMaBamSau() {
        return maBamSau;
    }

    public Optional<StringFilter> optionalMaBamSau() {
        return Optional.ofNullable(maBamSau);
    }

    public StringFilter maBamSau() {
        if (maBamSau == null) {
            setMaBamSau(new StringFilter());
        }
        return maBamSau;
    }

    public void setMaBamSau(StringFilter maBamSau) {
        this.maBamSau = maBamSau;
    }

    public KetQuaKyFilter getKetQua() {
        return ketQua;
    }

    public Optional<KetQuaKyFilter> optionalKetQua() {
        return Optional.ofNullable(ketQua);
    }

    public KetQuaKyFilter ketQua() {
        if (ketQua == null) {
            setKetQua(new KetQuaKyFilter());
        }
        return ketQua;
    }

    public void setKetQua(KetQuaKyFilter ketQua) {
        this.ketQua = ketQua;
    }

    public StringFilter getThongBao() {
        return thongBao;
    }

    public Optional<StringFilter> optionalThongBao() {
        return Optional.ofNullable(thongBao);
    }

    public StringFilter thongBao() {
        if (thongBao == null) {
            setThongBao(new StringFilter());
        }
        return thongBao;
    }

    public void setThongBao(StringFilter thongBao) {
        this.thongBao = thongBao;
    }

    public LongFilter getTepVanBanId() {
        return tepVanBanId;
    }

    public Optional<LongFilter> optionalTepVanBanId() {
        return Optional.ofNullable(tepVanBanId);
    }

    public LongFilter tepVanBanId() {
        if (tepVanBanId == null) {
            setTepVanBanId(new LongFilter());
        }
        return tepVanBanId;
    }

    public void setTepVanBanId(LongFilter tepVanBanId) {
        this.tepVanBanId = tepVanBanId;
    }

    public LongFilter getNguoiDungId() {
        return nguoiDungId;
    }

    public Optional<LongFilter> optionalNguoiDungId() {
        return Optional.ofNullable(nguoiDungId);
    }

    public LongFilter nguoiDungId() {
        if (nguoiDungId == null) {
            setNguoiDungId(new LongFilter());
        }
        return nguoiDungId;
    }

    public void setNguoiDungId(LongFilter nguoiDungId) {
        this.nguoiDungId = nguoiDungId;
    }

    public LongFilter getChungThuSoId() {
        return chungThuSoId;
    }

    public Optional<LongFilter> optionalChungThuSoId() {
        return Optional.ofNullable(chungThuSoId);
    }

    public LongFilter chungThuSoId() {
        if (chungThuSoId == null) {
            setChungThuSoId(new LongFilter());
        }
        return chungThuSoId;
    }

    public void setChungThuSoId(LongFilter chungThuSoId) {
        this.chungThuSoId = chungThuSoId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final LichSuKyCriteria that = (LichSuKyCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(loaiKy, that.loaiKy) &&
            Objects.equals(thoiGian, that.thoiGian) &&
            Objects.equals(maBamTruoc, that.maBamTruoc) &&
            Objects.equals(maBamSau, that.maBamSau) &&
            Objects.equals(ketQua, that.ketQua) &&
            Objects.equals(thongBao, that.thongBao) &&
            Objects.equals(tepVanBanId, that.tepVanBanId) &&
            Objects.equals(nguoiDungId, that.nguoiDungId) &&
            Objects.equals(chungThuSoId, that.chungThuSoId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, loaiKy, thoiGian, maBamTruoc, maBamSau, ketQua, thongBao, tepVanBanId, nguoiDungId, chungThuSoId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LichSuKyCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalLoaiKy().map(f -> "loaiKy=" + f + ", ").orElse("") +
            optionalThoiGian().map(f -> "thoiGian=" + f + ", ").orElse("") +
            optionalMaBamTruoc().map(f -> "maBamTruoc=" + f + ", ").orElse("") +
            optionalMaBamSau().map(f -> "maBamSau=" + f + ", ").orElse("") +
            optionalKetQua().map(f -> "ketQua=" + f + ", ").orElse("") +
            optionalThongBao().map(f -> "thongBao=" + f + ", ").orElse("") +
            optionalTepVanBanId().map(f -> "tepVanBanId=" + f + ", ").orElse("") +
            optionalNguoiDungId().map(f -> "nguoiDungId=" + f + ", ").orElse("") +
            optionalChungThuSoId().map(f -> "chungThuSoId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
