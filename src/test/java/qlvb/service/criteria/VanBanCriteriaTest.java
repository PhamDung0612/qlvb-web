package qlvb.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class VanBanCriteriaTest {

    @Test
    void newVanBanCriteriaHasAllFiltersNullTest() {
        var vanBanCriteria = new VanBanCriteria();
        assertThat(vanBanCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void vanBanCriteriaFluentMethodsCreatesFiltersTest() {
        var vanBanCriteria = new VanBanCriteria();

        setAllFilters(vanBanCriteria);

        assertThat(vanBanCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void vanBanCriteriaCopyCreatesNullFilterTest() {
        var vanBanCriteria = new VanBanCriteria();
        var copy = vanBanCriteria.copy();

        assertThat(vanBanCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(vanBanCriteria)
        );
    }

    @Test
    void vanBanCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var vanBanCriteria = new VanBanCriteria();
        setAllFilters(vanBanCriteria);

        var copy = vanBanCriteria.copy();

        assertThat(vanBanCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(vanBanCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var vanBanCriteria = new VanBanCriteria();

        assertThat(vanBanCriteria).hasToString("VanBanCriteria{}");
    }

    private static void setAllFilters(VanBanCriteria vanBanCriteria) {
        vanBanCriteria.id();
        vanBanCriteria.huong();
        vanBanCriteria.trichYeu();
        vanBanCriteria.hinhThuc();
        vanBanCriteria.doKhan();
        vanBanCriteria.doMat();
        vanBanCriteria.linhVuc();
        vanBanCriteria.hanXuLy();
        vanBanCriteria.ngayTao();
        vanBanCriteria.so();
        vanBanCriteria.soKyHieu();
        vanBanCriteria.ngayVanBan();
        vanBanCriteria.trangThai();
        vanBanCriteria.lyDoTraLai();
        vanBanCriteria.coQuanBanHanh();
        vanBanCriteria.ngayDen();
        vanBanCriteria.donViId();
        vanBanCriteria.soVanBanId();
        vanBanCriteria.nguoiTaoId();
        vanBanCriteria.nguoiXuLyId();
        vanBanCriteria.distinct();
    }

    private static Condition<VanBanCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getHuong()) &&
                condition.apply(criteria.getTrichYeu()) &&
                condition.apply(criteria.getHinhThuc()) &&
                condition.apply(criteria.getDoKhan()) &&
                condition.apply(criteria.getDoMat()) &&
                condition.apply(criteria.getLinhVuc()) &&
                condition.apply(criteria.getHanXuLy()) &&
                condition.apply(criteria.getNgayTao()) &&
                condition.apply(criteria.getSo()) &&
                condition.apply(criteria.getSoKyHieu()) &&
                condition.apply(criteria.getNgayVanBan()) &&
                condition.apply(criteria.getTrangThai()) &&
                condition.apply(criteria.getLyDoTraLai()) &&
                condition.apply(criteria.getCoQuanBanHanh()) &&
                condition.apply(criteria.getNgayDen()) &&
                condition.apply(criteria.getDonViId()) &&
                condition.apply(criteria.getSoVanBanId()) &&
                condition.apply(criteria.getNguoiTaoId()) &&
                condition.apply(criteria.getNguoiXuLyId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<VanBanCriteria> copyFiltersAre(VanBanCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getHuong(), copy.getHuong()) &&
                condition.apply(criteria.getTrichYeu(), copy.getTrichYeu()) &&
                condition.apply(criteria.getHinhThuc(), copy.getHinhThuc()) &&
                condition.apply(criteria.getDoKhan(), copy.getDoKhan()) &&
                condition.apply(criteria.getDoMat(), copy.getDoMat()) &&
                condition.apply(criteria.getLinhVuc(), copy.getLinhVuc()) &&
                condition.apply(criteria.getHanXuLy(), copy.getHanXuLy()) &&
                condition.apply(criteria.getNgayTao(), copy.getNgayTao()) &&
                condition.apply(criteria.getSo(), copy.getSo()) &&
                condition.apply(criteria.getSoKyHieu(), copy.getSoKyHieu()) &&
                condition.apply(criteria.getNgayVanBan(), copy.getNgayVanBan()) &&
                condition.apply(criteria.getTrangThai(), copy.getTrangThai()) &&
                condition.apply(criteria.getLyDoTraLai(), copy.getLyDoTraLai()) &&
                condition.apply(criteria.getCoQuanBanHanh(), copy.getCoQuanBanHanh()) &&
                condition.apply(criteria.getNgayDen(), copy.getNgayDen()) &&
                condition.apply(criteria.getDonViId(), copy.getDonViId()) &&
                condition.apply(criteria.getSoVanBanId(), copy.getSoVanBanId()) &&
                condition.apply(criteria.getNguoiTaoId(), copy.getNguoiTaoId()) &&
                condition.apply(criteria.getNguoiXuLyId(), copy.getNguoiXuLyId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
