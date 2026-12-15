package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.NguoiDungTestSamples.*;
import static qlvb.domain.PhienBanTepTestSamples.*;
import static qlvb.domain.TepVanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class PhienBanTepTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PhienBanTep.class);
        PhienBanTep phienBanTep1 = getPhienBanTepSample1();
        PhienBanTep phienBanTep2 = new PhienBanTep();
        assertThat(phienBanTep1).isNotEqualTo(phienBanTep2);

        phienBanTep2.setId(phienBanTep1.getId());
        assertThat(phienBanTep1).isEqualTo(phienBanTep2);

        phienBanTep2 = getPhienBanTepSample2();
        assertThat(phienBanTep1).isNotEqualTo(phienBanTep2);
    }

    @Test
    void tepVanBanTest() {
        PhienBanTep phienBanTep = getPhienBanTepRandomSampleGenerator();
        TepVanBan tepVanBanBack = getTepVanBanRandomSampleGenerator();

        phienBanTep.setTepVanBan(tepVanBanBack);
        assertThat(phienBanTep.getTepVanBan()).isEqualTo(tepVanBanBack);

        phienBanTep.tepVanBan(null);
        assertThat(phienBanTep.getTepVanBan()).isNull();
    }

    @Test
    void nguoiTaoTest() {
        PhienBanTep phienBanTep = getPhienBanTepRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        phienBanTep.setNguoiTao(nguoiDungBack);
        assertThat(phienBanTep.getNguoiTao()).isEqualTo(nguoiDungBack);

        phienBanTep.nguoiTao(null);
        assertThat(phienBanTep.getNguoiTao()).isNull();
    }
}
