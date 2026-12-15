package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.ChungThuSoTestSamples.*;
import static qlvb.domain.NguoiDungTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class ChungThuSoTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ChungThuSo.class);
        ChungThuSo chungThuSo1 = getChungThuSoSample1();
        ChungThuSo chungThuSo2 = new ChungThuSo();
        assertThat(chungThuSo1).isNotEqualTo(chungThuSo2);

        chungThuSo2.setId(chungThuSo1.getId());
        assertThat(chungThuSo1).isEqualTo(chungThuSo2);

        chungThuSo2 = getChungThuSoSample2();
        assertThat(chungThuSo1).isNotEqualTo(chungThuSo2);
    }

    @Test
    void nguoiDungTest() {
        ChungThuSo chungThuSo = getChungThuSoRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        chungThuSo.setNguoiDung(nguoiDungBack);
        assertThat(chungThuSo.getNguoiDung()).isEqualTo(nguoiDungBack);

        chungThuSo.nguoiDung(null);
        assertThat(chungThuSo.getNguoiDung()).isNull();
    }
}
