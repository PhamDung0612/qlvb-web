package qlvb.service.mapper;

import static qlvb.domain.TepVanBanAsserts.*;
import static qlvb.domain.TepVanBanTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TepVanBanMapperTest {

    private TepVanBanMapper tepVanBanMapper;

    @BeforeEach
    void setUp() {
        tepVanBanMapper = new TepVanBanMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTepVanBanSample1();
        var actual = tepVanBanMapper.toEntity(tepVanBanMapper.toDto(expected));
        assertTepVanBanAllPropertiesEquals(expected, actual);
    }
}
