package qlvb.service.mapper;

import static qlvb.domain.VanBanAsserts.*;
import static qlvb.domain.VanBanTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VanBanMapperTest {

    private VanBanMapper vanBanMapper;

    @BeforeEach
    void setUp() {
        vanBanMapper = new VanBanMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getVanBanSample1();
        var actual = vanBanMapper.toEntity(vanBanMapper.toDto(expected));
        assertVanBanAllPropertiesEquals(expected, actual);
    }
}
