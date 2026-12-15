package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.DonViTestSamples.*;
import static qlvb.domain.NguoiDungTestSamples.*;
import static qlvb.domain.SoVanBanTestSamples.*;
import static qlvb.domain.VanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class VanBanTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(VanBan.class);
        VanBan vanBan1 = getVanBanSample1();
        VanBan vanBan2 = new VanBan();
        assertThat(vanBan1).isNotEqualTo(vanBan2);

        vanBan2.setId(vanBan1.getId());
        assertThat(vanBan1).isEqualTo(vanBan2);

        vanBan2 = getVanBanSample2();
        assertThat(vanBan1).isNotEqualTo(vanBan2);
    }

    @Test
    void donViTest() {
        VanBan vanBan = getVanBanRandomSampleGenerator();
        DonVi donViBack = getDonViRandomSampleGenerator();

        vanBan.setDonVi(donViBack);
        assertThat(vanBan.getDonVi()).isEqualTo(donViBack);

        vanBan.donVi(null);
        assertThat(vanBan.getDonVi()).isNull();
    }

    @Test
    void soVanBanTest() {
        VanBan vanBan = getVanBanRandomSampleGenerator();
        SoVanBan soVanBanBack = getSoVanBanRandomSampleGenerator();

        vanBan.setSoVanBan(soVanBanBack);
        assertThat(vanBan.getSoVanBan()).isEqualTo(soVanBanBack);

        vanBan.soVanBan(null);
        assertThat(vanBan.getSoVanBan()).isNull();
    }

    @Test
    void nguoiTaoTest() {
        VanBan vanBan = getVanBanRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        vanBan.setNguoiTao(nguoiDungBack);
        assertThat(vanBan.getNguoiTao()).isEqualTo(nguoiDungBack);

        vanBan.nguoiTao(null);
        assertThat(vanBan.getNguoiTao()).isNull();
    }

    @Test
    void nguoiXuLyTest() {
        VanBan vanBan = getVanBanRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        vanBan.setNguoiXuLy(nguoiDungBack);
        assertThat(vanBan.getNguoiXuLy()).isEqualTo(nguoiDungBack);

        vanBan.nguoiXuLy(null);
        assertThat(vanBan.getNguoiXuLy()).isNull();
    }
}
