package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.TepVanBanTestSamples.*;
import static qlvb.domain.VanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class TepVanBanTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TepVanBan.class);
        TepVanBan tepVanBan1 = getTepVanBanSample1();
        TepVanBan tepVanBan2 = new TepVanBan();
        assertThat(tepVanBan1).isNotEqualTo(tepVanBan2);

        tepVanBan2.setId(tepVanBan1.getId());
        assertThat(tepVanBan1).isEqualTo(tepVanBan2);

        tepVanBan2 = getTepVanBanSample2();
        assertThat(tepVanBan1).isNotEqualTo(tepVanBan2);
    }

    @Test
    void vanBanTest() {
        TepVanBan tepVanBan = getTepVanBanRandomSampleGenerator();
        VanBan vanBanBack = getVanBanRandomSampleGenerator();

        tepVanBan.setVanBan(vanBanBack);
        assertThat(tepVanBan.getVanBan()).isEqualTo(vanBanBack);

        tepVanBan.vanBan(null);
        assertThat(tepVanBan.getVanBan()).isNull();
    }
}
