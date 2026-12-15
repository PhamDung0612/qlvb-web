package qlvb.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class LichSuKyCriteriaTest {

    @Test
    void newLichSuKyCriteriaHasAllFiltersNullTest() {
        var lichSuKyCriteria = new LichSuKyCriteria();
        assertThat(lichSuKyCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void lichSuKyCriteriaFluentMethodsCreatesFiltersTest() {
        var lichSuKyCriteria = new LichSuKyCriteria();

        setAllFilters(lichSuKyCriteria);

        assertThat(lichSuKyCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void lichSuKyCriteriaCopyCreatesNullFilterTest() {
        var lichSuKyCriteria = new LichSuKyCriteria();
        var copy = lichSuKyCriteria.copy();

        assertThat(lichSuKyCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(lichSuKyCriteria)
        );
    }

    @Test
    void lichSuKyCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var lichSuKyCriteria = new LichSuKyCriteria();
        setAllFilters(lichSuKyCriteria);

        var copy = lichSuKyCriteria.copy();

        assertThat(lichSuKyCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(lichSuKyCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var lichSuKyCriteria = new LichSuKyCriteria();

        assertThat(lichSuKyCriteria).hasToString("LichSuKyCriteria{}");
    }

    private static void setAllFilters(LichSuKyCriteria lichSuKyCriteria) {
        lichSuKyCriteria.id();
        lichSuKyCriteria.loaiKy();
        lichSuKyCriteria.thoiGian();
        lichSuKyCriteria.maBamTruoc();
        lichSuKyCriteria.maBamSau();
        lichSuKyCriteria.ketQua();
        lichSuKyCriteria.thongBao();
        lichSuKyCriteria.tepVanBanId();
        lichSuKyCriteria.nguoiDungId();
        lichSuKyCriteria.chungThuSoId();
        lichSuKyCriteria.distinct();
    }

    private static Condition<LichSuKyCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getLoaiKy()) &&
                condition.apply(criteria.getThoiGian()) &&
                condition.apply(criteria.getMaBamTruoc()) &&
                condition.apply(criteria.getMaBamSau()) &&
                condition.apply(criteria.getKetQua()) &&
                condition.apply(criteria.getThongBao()) &&
                condition.apply(criteria.getTepVanBanId()) &&
                condition.apply(criteria.getNguoiDungId()) &&
                condition.apply(criteria.getChungThuSoId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<LichSuKyCriteria> copyFiltersAre(LichSuKyCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getLoaiKy(), copy.getLoaiKy()) &&
                condition.apply(criteria.getThoiGian(), copy.getThoiGian()) &&
                condition.apply(criteria.getMaBamTruoc(), copy.getMaBamTruoc()) &&
                condition.apply(criteria.getMaBamSau(), copy.getMaBamSau()) &&
                condition.apply(criteria.getKetQua(), copy.getKetQua()) &&
                condition.apply(criteria.getThongBao(), copy.getThongBao()) &&
                condition.apply(criteria.getTepVanBanId(), copy.getTepVanBanId()) &&
                condition.apply(criteria.getNguoiDungId(), copy.getNguoiDungId()) &&
                condition.apply(criteria.getChungThuSoId(), copy.getChungThuSoId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
