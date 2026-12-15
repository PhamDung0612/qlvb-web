package qlvb.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class LuanChuyenDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LuanChuyenDTO.class);
        LuanChuyenDTO luanChuyenDTO1 = new LuanChuyenDTO();
        luanChuyenDTO1.setId(1L);
        LuanChuyenDTO luanChuyenDTO2 = new LuanChuyenDTO();
        assertThat(luanChuyenDTO1).isNotEqualTo(luanChuyenDTO2);
        luanChuyenDTO2.setId(luanChuyenDTO1.getId());
        assertThat(luanChuyenDTO1).isEqualTo(luanChuyenDTO2);
        luanChuyenDTO2.setId(2L);
        assertThat(luanChuyenDTO1).isNotEqualTo(luanChuyenDTO2);
        luanChuyenDTO1.setId(null);
        assertThat(luanChuyenDTO1).isNotEqualTo(luanChuyenDTO2);
    }
}
