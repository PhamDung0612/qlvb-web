package qlvb.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import qlvb.domain.enumeration.DoKhan;
import qlvb.domain.enumeration.DoMat;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.domain.enumeration.TrangThaiVanBan;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link qlvb.domain.VanBan} entity. This class is used
 * in {@link qlvb.web.rest.VanBanResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /van-bans?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class VanBanCriteria implements Serializable, Criteria {

    /**
     * Class for filtering HuongVanBan
     */
    public static class HuongVanBanFilter extends Filter<HuongVanBan> {

        public HuongVanBanFilter() {}

        public HuongVanBanFilter(HuongVanBanFilter filter) {
            super(filter);
        }

        @Override
        public HuongVanBanFilter copy() {
            return new HuongVanBanFilter(this);
        }
    }

    /**
     * Class for filtering DoKhan
     */
    public static class DoKhanFilter extends Filter<DoKhan> {

        public DoKhanFilter() {}

        public DoKhanFilter(DoKhanFilter filter) {
            super(filter);
        }

        @Override
        public DoKhanFilter copy() {
            return new DoKhanFilter(this);
        }
    }

    /**
     * Class for filtering DoMat
     */
    public static class DoMatFilter extends Filter<DoMat> {

        public DoMatFilter() {}

        public DoMatFilter(DoMatFilter filter) {
            super(filter);
        }

        @Override
        public DoMatFilter copy() {
            return new DoMatFilter(this);
        }
    }

    /**
     * Class for filtering TrangThaiVanBan
     */
    public static class TrangThaiVanBanFilter extends Filter<TrangThaiVanBan> {

        public TrangThaiVanBanFilter() {}

        public TrangThaiVanBanFilter(TrangThaiVanBanFilter filter) {
            super(filter);
        }

        @Override
        public TrangThaiVanBanFilter copy() {
            return new TrangThaiVanBanFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private HuongVanBanFilter huong;

    private StringFilter trichYeu;

    private StringFilter hinhThuc;

    private DoKhanFilter doKhan;

    private DoMatFilter doMat;

    private StringFilter linhVuc;

    private LocalDateFilter hanXuLy;

    private InstantFilter ngayTao;

    private IntegerFilter so;

    private StringFilter soKyHieu;

    private LocalDateFilter ngayVanBan;

    private TrangThaiVanBanFilter trangThai;

    private StringFilter lyDoTraLai;

    private StringFilter coQuanBanHanh;

    private LocalDateFilter ngayDen;

    private LongFilter donViId;

    private LongFilter soVanBanId;

    private LongFilter nguoiTaoId;

    private LongFilter nguoiXuLyId;

    private Boolean distinct;

    public VanBanCriteria() {}

    public VanBanCriteria(VanBanCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.huong = other.optionalHuong().map(HuongVanBanFilter::copy).orElse(null);
        this.trichYeu = other.optionalTrichYeu().map(StringFilter::copy).orElse(null);
        this.hinhThuc = other.optionalHinhThuc().map(StringFilter::copy).orElse(null);
        this.doKhan = other.optionalDoKhan().map(DoKhanFilter::copy).orElse(null);
        this.doMat = other.optionalDoMat().map(DoMatFilter::copy).orElse(null);
        this.linhVuc = other.optionalLinhVuc().map(StringFilter::copy).orElse(null);
        this.hanXuLy = other.optionalHanXuLy().map(LocalDateFilter::copy).orElse(null);
        this.ngayTao = other.optionalNgayTao().map(InstantFilter::copy).orElse(null);
        this.so = other.optionalSo().map(IntegerFilter::copy).orElse(null);
        this.soKyHieu = other.optionalSoKyHieu().map(StringFilter::copy).orElse(null);
        this.ngayVanBan = other.optionalNgayVanBan().map(LocalDateFilter::copy).orElse(null);
        this.trangThai = other.optionalTrangThai().map(TrangThaiVanBanFilter::copy).orElse(null);
        this.lyDoTraLai = other.optionalLyDoTraLai().map(StringFilter::copy).orElse(null);
        this.coQuanBanHanh = other.optionalCoQuanBanHanh().map(StringFilter::copy).orElse(null);
        this.ngayDen = other.optionalNgayDen().map(LocalDateFilter::copy).orElse(null);
        this.donViId = other.optionalDonViId().map(LongFilter::copy).orElse(null);
        this.soVanBanId = other.optionalSoVanBanId().map(LongFilter::copy).orElse(null);
        this.nguoiTaoId = other.optionalNguoiTaoId().map(LongFilter::copy).orElse(null);
        this.nguoiXuLyId = other.optionalNguoiXuLyId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public VanBanCriteria copy() {
        return new VanBanCriteria(this);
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

    public HuongVanBanFilter getHuong() {
        return huong;
    }

    public Optional<HuongVanBanFilter> optionalHuong() {
        return Optional.ofNullable(huong);
    }

    public HuongVanBanFilter huong() {
        if (huong == null) {
            setHuong(new HuongVanBanFilter());
        }
        return huong;
    }

    public void setHuong(HuongVanBanFilter huong) {
        this.huong = huong;
    }

    public StringFilter getTrichYeu() {
        return trichYeu;
    }

    public Optional<StringFilter> optionalTrichYeu() {
        return Optional.ofNullable(trichYeu);
    }

    public StringFilter trichYeu() {
        if (trichYeu == null) {
            setTrichYeu(new StringFilter());
        }
        return trichYeu;
    }

    public void setTrichYeu(StringFilter trichYeu) {
        this.trichYeu = trichYeu;
    }

    public StringFilter getHinhThuc() {
        return hinhThuc;
    }

    public Optional<StringFilter> optionalHinhThuc() {
        return Optional.ofNullable(hinhThuc);
    }

    public StringFilter hinhThuc() {
        if (hinhThuc == null) {
            setHinhThuc(new StringFilter());
        }
        return hinhThuc;
    }

    public void setHinhThuc(StringFilter hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public DoKhanFilter getDoKhan() {
        return doKhan;
    }

    public Optional<DoKhanFilter> optionalDoKhan() {
        return Optional.ofNullable(doKhan);
    }

    public DoKhanFilter doKhan() {
        if (doKhan == null) {
            setDoKhan(new DoKhanFilter());
        }
        return doKhan;
    }

    public void setDoKhan(DoKhanFilter doKhan) {
        this.doKhan = doKhan;
    }

    public DoMatFilter getDoMat() {
        return doMat;
    }

    public Optional<DoMatFilter> optionalDoMat() {
        return Optional.ofNullable(doMat);
    }

    public DoMatFilter doMat() {
        if (doMat == null) {
            setDoMat(new DoMatFilter());
        }
        return doMat;
    }

    public void setDoMat(DoMatFilter doMat) {
        this.doMat = doMat;
    }

    public StringFilter getLinhVuc() {
        return linhVuc;
    }

    public Optional<StringFilter> optionalLinhVuc() {
        return Optional.ofNullable(linhVuc);
    }

    public StringFilter linhVuc() {
        if (linhVuc == null) {
            setLinhVuc(new StringFilter());
        }
        return linhVuc;
    }

    public void setLinhVuc(StringFilter linhVuc) {
        this.linhVuc = linhVuc;
    }

    public LocalDateFilter getHanXuLy() {
        return hanXuLy;
    }

    public Optional<LocalDateFilter> optionalHanXuLy() {
        return Optional.ofNullable(hanXuLy);
    }

    public LocalDateFilter hanXuLy() {
        if (hanXuLy == null) {
            setHanXuLy(new LocalDateFilter());
        }
        return hanXuLy;
    }

    public void setHanXuLy(LocalDateFilter hanXuLy) {
        this.hanXuLy = hanXuLy;
    }

    public InstantFilter getNgayTao() {
        return ngayTao;
    }

    public Optional<InstantFilter> optionalNgayTao() {
        return Optional.ofNullable(ngayTao);
    }

    public InstantFilter ngayTao() {
        if (ngayTao == null) {
            setNgayTao(new InstantFilter());
        }
        return ngayTao;
    }

    public void setNgayTao(InstantFilter ngayTao) {
        this.ngayTao = ngayTao;
    }

    public IntegerFilter getSo() {
        return so;
    }

    public Optional<IntegerFilter> optionalSo() {
        return Optional.ofNullable(so);
    }

    public IntegerFilter so() {
        if (so == null) {
            setSo(new IntegerFilter());
        }
        return so;
    }

    public void setSo(IntegerFilter so) {
        this.so = so;
    }

    public StringFilter getSoKyHieu() {
        return soKyHieu;
    }

    public Optional<StringFilter> optionalSoKyHieu() {
        return Optional.ofNullable(soKyHieu);
    }

    public StringFilter soKyHieu() {
        if (soKyHieu == null) {
            setSoKyHieu(new StringFilter());
        }
        return soKyHieu;
    }

    public void setSoKyHieu(StringFilter soKyHieu) {
        this.soKyHieu = soKyHieu;
    }

    public LocalDateFilter getNgayVanBan() {
        return ngayVanBan;
    }

    public Optional<LocalDateFilter> optionalNgayVanBan() {
        return Optional.ofNullable(ngayVanBan);
    }

    public LocalDateFilter ngayVanBan() {
        if (ngayVanBan == null) {
            setNgayVanBan(new LocalDateFilter());
        }
        return ngayVanBan;
    }

    public void setNgayVanBan(LocalDateFilter ngayVanBan) {
        this.ngayVanBan = ngayVanBan;
    }

    public TrangThaiVanBanFilter getTrangThai() {
        return trangThai;
    }

    public Optional<TrangThaiVanBanFilter> optionalTrangThai() {
        return Optional.ofNullable(trangThai);
    }

    public TrangThaiVanBanFilter trangThai() {
        if (trangThai == null) {
            setTrangThai(new TrangThaiVanBanFilter());
        }
        return trangThai;
    }

    public void setTrangThai(TrangThaiVanBanFilter trangThai) {
        this.trangThai = trangThai;
    }

    public StringFilter getLyDoTraLai() {
        return lyDoTraLai;
    }

    public Optional<StringFilter> optionalLyDoTraLai() {
        return Optional.ofNullable(lyDoTraLai);
    }

    public StringFilter lyDoTraLai() {
        if (lyDoTraLai == null) {
            setLyDoTraLai(new StringFilter());
        }
        return lyDoTraLai;
    }

    public void setLyDoTraLai(StringFilter lyDoTraLai) {
        this.lyDoTraLai = lyDoTraLai;
    }

    public StringFilter getCoQuanBanHanh() {
        return coQuanBanHanh;
    }

    public Optional<StringFilter> optionalCoQuanBanHanh() {
        return Optional.ofNullable(coQuanBanHanh);
    }

    public StringFilter coQuanBanHanh() {
        if (coQuanBanHanh == null) {
            setCoQuanBanHanh(new StringFilter());
        }
        return coQuanBanHanh;
    }

    public void setCoQuanBanHanh(StringFilter coQuanBanHanh) {
        this.coQuanBanHanh = coQuanBanHanh;
    }

    public LocalDateFilter getNgayDen() {
        return ngayDen;
    }

    public Optional<LocalDateFilter> optionalNgayDen() {
        return Optional.ofNullable(ngayDen);
    }

    public LocalDateFilter ngayDen() {
        if (ngayDen == null) {
            setNgayDen(new LocalDateFilter());
        }
        return ngayDen;
    }

    public void setNgayDen(LocalDateFilter ngayDen) {
        this.ngayDen = ngayDen;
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

    public LongFilter getSoVanBanId() {
        return soVanBanId;
    }

    public Optional<LongFilter> optionalSoVanBanId() {
        return Optional.ofNullable(soVanBanId);
    }

    public LongFilter soVanBanId() {
        if (soVanBanId == null) {
            setSoVanBanId(new LongFilter());
        }
        return soVanBanId;
    }

    public void setSoVanBanId(LongFilter soVanBanId) {
        this.soVanBanId = soVanBanId;
    }

    public LongFilter getNguoiTaoId() {
        return nguoiTaoId;
    }

    public Optional<LongFilter> optionalNguoiTaoId() {
        return Optional.ofNullable(nguoiTaoId);
    }

    public LongFilter nguoiTaoId() {
        if (nguoiTaoId == null) {
            setNguoiTaoId(new LongFilter());
        }
        return nguoiTaoId;
    }

    public void setNguoiTaoId(LongFilter nguoiTaoId) {
        this.nguoiTaoId = nguoiTaoId;
    }

    public LongFilter getNguoiXuLyId() {
        return nguoiXuLyId;
    }

    public Optional<LongFilter> optionalNguoiXuLyId() {
        return Optional.ofNullable(nguoiXuLyId);
    }

    public LongFilter nguoiXuLyId() {
        if (nguoiXuLyId == null) {
            setNguoiXuLyId(new LongFilter());
        }
        return nguoiXuLyId;
    }

    public void setNguoiXuLyId(LongFilter nguoiXuLyId) {
        this.nguoiXuLyId = nguoiXuLyId;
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
        final VanBanCriteria that = (VanBanCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(huong, that.huong) &&
            Objects.equals(trichYeu, that.trichYeu) &&
            Objects.equals(hinhThuc, that.hinhThuc) &&
            Objects.equals(doKhan, that.doKhan) &&
            Objects.equals(doMat, that.doMat) &&
            Objects.equals(linhVuc, that.linhVuc) &&
            Objects.equals(hanXuLy, that.hanXuLy) &&
            Objects.equals(ngayTao, that.ngayTao) &&
            Objects.equals(so, that.so) &&
            Objects.equals(soKyHieu, that.soKyHieu) &&
            Objects.equals(ngayVanBan, that.ngayVanBan) &&
            Objects.equals(trangThai, that.trangThai) &&
            Objects.equals(lyDoTraLai, that.lyDoTraLai) &&
            Objects.equals(coQuanBanHanh, that.coQuanBanHanh) &&
            Objects.equals(ngayDen, that.ngayDen) &&
            Objects.equals(donViId, that.donViId) &&
            Objects.equals(soVanBanId, that.soVanBanId) &&
            Objects.equals(nguoiTaoId, that.nguoiTaoId) &&
            Objects.equals(nguoiXuLyId, that.nguoiXuLyId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            huong,
            trichYeu,
            hinhThuc,
            doKhan,
            doMat,
            linhVuc,
            hanXuLy,
            ngayTao,
            so,
            soKyHieu,
            ngayVanBan,
            trangThai,
            lyDoTraLai,
            coQuanBanHanh,
            ngayDen,
            donViId,
            soVanBanId,
            nguoiTaoId,
            nguoiXuLyId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "VanBanCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalHuong().map(f -> "huong=" + f + ", ").orElse("") +
            optionalTrichYeu().map(f -> "trichYeu=" + f + ", ").orElse("") +
            optionalHinhThuc().map(f -> "hinhThuc=" + f + ", ").orElse("") +
            optionalDoKhan().map(f -> "doKhan=" + f + ", ").orElse("") +
            optionalDoMat().map(f -> "doMat=" + f + ", ").orElse("") +
            optionalLinhVuc().map(f -> "linhVuc=" + f + ", ").orElse("") +
            optionalHanXuLy().map(f -> "hanXuLy=" + f + ", ").orElse("") +
            optionalNgayTao().map(f -> "ngayTao=" + f + ", ").orElse("") +
            optionalSo().map(f -> "so=" + f + ", ").orElse("") +
            optionalSoKyHieu().map(f -> "soKyHieu=" + f + ", ").orElse("") +
            optionalNgayVanBan().map(f -> "ngayVanBan=" + f + ", ").orElse("") +
            optionalTrangThai().map(f -> "trangThai=" + f + ", ").orElse("") +
            optionalLyDoTraLai().map(f -> "lyDoTraLai=" + f + ", ").orElse("") +
            optionalCoQuanBanHanh().map(f -> "coQuanBanHanh=" + f + ", ").orElse("") +
            optionalNgayDen().map(f -> "ngayDen=" + f + ", ").orElse("") +
            optionalDonViId().map(f -> "donViId=" + f + ", ").orElse("") +
            optionalSoVanBanId().map(f -> "soVanBanId=" + f + ", ").orElse("") +
            optionalNguoiTaoId().map(f -> "nguoiTaoId=" + f + ", ").orElse("") +
            optionalNguoiXuLyId().map(f -> "nguoiXuLyId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
