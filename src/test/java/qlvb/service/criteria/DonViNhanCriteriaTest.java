package qlvb.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class DonViNhanCriteriaTest {

    @Test
    void newDonViNhanCriteriaHasAllFiltersNullTest() {
        var donViNhanCriteria = new DonViNhanCriteria();
        assertThat(donViNhanCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void donViNhanCriteriaFluentMethodsCreatesFiltersTest() {
        var donViNhanCriteria = new DonViNhanCriteria();

        setAllFilters(donViNhanCriteria);

        assertThat(donViNhanCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void donViNhanCriteriaCopyCreatesNullFilterTest() {
        var donViNhanCriteria = new DonViNhanCriteria();
        var copy = donViNhanCriteria.copy();

        assertThat(donViNhanCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(donViNhanCriteria)
        );
    }

    @Test
    void donViNhanCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var donViNhanCriteria = new DonViNhanCriteria();
        setAllFilters(donViNhanCriteria);

        var copy = donViNhanCriteria.copy();

        assertThat(donViNhanCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(donViNhanCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var donViNhanCriteria = new DonViNhanCriteria();

        assertThat(donViNhanCriteria).hasToString("DonViNhanCriteria{}");
    }

    private static void setAllFilters(DonViNhanCriteria donViNhanCriteria) {
        donViNhanCriteria.id();
        donViNhanCriteria.trangThai();
        donViNhanCriteria.ngayGui();
        donViNhanCriteria.ngayNhan();
        donViNhanCriteria.ketQuaKiemTra();
        donViNhanCriteria.ghiChu();
        donViNhanCriteria.vanBanDiId();
        donViNhanCriteria.donViId();
        donViNhanCriteria.vanBanDenId();
        donViNhanCriteria.distinct();
    }

    private static Condition<DonViNhanCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTrangThai()) &&
                condition.apply(criteria.getNgayGui()) &&
                condition.apply(criteria.getNgayNhan()) &&
                condition.apply(criteria.getKetQuaKiemTra()) &&
                condition.apply(criteria.getGhiChu()) &&
                condition.apply(criteria.getVanBanDiId()) &&
                condition.apply(criteria.getDonViId()) &&
                condition.apply(criteria.getVanBanDenId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<DonViNhanCriteria> copyFiltersAre(DonViNhanCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTrangThai(), copy.getTrangThai()) &&
                condition.apply(criteria.getNgayGui(), copy.getNgayGui()) &&
                condition.apply(criteria.getNgayNhan(), copy.getNgayNhan()) &&
                condition.apply(criteria.getKetQuaKiemTra(), copy.getKetQuaKiemTra()) &&
                condition.apply(criteria.getGhiChu(), copy.getGhiChu()) &&
                condition.apply(criteria.getVanBanDiId(), copy.getVanBanDiId()) &&
                condition.apply(criteria.getDonViId(), copy.getDonViId()) &&
                condition.apply(criteria.getVanBanDenId(), copy.getVanBanDenId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
