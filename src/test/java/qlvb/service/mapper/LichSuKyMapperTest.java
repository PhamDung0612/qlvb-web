package qlvb.service.mapper;

import static qlvb.domain.LichSuKyAsserts.*;
import static qlvb.domain.LichSuKyTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LichSuKyMapperTest {

    private LichSuKyMapper lichSuKyMapper;

    @BeforeEach
    void setUp() {
        lichSuKyMapper = new LichSuKyMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLichSuKySample1();
        var actual = lichSuKyMapper.toEntity(lichSuKyMapper.toDto(expected));
        assertLichSuKyAllPropertiesEquals(expected, actual);
    }
}
