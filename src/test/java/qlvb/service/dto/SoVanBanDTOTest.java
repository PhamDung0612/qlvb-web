package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class SoVanBanDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SoVanBanDTO.class);
        SoVanBanDTO soVanBanDTO1 = new SoVanBanDTO();
        soVanBanDTO1.setId(1L);
        SoVanBanDTO soVanBanDTO2 = new SoVanBanDTO();
        assertThat(soVanBanDTO1).isNotEqualTo(soVanBanDTO2);
        soVanBanDTO2.setId(soVanBanDTO1.getId());
        assertThat(soVanBanDTO1).isEqualTo(soVanBanDTO2);
        soVanBanDTO2.setId(2L);
        assertThat(soVanBanDTO1).isNotEqualTo(soVanBanDTO2);
        soVanBanDTO1.setId(null);
        assertThat(soVanBanDTO1).isNotEqualTo(soVanBanDTO2);
    }
}
