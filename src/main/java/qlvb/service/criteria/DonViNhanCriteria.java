package qlvb.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import qlvb.domain.enumeration.KetQuaKiemTra;
import qlvb.domain.enumeration.TrangThaiNhan;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link qlvb.domain.DonViNhan} entity. This class is used
 * in {@link qlvb.web.rest.DonViNhanResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /don-vi-nhans?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DonViNhanCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TrangThaiNhan
     */
    public static class TrangThaiNhanFilter extends Filter<TrangThaiNhan> {

        public TrangThaiNhanFilter() {}

        public TrangThaiNhanFilter(TrangThaiNhanFilter filter) {
            super(filter);
        }

        @Override
        public TrangThaiNhanFilter copy() {
            return new TrangThaiNhanFilter(this);
        }
    }

    /**
     * Class for filtering KetQuaKiemTra
     */
    public static class KetQuaKiemTraFilter extends Filter<KetQuaKiemTra> {

        public KetQuaKiemTraFilter() {}

        public KetQuaKiemTraFilter(KetQuaKiemTraFilter filter) {
            super(filter);
        }

        @Override
        public KetQuaKiemTraFilter copy() {
            return new KetQuaKiemTraFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private TrangThaiNhanFilter trangThai;

    private InstantFilter ngayGui;

    private InstantFilter ngayNhan;

    private KetQuaKiemTraFilter ketQuaKiemTra;

    private StringFilter ghiChu;

    private LongFilter vanBanDiId;

    private LongFilter donViId;

    private LongFilter vanBanDenId;

    private Boolean distinct;

    public DonViNhanCriteria() {}

    public DonViNhanCriteria(DonViNhanCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.trangThai = other.optionalTrangThai().map(TrangThaiNhanFilter::copy).orElse(null);
        this.ngayGui = other.optionalNgayGui().map(InstantFilter::copy).orElse(null);
        this.ngayNhan = other.optionalNgayNhan().map(InstantFilter::copy).orElse(null);
        this.ketQuaKiemTra = other.optionalKetQuaKiemTra().map(KetQuaKiemTraFilter::copy).orElse(null);
        this.ghiChu = other.optionalGhiChu().map(StringFilter::copy).orElse(null);
        this.vanBanDiId = other.optionalVanBanDiId().map(LongFilter::copy).orElse(null);
        this.donViId = other.optionalDonViId().map(LongFilter::copy).orElse(null);
        this.vanBanDenId = other.optionalVanBanDenId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public DonViNhanCriteria copy() {
        return new DonViNhanCriteria(this);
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

    public TrangThaiNhanFilter getTrangThai() {
        return trangThai;
    }

    public Optional<TrangThaiNhanFilter> optionalTrangThai() {
        return Optional.ofNullable(trangThai);
    }

    public TrangThaiNhanFilter trangThai() {
        if (trangThai == null) {
            setTrangThai(new TrangThaiNhanFilter());
        }
        return trangThai;
    }

    public void setTrangThai(TrangThaiNhanFilter trangThai) {
        this.trangThai = trangThai;
    }

    public InstantFilter getNgayGui() {
        return ngayGui;
    }

    public Optional<InstantFilter> optionalNgayGui() {
        return Optional.ofNullable(ngayGui);
    }

    public InstantFilter ngayGui() {
        if (ngayGui == null) {
            setNgayGui(new InstantFilter());
        }
        return ngayGui;
    }

    public void setNgayGui(InstantFilter ngayGui) {
        this.ngayGui = ngayGui;
    }

    public InstantFilter getNgayNhan() {
        return ngayNhan;
    }

    public Optional<InstantFilter> optionalNgayNhan() {
        return Optional.ofNullable(ngayNhan);
    }

    public InstantFilter ngayNhan() {
        if (ngayNhan == null) {
            setNgayNhan(new InstantFilter());
        }
        return ngayNhan;
    }

    public void setNgayNhan(InstantFilter ngayNhan) {
        this.ngayNhan = ngayNhan;
    }

    public KetQuaKiemTraFilter getKetQuaKiemTra() {
        return ketQuaKiemTra;
    }

    public Optional<KetQuaKiemTraFilter> optionalKetQuaKiemTra() {
        return Optional.ofNullable(ketQuaKiemTra);
    }

    public KetQuaKiemTraFilter ketQuaKiemTra() {
        if (ketQuaKiemTra == null) {
            setKetQuaKiemTra(new KetQuaKiemTraFilter());
        }
        return ketQuaKiemTra;
    }

    public void setKetQuaKiemTra(KetQuaKiemTraFilter ketQuaKiemTra) {
        this.ketQuaKiemTra = ketQuaKiemTra;
    }

    public StringFilter getGhiChu() {
        return ghiChu;
    }

    public Optional<StringFilter> optionalGhiChu() {
        return Optional.ofNullable(ghiChu);
    }

    public StringFilter ghiChu() {
        if (ghiChu == null) {
            setGhiChu(new StringFilter());
        }
        return ghiChu;
    }

    public void setGhiChu(StringFilter ghiChu) {
        this.ghiChu = ghiChu;
    }

    public LongFilter getVanBanDiId() {
        return vanBanDiId;
    }

    public Optional<LongFilter> optionalVanBanDiId() {
        return Optional.ofNullable(vanBanDiId);
    }

    public LongFilter vanBanDiId() {
        if (vanBanDiId == null) {
            setVanBanDiId(new LongFilter());
        }
        return vanBanDiId;
    }

    public void setVanBanDiId(LongFilter vanBanDiId) {
        this.vanBanDiId = vanBanDiId;
    }

    public LongFilter getDonViId() {
        return donViId;
    }

    public Optional<LongFilter> optionalDonViId() {
        return Optional.ofNullable(donViId);
    }

    public LongFilter donViId() {
        if (donViId == null) {
            setDonViId(new LongFilter());
        }
        return donViId;
    }

    public void setDonViId(LongFilter donViId) {
        this.donViId = donViId;
    }

    public LongFilter getVanBanDenId() {
        return vanBanDenId;
    }

    public Optional<LongFilter> optionalVanBanDenId() {
        return Optional.ofNullable(vanBanDenId);
    }

    public LongFilter vanBanDenId() {
        if (vanBanDenId == null) {
            setVanBanDenId(new LongFilter());
        }
        return vanBanDenId;
    }

    public void setVanBanDenId(LongFilter vanBanDenId) {
        this.vanBanDenId = vanBanDenId;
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
        final DonViNhanCriteria that = (DonViNhanCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(trangThai, that.trangThai) &&
            Objects.equals(ngayGui, that.ngayGui) &&
            Objects.equals(ngayNhan, that.ngayNhan) &&
            Objects.equals(ketQuaKiemTra, that.ketQuaKiemTra) &&
            Objects.equals(ghiChu, that.ghiChu) &&
            Objects.equals(vanBanDiId, that.vanBanDiId) &&
            Objects.equals(donViId, that.donViId) &&
            Objects.equals(vanBanDenId, that.vanBanDenId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, trangThai, ngayGui, ngayNhan, ketQuaKiemTra, ghiChu, vanBanDiId, donViId, vanBanDenId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DonViNhanCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTrangThai().map(f -> "trangThai=" + f + ", ").orElse("") +
            optionalNgayGui().map(f -> "ngayGui=" + f + ", ").orElse("") +
            optionalNgayNhan().map(f -> "ngayNhan=" + f + ", ").orElse("") +
            optionalKetQuaKiemTra().map(f -> "ketQuaKiemTra=" + f + ", ").orElse("") +
            optionalGhiChu().map(f -> "ghiChu=" + f + ", ").orElse("") +
            optionalVanBanDiId().map(f -> "vanBanDiId=" + f + ", ").orElse("") +
            optionalDonViId().map(f -> "donViId=" + f + ", ").orElse("") +
            optionalVanBanDenId().map(f -> "vanBanDenId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
