package qlvb.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import qlvb.domain.enumeration.LoaiKy;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link qlvb.domain.NguoiKy} entity. This class is used
 * in {@link qlvb.web.rest.NguoiKyResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /nguoi-kies?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NguoiKyCriteria implements Serializable, Criteria {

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

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LoaiKyFilter loaiKy;

    private IntegerFilter thuTu;

    private BooleanFilter daKy;

    private InstantFilter thoiGianThietLap;

    private InstantFilter thoiGianKy;

    private LongFilter tepVanBanId;

    private LongFilter nguoiDungId;

    private Boolean distinct;

    public NguoiKyCriteria() {}

    public NguoiKyCriteria(NguoiKyCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.loaiKy = other.optionalLoaiKy().map(LoaiKyFilter::copy).orElse(null);
        this.thuTu = other.optionalThuTu().map(IntegerFilter::copy).orElse(null);
        this.daKy = other.optionalDaKy().map(BooleanFilter::copy).orElse(null);
        this.thoiGianThietLap = other.optionalThoiGianThietLap().map(InstantFilter::copy).orElse(null);
        this.thoiGianKy = other.optionalThoiGianKy().map(InstantFilter::copy).orElse(null);
        this.tepVanBanId = other.optionalTepVanBanId().map(LongFilter::copy).orElse(null);
        this.nguoiDungId = other.optionalNguoiDungId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public NguoiKyCriteria copy() {
        return new NguoiKyCriteria(this);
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

    public IntegerFilter getThuTu() {
        return thuTu;
    }

    public Optional<IntegerFilter> optionalThuTu() {
        return Optional.ofNullable(thuTu);
    }

    public IntegerFilter thuTu() {
        if (thuTu == null) {
            setThuTu(new IntegerFilter());
        }
        return thuTu;
    }

    public void setThuTu(IntegerFilter thuTu) {
        this.thuTu = thuTu;
    }

    public BooleanFilter getDaKy() {
        return daKy;
    }

    public Optional<BooleanFilter> optionalDaKy() {
        return Optional.ofNullable(daKy);
    }

    public BooleanFilter daKy() {
        if (daKy == null) {
            setDaKy(new BooleanFilter());
        }
        return daKy;
    }

    public void setDaKy(BooleanFilter daKy) {
        this.daKy = daKy;
    }

    public InstantFilter getThoiGianThietLap() {
        return thoiGianThietLap;
    }

    public Optional<InstantFilter> optionalThoiGianThietLap() {
        return Optional.ofNullable(thoiGianThietLap);
    }

    public InstantFilter thoiGianThietLap() {
        if (thoiGianThietLap == null) {
            setThoiGianThietLap(new InstantFilter());
        }
        return thoiGianThietLap;
    }

    public void setThoiGianThietLap(InstantFilter thoiGianThietLap) {
        this.thoiGianThietLap = thoiGianThietLap;
    }

    public InstantFilter getThoiGianKy() {
        return thoiGianKy;
    }

    public Optional<InstantFilter> optionalThoiGianKy() {
        return Optional.ofNullable(thoiGianKy);
    }

    public InstantFilter thoiGianKy() {
        if (thoiGianKy == null) {
            setThoiGianKy(new InstantFilter());
        }
        return thoiGianKy;
    }

    public void setThoiGianKy(InstantFilter thoiGianKy) {
        this.thoiGianKy = thoiGianKy;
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
        final NguoiKyCriteria that = (NguoiKyCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(loaiKy, that.loaiKy) &&
            Objects.equals(thuTu, that.thuTu) &&
            Objects.equals(daKy, that.daKy) &&
            Objects.equals(thoiGianThietLap, that.thoiGianThietLap) &&
            Objects.equals(thoiGianKy, that.thoiGianKy) &&
            Objects.equals(tepVanBanId, that.tepVanBanId) &&
            Objects.equals(nguoiDungId, that.nguoiDungId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, loaiKy, thuTu, daKy, thoiGianThietLap, thoiGianKy, tepVanBanId, nguoiDungId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NguoiKyCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalLoaiKy().map(f -> "loaiKy=" + f + ", ").orElse("") +
            optionalThuTu().map(f -> "thuTu=" + f + ", ").orElse("") +
            optionalDaKy().map(f -> "daKy=" + f + ", ").orElse("") +
            optionalThoiGianThietLap().map(f -> "thoiGianThietLap=" + f + ", ").orElse("") +
            optionalThoiGianKy().map(f -> "thoiGianKy=" + f + ", ").orElse("") +
            optionalTepVanBanId().map(f -> "tepVanBanId=" + f + ", ").orElse("") +
            optionalNguoiDungId().map(f -> "nguoiDungId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
