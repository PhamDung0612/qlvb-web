package qlvb.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static qlvb.domain.LuanChuyenTestSamples.*;
import static qlvb.domain.NguoiDungTestSamples.*;
import static qlvb.domain.VanBanTestSamples.*;

import org.junit.jupiter.api.Test;
import qlvb.web.rest.TestUtil;

class LuanChuyenTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LuanChuyen.class);
        LuanChuyen luanChuyen1 = getLuanChuyenSample1();
        LuanChuyen luanChuyen2 = new LuanChuyen();
        assertThat(luanChuyen1).isNotEqualTo(luanChuyen2);

        luanChuyen2.setId(luanChuyen1.getId());
        assertThat(luanChuyen1).isEqualTo(luanChuyen2);

        luanChuyen2 = getLuanChuyenSample2();
        assertThat(luanChuyen1).isNotEqualTo(luanChuyen2);
    }

    @Test
    void vanBanTest() {
        LuanChuyen luanChuyen = getLuanChuyenRandomSampleGenerator();
        VanBan vanBanBack = getVanBanRandomSampleGenerator();

        luanChuyen.setVanBan(vanBanBack);
        assertThat(luanChuyen.getVanBan()).isEqualTo(vanBanBack);

        luanChuyen.vanBan(null);
        assertThat(luanChuyen.getVanBan()).isNull();
    }

    @Test
    void nguoiGuiTest() {
        LuanChuyen luanChuyen = getLuanChuyenRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        luanChuyen.setNguoiGui(nguoiDungBack);
        assertThat(luanChuyen.getNguoiGui()).isEqualTo(nguoiDungBack);

        luanChuyen.nguoiGui(null);
        assertThat(luanChuyen.getNguoiGui()).isNull();
    }

    @Test
    void nguoiNhanTest() {
        LuanChuyen luanChuyen = getLuanChuyenRandomSampleGenerator();
        NguoiDung nguoiDungBack = getNguoiDungRandomSampleGenerator();

        luanChuyen.setNguoiNhan(nguoiDungBack);
        assertThat(luanChuyen.getNguoiNhan()).isEqualTo(nguoiDungBack);

        luanChuyen.nguoiNhan(null);
        assertThat(luanChuyen.getNguoiNhan()).isNull();
    }
}
