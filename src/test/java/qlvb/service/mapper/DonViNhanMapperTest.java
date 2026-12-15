package qlvb.service.mapper;

import static qlvb.domain.DonViNhanAsserts.*;
import static qlvb.domain.DonViNhanTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DonViNhanMapperTest {

    private DonViNhanMapper donViNhanMapper;

    @BeforeEach
    void setUp() {
        donViNhanMapper = new DonViNhanMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDonViNhanSample1();
        var actual = donViNhanMapper.toEntity(donViNhanMapper.toDto(expected));
        assertDonViNhanAllPropertiesEquals(expected, actual);
    }
}
