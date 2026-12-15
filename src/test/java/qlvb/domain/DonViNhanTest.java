package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.DonViNhanTestSamples.*;
import static qlvb.domain.DonViTestSamples.*;
import static qlvb.domain.VanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class DonViNhanTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DonViNhan.class);
        DonViNhan donViNhan1 = getDonViNhanSample1();
        DonViNhan donViNhan2 = new DonViNhan();
        assertThat(donViNhan1).isNotEqualTo(donViNhan2);

        donViNhan2.setId(donViNhan1.getId());
        assertThat(donViNhan1).isEqualTo(donViNhan2);

        donViNhan2 = getDonViNhanSample2();
        assertThat(donViNhan1).isNotEqualTo(donViNhan2);
    }

    @Test
    void vanBanDiTest() {
        DonViNhan donViNhan = getDonViNhanRandomSampleGenerator();
        VanBan vanBanBack = getVanBanRandomSampleGenerator();

        donViNhan.setVanBanDi(vanBanBack);
        assertThat(donViNhan.getVanBanDi()).isEqualTo(vanBanBack);

        donViNhan.vanBanDi(null);
        assertThat(donViNhan.getVanBanDi()).isNull();
    }

    @Test
    void donViTest() {
        DonViNhan donViNhan = getDonViNhanRandomSampleGenerator();
        DonVi donViBack = getDonViRandomSampleGenerator();

        donViNhan.setDonVi(donViBack);
        assertThat(donViNhan.getDonVi()).isEqualTo(donViBack);

        donViNhan.donVi(null);
        assertThat(donViNhan.getDonVi()).isNull();
    }

    @Test
    void vanBanDenTest() {
        DonViNhan donViNhan = getDonViNhanRandomSampleGenerator();
        VanBan vanBanBack = getVanBanRandomSampleGenerator();

        donViNhan.setVanBanDen(vanBanBack);
        assertThat(donViNhan.getVanBanDen()).isEqualTo(vanBanBack);

        donViNhan.vanBanDen(null);
        assertThat(donViNhan.getVanBanDen()).isNull();
    }
}
