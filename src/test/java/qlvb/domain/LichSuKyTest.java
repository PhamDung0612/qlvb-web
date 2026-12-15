package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.ChungThuSoTestSamples.*;
import static qlvb.domain.LichSuKyTestSamples.*;
import static qlvb.domain.NguoiDungTestSamples.*;
import static qlvb.domain.TepVanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class LichSuKyTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LichSuKy.class);
        LichSuKy lichSuKy1 = getLichSuKySample1();
        LichSuKy lichSuKy2 = new LichSuKy();
        assertThat(lichSuKy1).isNotEqualTo(lichSuKy2);

        lichSuKy2.setId(lichSuKy1.getId());
        assertThat(lichSuKy1).isEqualTo(lichSuKy2);

        lichSuKy2 = getLichSuKySample2();
        assertThat(lichSuKy1).isNotEqualTo(lichSuKy2);
    }

    @Test
    void tepVanBanTest() {
        LichSuKy lichSuKy = getLichSuKyRandomSampleGenerator();
        TepVanBan tepVanBanBack = getTepVanBanRandomSampleGenerator();

        lichSuKy.setTepVanBan(tepVanBanBack);
        assertThat(lichSuKy.getTepVanBan()).isEqualTo(tepVanBanBack);

        lichSuKy.tepVanBan(null);
        assertThat(lichSuKy.getTepVanBan()).isNull();
    }

    @Test
    void nguoiDungTest() {
        LichSuKy lichSuKy = getLichSuKyRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        lichSuKy.setNguoiDung(nguoiDungBack);
        assertThat(lichSuKy.getNguoiDung()).isEqualTo(nguoiDungBack);

        lichSuKy.nguoiDung(null);
        assertThat(lichSuKy.getNguoiDung()).isNull();
    }

    @Test
    void chungThuSoTest() {
        LichSuKy lichSuKy = getLichSuKyRandomSampleGenerator();
        ChungThuSo chungThuSoBack = getChungThuSoRandomSampleGenerator();

        lichSuKy.setChungThuSo(chungThuSoBack);
        assertThat(lichSuKy.getChungThuSo()).isEqualTo(chungThuSoBack);

        lichSuKy.chungThuSo(null);
        assertThat(lichSuKy.getChungThuSo()).isNull();
    }
}
