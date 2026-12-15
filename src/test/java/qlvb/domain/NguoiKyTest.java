package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.NguoiDungTestSamples.*;
import static qlvb.domain.NguoiKyTestSamples.*;
import static qlvb.domain.TepVanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class NguoiKyTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(NguoiKy.class);
        NguoiKy nguoiKy1 = getNguoiKySample1();
        NguoiKy nguoiKy2 = new NguoiKy();
        assertThat(nguoiKy1).isNotEqualTo(nguoiKy2);

        nguoiKy2.setId(nguoiKy1.getId());
        assertThat(nguoiKy1).isEqualTo(nguoiKy2);

        nguoiKy2 = getNguoiKySample2();
        assertThat(nguoiKy1).isNotEqualTo(nguoiKy2);
    }

    @Test
    void tepVanBanTest() {
        NguoiKy nguoiKy = getNguoiKyRandomSampleGenerator();
        TepVanBan tepVanBanBack = getTepVanBanRandomSampleGenerator();

        nguoiKy.setTepVanBan(tepVanBanBack);
        assertThat(nguoiKy.getTepVanBan()).isEqualTo(tepVanBanBack);

        nguoiKy.tepVanBan(null);
        assertThat(nguoiKy.getTepVanBan()).isNull();
    }

    @Test
    void nguoiDungTest() {
        NguoiKy nguoiKy = getNguoiKyRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        nguoiKy.setNguoiDung(nguoiDungBack);
        assertThat(nguoiKy.getNguoiDung()).isEqualTo(nguoiDungBack);

        nguoiKy.nguoiDung(null);
        assertThat(nguoiKy.getNguoiDung()).isNull();
    }
}
