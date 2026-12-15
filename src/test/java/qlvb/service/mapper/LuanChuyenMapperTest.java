package qlvb.service.mapper;

import static qlvb.domain.LuanChuyenAsserts.*;
import static qlvb.domain.LuanChuyenTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LuanChuyenMapperTest {

    private LuanChuyenMapper luanChuyenMapper;

    @BeforeEach
    void setUp() {
        luanChuyenMapper = new LuanChuyenMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLuanChuyenSample1();
        var actual = luanChuyenMapper.toEntity(luanChuyenMapper.toDto(expected));
        assertLuanChuyenAllPropertiesEquals(expected, actual);
    }
}
