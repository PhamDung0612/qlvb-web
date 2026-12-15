package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class ChungThuSoDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ChungThuSoDTO.class);
        ChungThuSoDTO chungThuSoDTO1 = new ChungThuSoDTO();
        chungThuSoDTO1.setId(1L);
        ChungThuSoDTO chungThuSoDTO2 = new ChungThuSoDTO();
        assertThat(chungThuSoDTO1).isNotEqualTo(chungThuSoDTO2);
        chungThuSoDTO2.setId(chungThuSoDTO1.getId());
        assertThat(chungThuSoDTO1).isEqualTo(chungThuSoDTO2);
        chungThuSoDTO2.setId(2L);
        assertThat(chungThuSoDTO1).isNotEqualTo(chungThuSoDTO2);
        chungThuSoDTO1.setId(null);
        assertThat(chungThuSoDTO1).isNotEqualTo(chungThuSoDTO2);
    }
}
