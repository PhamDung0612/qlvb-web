package qlvb.service.mapper;

import static qlvb.domain.ChungThuSoAsserts.*;
import static qlvb.domain.ChungThuSoTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChungThuSoMapperTest {

    private ChungThuSoMapper chungThuSoMapper;

    @BeforeEach
    void setUp() {
        chungThuSoMapper = new ChungThuSoMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getChungThuSoSample1();
        var actual = chungThuSoMapper.toEntity(chungThuSoMapper.toDto(expected));
        assertChungThuSoAllPropertiesEquals(expected, actual);
    }
}
