package qlvb.service.mapper;

import static qlvb.domain.NguoiKyAsserts.*;
import static qlvb.domain.NguoiKyTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NguoiKyMapperTest {

    private NguoiKyMapper nguoiKyMapper;

    @BeforeEach
    void setUp() {
        nguoiKyMapper = new NguoiKyMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getNguoiKySample1();
        var actual = nguoiKyMapper.toEntity(nguoiKyMapper.toDto(expected));
        assertNguoiKyAllPropertiesEquals(expected, actual);
    }
}
