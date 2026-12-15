package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.ChucVuTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class ChucVuTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ChucVu.class);
        ChucVu chucVu1 = getChucVuSample1();
        ChucVu chucVu2 = new ChucVu();
        assertThat(chucVu1).isNotEqualTo(chucVu2);

        chucVu2.setId(chucVu1.getId());
        assertThat(chucVu1).isEqualTo(chucVu2);

        chucVu2 = getChucVuSample2();
        assertThat(chucVu1).isNotEqualTo(chucVu2);
    }
}
