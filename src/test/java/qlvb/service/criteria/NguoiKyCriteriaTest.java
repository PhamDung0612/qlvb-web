package qlvb.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class NguoiKyCriteriaTest {

    @Test
    void newNguoiKyCriteriaHasAllFiltersNullTest() {
        var nguoiKyCriteria = new NguoiKyCriteria();
        assertThat(nguoiKyCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void nguoiKyCriteriaFluentMethodsCreatesFiltersTest() {
        var nguoiKyCriteria = new NguoiKyCriteria();

        setAllFilters(nguoiKyCriteria);

        assertThat(nguoiKyCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void nguoiKyCriteriaCopyCreatesNullFilterTest() {
        var nguoiKyCriteria = new NguoiKyCriteria();
        var copy = nguoiKyCriteria.copy();

        assertThat(nguoiKyCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(nguoiKyCriteria)
        );
    }

    @Test
    void nguoiKyCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var nguoiKyCriteria = new NguoiKyCriteria();
        setAllFilters(nguoiKyCriteria);

        var copy = nguoiKyCriteria.copy();

        assertThat(nguoiKyCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(nguoiKyCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var nguoiKyCriteria = new NguoiKyCriteria();

        assertThat(nguoiKyCriteria).hasToString("NguoiKyCriteria{}");
    }

    private static void setAllFilters(NguoiKyCriteria nguoiKyCriteria) {
        nguoiKyCriteria.id();
        nguoiKyCriteria.loaiKy();
        nguoiKyCriteria.thuTu();
        nguoiKyCriteria.daKy();
        nguoiKyCriteria.thoiGianThietLap();
        nguoiKyCriteria.thoiGianKy();
        nguoiKyCriteria.tepVanBanId();
        nguoiKyCriteria.nguoiDungId();
        nguoiKyCriteria.distinct();
    }

    private static Condition<NguoiKyCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getLoaiKy()) &&
                condition.apply(criteria.getThuTu()) &&
                condition.apply(criteria.getDaKy()) &&
                condition.apply(criteria.getThoiGianThietLap()) &&
                condition.apply(criteria.getThoiGianKy()) &&
                condition.apply(criteria.getTepVanBanId()) &&
                condition.apply(criteria.getNguoiDungId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<NguoiKyCriteria> copyFiltersAre(NguoiKyCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getLoaiKy(), copy.getLoaiKy()) &&
                condition.apply(criteria.getThuTu(), copy.getThuTu()) &&
                condition.apply(criteria.getDaKy(), copy.getDaKy()) &&
                condition.apply(criteria.getThoiGianThietLap(), copy.getThoiGianThietLap()) &&
                condition.apply(criteria.getThoiGianKy(), copy.getThoiGianKy()) &&
                condition.apply(criteria.getTepVanBanId(), copy.getTepVanBanId()) &&
                condition.apply(criteria.getNguoiDungId(), copy.getNguoiDungId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
