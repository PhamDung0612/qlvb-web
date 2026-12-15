package qlvb.service.mapper;

import static qlvb.domain.PhienBanTepAsserts.*;
import static qlvb.domain.PhienBanTepTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PhienBanTepMapperTest {

    private PhienBanTepMapper phienBanTepMapper;

    @BeforeEach
    void setUp() {
        phienBanTepMapper = new PhienBanTepMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPhienBanTepSample1();
        var actual = phienBanTepMapper.toEntity(phienBanTepMapper.toDto(expected));
        assertPhienBanTepAllPropertiesEquals(expected, actual);
    }
}
