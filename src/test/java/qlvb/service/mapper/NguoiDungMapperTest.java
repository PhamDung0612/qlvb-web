package qlvb.service.mapper;

import static qlvb.domain.NguoiDungAsserts.*;
import static qlvb.domain.NguoiDungTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NguoiDungMapperTest {

    private NguoiDungMapper nguoiDungMapper;

    @BeforeEach
    void setUp() {
        nguoiDungMapper = new NguoiDungMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getNguoiDungSample1();
        var actual = nguoiDungMapper.toEntity(nguoiDungMapper.toDto(expected));
        assertNguoiDungAllPropertiesEquals(expected, actual);
    }
}
