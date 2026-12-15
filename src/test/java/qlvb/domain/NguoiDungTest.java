package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.ChucVuTestSamples.*;
import static qlvb.domain.DonViTestSamples.*;
import static qlvb.domain.NguoiDungTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class NguoiDungTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(NguoiDung.class);
        NguoiDung nguoiDung1 = getNguoiDungSample1();
        NguoiDung nguoiDung2 = new NguoiDung();
        assertThat(nguoiDung1).isNotEqualTo(nguoiDung2);

        nguoiDung2.setId(nguoiDung1.getId());
        assertThat(nguoiDung1).isEqualTo(nguoiDung2);

        nguoiDung2 = getNguoiDungSample2();
        assertThat(nguoiDung1).isNotEqualTo(nguoiDung2);
    }

    @Test
    void donViTest() {
        NguoiDung nguoiDung = getNguoiDungRandomSampleGenerator();
        DonVi donViBack = getDonViRandomSampleGenerator();

        nguoiDung.setDonVi(donViBack);
        assertThat(nguoiDung.getDonVi()).isEqualTo(donViBack);

        nguoiDung.donVi(null);
        assertThat(nguoiDung.getDonVi()).isNull();
    }

    @Test
    void chucVuTest() {
        NguoiDung nguoiDung = getNguoiDungRandomSampleGenerator();
        ChucVu chucVuBack = getChucVuRandomSampleGenerator();

        nguoiDung.setChucVu(chucVuBack);
        assertThat(nguoiDung.getChucVu()).isEqualTo(chucVuBack);

        nguoiDung.chucVu(null);
        assertThat(nguoiDung.getChucVu()).isNull();
    }
}
