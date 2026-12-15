package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.DonViTestSamples.*;
import static qlvb.domain.SoVanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class SoVanBanTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SoVanBan.class);
        SoVanBan soVanBan1 = getSoVanBanSample1();
        SoVanBan soVanBan2 = new SoVanBan();
        assertThat(soVanBan1).isNotEqualTo(soVanBan2);

        soVanBan2.setId(soVanBan1.getId());
        assertThat(soVanBan1).isEqualTo(soVanBan2);

        soVanBan2 = getSoVanBanSample2();
        assertThat(soVanBan1).isNotEqualTo(soVanBan2);
    }

    @Test
    void donViTest() {
        SoVanBan soVanBan = getSoVanBanRandomSampleGenerator();
        DonVi donViBack = getDonViRandomSampleGenerator();

        soVanBan.setDonVi(donViBack);
        assertThat(soVanBan.getDonVi()).isEqualTo(donViBack);

        soVanBan.donVi(null);
        assertThat(soVanBan.getDonVi()).isNull();
    }
}
