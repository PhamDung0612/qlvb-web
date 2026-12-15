package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class NguoiDungDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(NguoiDungDTO.class);
        NguoiDungDTO nguoiDungDTO1 = new NguoiDungDTO();
        nguoiDungDTO1.setId(1L);
        NguoiDungDTO nguoiDungDTO2 = new NguoiDungDTO();
        assertThat(nguoiDungDTO1).isNotEqualTo(nguoiDungDTO2);
        nguoiDungDTO2.setId(nguoiDungDTO1.getId());
        assertThat(nguoiDungDTO1).isEqualTo(nguoiDungDTO2);
        nguoiDungDTO2.setId(2L);
        assertThat(nguoiDungDTO1).isNotEqualTo(nguoiDungDTO2);
        nguoiDungDTO1.setId(null);
        assertThat(nguoiDungDTO1).isNotEqualTo(nguoiDungDTO2);
    }
}
