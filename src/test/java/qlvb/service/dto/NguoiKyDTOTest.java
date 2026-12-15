package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class NguoiKyDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(NguoiKyDTO.class);
        NguoiKyDTO nguoiKyDTO1 = new NguoiKyDTO();
        nguoiKyDTO1.setId(1L);
        NguoiKyDTO nguoiKyDTO2 = new NguoiKyDTO();
        assertThat(nguoiKyDTO1).isNotEqualTo(nguoiKyDTO2);
        nguoiKyDTO2.setId(nguoiKyDTO1.getId());
        assertThat(nguoiKyDTO1).isEqualTo(nguoiKyDTO2);
        nguoiKyDTO2.setId(2L);
        assertThat(nguoiKyDTO1).isNotEqualTo(nguoiKyDTO2);
        nguoiKyDTO1.setId(null);
        assertThat(nguoiKyDTO1).isNotEqualTo(nguoiKyDTO2);
    }
}
