package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class VanBanDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(VanBanDTO.class);
        VanBanDTO vanBanDTO1 = new VanBanDTO();
        vanBanDTO1.setId(1L);
        VanBanDTO vanBanDTO2 = new VanBanDTO();
        assertThat(vanBanDTO1).isNotEqualTo(vanBanDTO2);
        vanBanDTO2.setId(vanBanDTO1.getId());
        assertThat(vanBanDTO1).isEqualTo(vanBanDTO2);
        vanBanDTO2.setId(2L);
        assertThat(vanBanDTO1).isNotEqualTo(vanBanDTO2);
        vanBanDTO1.setId(null);
        assertThat(vanBanDTO1).isNotEqualTo(vanBanDTO2);
    }
}
