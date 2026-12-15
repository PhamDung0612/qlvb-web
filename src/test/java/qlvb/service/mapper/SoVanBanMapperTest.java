package qlvb.service.mapper;

import static qlvb.domain.SoVanBanAsserts.*;
import static qlvb.domain.SoVanBanTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoVanBanMapperTest {

    private SoVanBanMapper soVanBanMapper;

    @BeforeEach
    void setUp() {
        soVanBanMapper = new SoVanBanMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSoVanBanSample1();
        var actual = soVanBanMapper.toEntity(soVanBanMapper.toDto(expected));
        assertSoVanBanAllPropertiesEquals(expected, actual);
    }
}
