package qlvb.service.mapper;

import static qlvb.domain.ChucVuAsserts.*;
import static qlvb.domain.ChucVuTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChucVuMapperTest {

    private ChucVuMapper chucVuMapper;

    @BeforeEach
    void setUp() {
        chucVuMapper = new ChucVuMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getChucVuSample1();
        var actual = chucVuMapper.toEntity(chucVuMapper.toDto(expected));
        assertChucVuAllPropertiesEquals(expected, actual);
    }
}
