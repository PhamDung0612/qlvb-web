package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class PhienBanTepDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PhienBanTepDTO.class);
        PhienBanTepDTO phienBanTepDTO1 = new PhienBanTepDTO();
        phienBanTepDTO1.setId(1L);
        PhienBanTepDTO phienBanTepDTO2 = new PhienBanTepDTO();
        assertThat(phienBanTepDTO1).isNotEqualTo(phienBanTepDTO2);
        phienBanTepDTO2.setId(phienBanTepDTO1.getId());
        assertThat(phienBanTepDTO1).isEqualTo(phienBanTepDTO2);
        phienBanTepDTO2.setId(2L);
        assertThat(phienBanTepDTO1).isNotEqualTo(phienBanTepDTO2);
        phienBanTepDTO1.setId(null);
        assertThat(phienBanTepDTO1).isNotEqualTo(phienBanTepDTO2);
    }
}
