package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class TepVanBanDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(TepVanBanDTO.class);
        TepVanBanDTO tepVanBanDTO1 = new TepVanBanDTO();
        tepVanBanDTO1.setId(1L);
        TepVanBanDTO tepVanBanDTO2 = new TepVanBanDTO();
        assertThat(tepVanBanDTO1).isNotEqualTo(tepVanBanDTO2);
        tepVanBanDTO2.setId(tepVanBanDTO1.getId());
        assertThat(tepVanBanDTO1).isEqualTo(tepVanBanDTO2);
        tepVanBanDTO2.setId(2L);
        assertThat(tepVanBanDTO1).isNotEqualTo(tepVanBanDTO2);
        tepVanBanDTO1.setId(null);
        assertThat(tepVanBanDTO1).isNotEqualTo(tepVanBanDTO2);
    }
}
