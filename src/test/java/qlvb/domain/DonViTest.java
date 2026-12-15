package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.DonViTestSamples.*;
import static qlvb.domain.DonViTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class DonViTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DonVi.class);
        DonVi donVi1 = getDonViSample1();
        DonVi donVi2 = new DonVi();
        assertThat(donVi1).isNotEqualTo(donVi2);

        donVi2.setId(donVi1.getId());
        assertThat(donVi1).isEqualTo(donVi2);

        donVi2 = getDonViSample2();
        assertThat(donVi1).isNotEqualTo(donVi2);
    }

    @Test
    void parentTest() {
        DonVi donVi = getDonViRandomSampleGenerator();
        DonVi donViBack = getDonViRandomSampleGenerator();

        donVi.setParent(donViBack);
        assertThat(donVi.getParent()).isEqualTo(donViBack);

        donVi.parent(null);
        assertThat(donVi.getParent()).isNull();
    }
}
