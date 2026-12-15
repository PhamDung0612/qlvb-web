package qlvb.service.mapper;

import static qlvb.domain.DonViAsserts.*;
import static qlvb.domain.DonViTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DonViMapperTest {

    private DonViMapper donViMapper;

    @BeforeEach
    void setUp() {
        donViMapper = new DonViMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDonViSample1();
        var actual = donViMapper.toEntity(donViMapper.toDto(expected));
        assertDonViAllPropertiesEquals(expected, actual);
    }
}
