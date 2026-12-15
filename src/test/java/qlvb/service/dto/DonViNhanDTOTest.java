package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class DonViNhanDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DonViNhanDTO.class);
        DonViNhanDTO donViNhanDTO1 = new DonViNhanDTO();
        donViNhanDTO1.setId(1L);
        DonViNhanDTO donViNhanDTO2 = new DonViNhanDTO();
        assertThat(donViNhanDTO1).isNotEqualTo(donViNhanDTO2);
        donViNhanDTO2.setId(donViNhanDTO1.getId());
        assertThat(donViNhanDTO1).isEqualTo(donViNhanDTO2);
        donViNhanDTO2.setId(2L);
        assertThat(donViNhanDTO1).isNotEqualTo(donViNhanDTO2);
        donViNhanDTO1.setId(null);
        assertThat(donViNhanDTO1).isNotEqualTo(donViNhanDTO2);
    }
}
