package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class LichSuKyDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LichSuKyDTO.class);
        LichSuKyDTO lichSuKyDTO1 = new LichSuKyDTO();
        lichSuKyDTO1.setId(1L);
        LichSuKyDTO lichSuKyDTO2 = new LichSuKyDTO();
        assertThat(lichSuKyDTO1).isNotEqualTo(lichSuKyDTO2);
        lichSuKyDTO2.setId(lichSuKyDTO1.getId());
        assertThat(lichSuKyDTO1).isEqualTo(lichSuKyDTO2);
        lichSuKyDTO2.setId(2L);
        assertThat(lichSuKyDTO1).isNotEqualTo(lichSuKyDTO2);
        lichSuKyDTO1.setId(null);
        assertThat(lichSuKyDTO1).isNotEqualTo(lichSuKyDTO2);
    }
}
